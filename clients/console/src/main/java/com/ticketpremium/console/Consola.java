package com.ticketpremium.console;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Stream;

public class Consola {

    private final ApiCliente api;
    private final Scanner teclado = new Scanner(System.in);

    private Consola(ApiCliente api) {
        this.api = api;
    }

    public static void main(String[] args) {
        String url = Optional.ofNullable(System.getenv("TICKET_URL")).orElse("http://localhost:8080/api/v1");
        new Consola(new ApiCliente(url)).menu();
    }

    private void menu() {
        while (true) {
            System.out.println("\n=== TICKET PREMIUM ===\n1. Partidos disponibles\n2. Localidades de un partido"
                    + "\n3. Comprar boletos\n4. Mis compras\n0. Salir");
            try {
                switch (leer("Opción")) {
                    case "1" -> partidos();
                    case "2" -> localidades(leer("Código del partido"));
                    case "3" -> comprar();
                    case "4" -> compras();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opción no válida");
                }
            } catch (ApiCliente.ErrorApi e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private String leer(String etiqueta) {
        System.out.print(etiqueta + ": ");
        return teclado.hasNextLine() ? teclado.nextLine().trim() : "0";
    }

    private void partidos() {
        for (JsonObject p : lista("/partidos")) {
            System.out.printf("%-8s %-22s vs %-22s %s  %s%n", p.getString("codigo"), p.getString("equipoLocal"),
                    p.getString("equipoVisitante"), p.getString("fechaHora").replace('T', ' '), p.getString("estadio", ""));
        }
    }

    private void localidades(String partido) {
        System.out.printf("%-26s %10s %8s%n", "Localidad", "Precio", "Libres");
        for (JsonObject l : lista("/partidos/" + partido + "/localidades")) {
            System.out.printf("%-26s %10s %8d%n", l.getString("descripcion"), l.getJsonNumber("precio"), l.getInt("disponibilidad"));
        }
    }

    private void comprar() {
        exigirSesion();
        String partido = leer("Código del partido");
        localidades(partido);
        System.out.println("Ejemplo de asientos: " + lista("/partidos/" + partido + "/asientos").stream()
                .filter(a -> a.getString("estado").equals("LIBRE")).limit(5).map(a -> a.getString("codigo")).toList());
        List<String> asientos = Stream.of(leer("Asientos, de uno o varios partidos, separados por coma").split(","))
                .map(String::trim).toList();
        boolean credito = leer("Pago: 1 efectivo (12 % de descuento), 2 crédito directo").equals("2");
        JsonObject reserva = api.llamar("POST", "/reservas",
                Json.createObjectBuilder().add("asientos", Json.createArrayBuilder(asientos)).build()).asJsonObject();
        var ocupantes = Json.createArrayBuilder();
        for (String asiento : asientos) {
            ocupantes.add(Json.createObjectBuilder().add("asiento", asiento)
                    .add("cedula", leer("Cédula del ocupante de " + asiento)).add("nombre", leer("Nombre del ocupante")));
        }
        var solicitud = Json.createObjectBuilder().add("reservaId", reserva.getString("id"))
                .add("metodoPago", credito ? "CREDITO_DIRECTO" : "EFECTIVO").add("ocupantes", ocupantes);
        if (credito) {
            solicitud.add("plazoMeses", plazo());
        }
        try {
            factura(api.llamar("POST", "/facturas", solicitud.build()).asJsonObject());
        } catch (ApiCliente.ErrorApi e) {
            api.llamar("DELETE", "/reservas/" + reserva.getString("id"), null); // give the seats back
            throw e;
        }
    }

    private int plazo() {
        while (true) {
            String valor = leer("Plazo en meses (3 a 18)");
            if (valor.matches("[3-9]|1[0-8]")) {
                return Integer.parseInt(valor);
            }
            System.out.println("Ingrese un número entre 3 y 18");
        }
    }

    private void compras() {
        exigirSesion();
        lista("/mis-compras").forEach(this::factura);
    }

    private void factura(JsonObject f) {
        System.out.printf("%n%s  %s  %s%n", f.getString("numero"), f.getString("estado"), f.getString("metodoPago"));
        for (JsonObject d : f.getJsonArray("detalles").getValuesAs(JsonObject.class)) {
            System.out.printf("  %s vs %s, %s, %s: %s (%s)%n", d.getString("equipoLocal"), d.getString("equipoVisitante"),
                    d.getString("localidad"), d.getString("asiento"), d.getJsonNumber("precio"), d.getString("ocupanteNombre"));
        }
        System.out.printf("  Subtotal %s  Descuento %s  IVA %s  TOTAL %s%n", f.getJsonNumber("subtotal"),
                f.getJsonNumber("descuento"), f.getJsonNumber("iva"), f.getJsonNumber("total"));
        if (f.containsKey("creditoCodigo")) {
            System.out.printf("  %7s %12s %12s %12s %12s%n", "# Cuota", "Valor", "Interés", "Capital", "Saldo");
            for (JsonObject c : lista("/facturas/" + f.getString("numero") + "/amortizacion")) {
                System.out.printf("  %7d %12s %12s %12s %12s%n", c.getInt("numero"), c.getJsonNumber("valorCuota"),
                        c.getJsonNumber("interesPagado"), c.getJsonNumber("capitalPagado"), c.getJsonNumber("saldo"));
            }
        }
    }

    private void exigirSesion() {
        if (!api.conSesion()) {
            api.login(leer("Cédula o correo"), leer("Clave"));
        }
    }

    private List<JsonObject> lista(String ruta) {
        return api.llamar("GET", ruta, null).asJsonArray().getValuesAs(JsonObject.class);
    }
}
