package com.ticketpremium.desktop;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Desktop client: match list on the left, seat map on the right. */
public class Escritorio extends JFrame {

    private static final Color LIBRE = new Color(0x3FA34D);
    private static final Color RESERVADO = new Color(0xD97B29);
    private static final Color VENDIDO = new Color(0x8A949E);

    private final ApiCliente api;
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[] {"Código", "Partido", "Fecha", "Estadio"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable partidos = new JTable(modelo);
    private final JPanel mapa = new JPanel();
    private final JLabel resumen = new JLabel("Seleccione un partido");
    /** Chosen seats of every match, by seat code. */
    private final Map<String, JsonObject> carrito = new LinkedHashMap<>();

    Escritorio(ApiCliente api) {
        super("Ticket Premium · Mundial 2026");
        this.api = api;
        partidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        partidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarAsientos();
            }
        });
        mapa.setLayout(new BoxLayout(mapa, BoxLayout.Y_AXIS));
        JButton comprar = new JButton("Comprar");
        comprar.addActionListener(e -> comprar());
        JButton compras = new JButton("Mis compras");
        compras.addActionListener(e -> verCompras());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(resumen);
        pie.add(comprar);
        pie.add(compras);
        JSplitPane centro = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(partidos), new JScrollPane(mapa));
        centro.setDividerLocation(520);
        add(centro, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setLocationRelativeTo(null);
        cargarPartidos();
    }

    public static void main(String[] args) {
        String url = Optional.ofNullable(System.getenv("TICKET_URL")).orElse("http://localhost:8080/api/v1");
        SwingUtilities.invokeLater(() -> new Escritorio(new ApiCliente(url)).setVisible(true));
    }

    /** Runs the request outside the interface thread and shows its failure, if any. */
    private <T> void enSegundoPlano(Callable<T> tarea, Consumer<T> alTerminar) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                try {
                    alTerminar.accept(get());
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(Escritorio.this, e.getCause().getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void cargarPartidos() {
        enSegundoPlano(() -> api.llamar("GET", "/partidos", null).asJsonArray(), lista -> {
            modelo.setRowCount(0);
            for (JsonObject p : lista.getValuesAs(JsonObject.class)) {
                modelo.addRow(new Object[] {p.getString("codigo"), p.getString("equipoLocal") + " vs " + p.getString("equipoVisitante"),
                    p.getString("fechaHora").replace('T', ' '), p.getString("estadio", "")});
            }
        });
    }

    private void cargarAsientos() {
        int fila = partidos.getSelectedRow();
        if (fila >= 0) {
            String codigo = (String) modelo.getValueAt(fila, 0);
            enSegundoPlano(() -> api.llamar("GET", "/partidos/" + codigo + "/asientos", null).asJsonArray(), this::dibujar);
        }
    }

    private void dibujar(JsonArray asientos) {
        Map<String, List<JsonObject>> zonas = new LinkedHashMap<>();
        for (JsonObject a : asientos.getValuesAs(JsonObject.class)) {
            zonas.computeIfAbsent(a.getString("localidad") + " · $" + a.getJsonNumber("precio"), k -> new ArrayList<>()).add(a);
        }
        mapa.removeAll();
        zonas.forEach((titulo, lista) -> {
            int columnas = lista.stream().mapToInt(a -> a.getInt("numero")).max().orElse(1);
            JPanel zona = new JPanel(new GridLayout(0, columnas, 3, 3));
            zona.setBorder(BorderFactory.createTitledBorder(titulo));
            lista.forEach(a -> zona.add(boton(a)));
            mapa.add(zona);
        });
        mapa.revalidate();
        mapa.repaint();
        actualizarResumen();
    }

    private JToggleButton boton(JsonObject a) {
        String codigo = a.getString("codigo");
        String estado = a.getString("estado");
        JToggleButton boton = new JToggleButton(a.getString("fila") + a.getInt("numero"), carrito.containsKey(codigo));
        boton.setName(codigo);
        boton.setMargin(new java.awt.Insets(2, 2, 2, 2));
        boton.setToolTipText(codigo + ": " + estado);
        boton.setEnabled(estado.equals("LIBRE"));
        Color fondo = estado.equals("LIBRE") ? LIBRE : estado.equals("RESERVADO") ? RESERVADO : VENDIDO;
        boton.setBackground(boton.isSelected() ? Color.YELLOW : fondo);
        boton.addActionListener(e -> {
            if (boton.isSelected()) {
                carrito.put(codigo, a);
            } else {
                carrito.remove(codigo);
            }
            boton.setBackground(boton.isSelected() ? Color.YELLOW : LIBRE);
            actualizarResumen();
        });
        return boton;
    }

    private void actualizarResumen() {
        double total = carrito.values().stream().mapToDouble(a -> a.getJsonNumber("precio").doubleValue()).sum();
        resumen.setText("%d asientos · $%.2f más IVA".formatted(carrito.size(), total));
    }

    private boolean iniciarSesion() {
        if (api.conSesion()) {
            return true;
        }
        JTextField usuario = new JTextField();
        JPasswordField clave = new JPasswordField();
        if (!confirmar("Iniciar sesión", "Cédula o correo", usuario, "Clave", clave)) {
            return false;
        }
        try {
            api.login(usuario.getText(), new String(clave.getPassword()));
            return true;
        } catch (ApiCliente.ErrorApi e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean confirmar(String titulo, Object... campos) {
        return JOptionPane.showConfirmDialog(this, campos, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                == JOptionPane.OK_OPTION;
    }

    private void comprar() {
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione al menos un asiento");
            return;
        }
        if (!iniciarSesion()) {
            return;
        }
        JComboBox<String> pago = new JComboBox<>(new String[] {"Efectivo (12 % de descuento)", "Crédito directo"});
        JSpinner plazo = new JSpinner(new SpinnerNumberModel(6, 3, 18, 1));
        JTextField cedula = new JTextField();
        JTextField nombre = new JTextField();
        if (!confirmar("Pago", "Forma de pago", pago, "Plazo en meses (solo crédito)", plazo)) {
            return;
        }
        var ocupantes = Json.createArrayBuilder();
        for (String asiento : carrito.keySet()) {
            do {
                if (!confirmar("Ocupante de " + asiento, "Cédula", cedula, "Nombre", nombre)) {
                    return;
                }
            } while (cedula.getText().isBlank() || nombre.getText().isBlank());
            ocupantes.add(Json.createObjectBuilder().add("asiento", asiento).add("cedula", cedula.getText()).add("nombre", nombre.getText()));
        }
        boolean credito = pago.getSelectedIndex() == 1;
        var solicitud = Json.createObjectBuilder().add("metodoPago", credito ? "CREDITO_DIRECTO" : "EFECTIVO").add("ocupantes", ocupantes);
        if (credito) {
            solicitud.add("plazoMeses", (Integer) plazo.getValue());
        }
        List<String> asientos = List.copyOf(carrito.keySet());
        enSegundoPlano(() -> facturar(asientos, solicitud.build()), texto -> {
            carrito.clear();
            cargarAsientos();
            mostrar("Factura", texto);
        });
    }

    private String facturar(List<String> asientos, JsonObject solicitud) {
        String reserva = api.llamar("POST", "/reservas", Json.createObjectBuilder().add("asientos",
                Json.createArrayBuilder(asientos)).build()).asJsonObject().getString("id");
        try {
            return texto(api.llamar("POST", "/facturas",
                    Json.createObjectBuilder(solicitud).add("reservaId", reserva).build()).asJsonObject());
        } catch (ApiCliente.ErrorApi e) {
            api.llamar("DELETE", "/reservas/" + reserva, null); // give the seats back
            throw e;
        }
    }

    private void verCompras() {
        if (iniciarSesion()) {
            enSegundoPlano(() -> {
                StringBuilder todo = new StringBuilder();
                for (JsonObject f : api.llamar("GET", "/mis-compras", null).asJsonArray().getValuesAs(JsonObject.class)) {
                    todo.append(texto(f)).append('\n');
                }
                return todo.isEmpty() ? "Aún no tiene compras" : todo.toString();
            }, texto -> mostrar("Mis compras", texto));
        }
    }

    private void mostrar(String titulo, String texto) {
        JTextArea area = new JTextArea(texto, 22, 80);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private String texto(JsonObject f) {
        StringBuilder t = new StringBuilder("%s  %s  %s%n".formatted(f.getString("numero"), f.getString("estado"), f.getString("metodoPago")));
        for (JsonObject d : f.getJsonArray("detalles").getValuesAs(JsonObject.class)) {
            t.append("  %s vs %s, %s, %s: %s (%s)%n".formatted(d.getString("equipoLocal"), d.getString("equipoVisitante"),
                    d.getString("localidad"), d.getString("asiento"), d.getJsonNumber("precio"), d.getString("ocupanteNombre")));
        }
        t.append("  Subtotal %s  Descuento %s  IVA %s  TOTAL %s%n".formatted(f.getJsonNumber("subtotal"),
                f.getJsonNumber("descuento"), f.getJsonNumber("iva"), f.getJsonNumber("total")));
        if (f.containsKey("creditoCodigo")) {
            t.append("  %7s %12s %12s %12s %12s%n".formatted("# Cuota", "Valor", "Interés", "Capital", "Saldo"));
            for (JsonObject c : api.llamar("GET", "/facturas/" + f.getString("numero") + "/amortizacion", null).asJsonArray()
                    .getValuesAs(JsonObject.class)) {
                t.append("  %7d %12s %12s %12s %12s%n".formatted(c.getInt("numero"), c.getJsonNumber("valorCuota"),
                        c.getJsonNumber("interesPagado"), c.getJsonNumber("capitalPagado"), c.getJsonNumber("saldo")));
            }
        }
        return t.toString();
    }
}
