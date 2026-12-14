package com.ticketpremium.mobile;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Occupants, payment method and purchase. */
public class CarritoActivity extends PantallaBase {

    private record Ocupante(EditText cedula, EditText nombre) {
    }

    private final Map<String, Ocupante> ocupantes = new LinkedHashMap<>();
    private RadioButton efectivo;
    private EditText plazo;
    private TextView totales;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setTitle("Carrito");
        mostrar();
    }

    private void mostrar() {
        contenido.removeAllViews();
        ocupantes.clear();
        List<Asiento> asientos = CARRITO.lista();
        if (asientos.isEmpty()) {
            texto(contenido, "Su carrito está vacío.", 17, false);
            return;
        }
        if (token == null) {
            texto(contenido, "Inicie sesión para completar la compra.", 17, false);
            boton(contenido, "Iniciar sesión", v -> conSesion(this::mostrar));
            return;
        }
        for (Asiento a : asientos) {
            texto(contenido, a.titulo(), 17, true);
            texto(contenido, a.localidad() + ", " + a.fila() + a.numero() + ": " + dinero(a.precio()), 15, false);
            ocupantes.put(a.codigo(), new Ocupante(campo(contenido, "Cédula del ocupante", cedulaUsuario),
                    campo(contenido, "Nombre del ocupante", nombreUsuario)));
            boton(contenido, "Quitar", v -> {
                CARRITO.alternar(a);
                mostrar();
            });
        }
        texto(contenido, "Forma de pago", 17, true);
        RadioGroup pago = new RadioGroup(this);
        efectivo = opcion(pago, "Efectivo (12 % de descuento)");
        opcion(pago, "Crédito directo");
        contenido.addView(pago);
        plazo = campo(contenido, "Plazo en meses, de 3 a 18 (solo crédito)", "6");
        plazo.setInputType(InputType.TYPE_CLASS_NUMBER);
        totales = texto(contenido, "", 16, false);
        pago.setOnCheckedChangeListener((g, id) -> actualizar());
        efectivo.setChecked(true);
        actualizar();
        boton(contenido, "Pagar ahora", this::pagar);
    }

    private RadioButton opcion(RadioGroup grupo, String valor) {
        RadioButton r = new RadioButton(this);
        r.setId(View.generateViewId());
        r.setText(valor);
        grupo.addView(r);
        return r;
    }

    private void actualizar() {
        plazo.setEnabled(!efectivo.isChecked());
        long[] t = CARRITO.totales(efectivo.isChecked());
        totales.setText("Subtotal: " + dinero(t[0]) + "\nDescuento: " + dinero(t[1]) + "\nIVA (15 %): " + dinero(t[2])
                + "\nTotal: " + dinero(t[3]));
    }

    private void pagar(View boton) {
        try {
            JSONArray codigos = new JSONArray();
            JSONArray personas = new JSONArray();
            for (Map.Entry<String, Ocupante> o : ocupantes.entrySet()) {
                String cedula = o.getValue().cedula().getText().toString().trim();
                String nombre = o.getValue().nombre().getText().toString().trim();
                if (cedula.isEmpty() || nombre.isEmpty()) {
                    avisar("Complete la cédula y el nombre de cada ocupante");
                    return;
                }
                codigos.put(o.getKey());
                personas.put(new JSONObject().put("asiento", o.getKey()).put("cedula", cedula).put("nombre", nombre));
            }
            JSONObject solicitud = new JSONObject().put("ocupantes", personas)
                    .put("metodoPago", efectivo.isChecked() ? "EFECTIVO" : "CREDITO_DIRECTO");
            if (!efectivo.isChecked()) {
                String meses = plazo.getText().toString();
                if (!meses.matches("[3-9]|1[0-8]")) {
                    avisar("El plazo debe estar entre 3 y 18 meses");
                    return;
                }
                solicitud.put("plazoMeses", Integer.parseInt(meses));
            }
            pedir((Button) boton, api -> facturar(api, codigos, solicitud), f -> {
                CARRITO.vaciar();
                startActivity(new Intent(this, ComprasActivity.class));
                finish();
            });
        } catch (JSONException e) {
            avisar("No se pudo preparar la compra");
        }
    }

    private static JSONObject facturar(Api api, JSONArray asientos, JSONObject solicitud) throws Api.ErrorApi, JSONException {
        String reserva = api.enviar("/reservas", new JSONObject().put("asientos", asientos)).getString("id");
        try {
            return api.enviar("/facturas", solicitud.put("reservaId", reserva));
        } catch (Api.ErrorApi e) {
            try {
                api.eliminar("/reservas/" + reserva); // give the seats back
            } catch (Api.ErrorApi ignorado) {
                // The reservation expires by itself; the first error is the useful one.
            }
            throw e;
        }
    }
}
