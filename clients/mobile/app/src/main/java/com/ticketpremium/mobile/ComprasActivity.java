package com.ticketpremium.mobile;

import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Invoices of the customer, newest first. */
public class ComprasActivity extends PantallaBase {

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setTitle("Mis compras");
        pedir(null, api -> api.lista("/mis-compras"), facturas -> {
            if (facturas.length() == 0) {
                texto(contenido, "Aún no tiene compras.", 17, false);
            }
            for (int i = 0; i < facturas.length(); i++) {
                mostrar(facturas.getJSONObject(i));
            }
        });
    }

    private void mostrar(JSONObject f) throws JSONException {
        LinearLayout ficha = new LinearLayout(this);
        ficha.setOrientation(LinearLayout.VERTICAL);
        ficha.setPadding(0, dp(8), 0, dp(16));
        contenido.addView(ficha);
        boolean credito = f.has("creditoCodigo");
        texto(ficha, f.getString("numero"), 17, true);
        texto(ficha, f.getString("estado") + " · " + (f.getString("metodoPago").equals("EFECTIVO") ? "Efectivo" : "Crédito directo"), 14, false);
        JSONArray detalles = f.getJSONArray("detalles");
        for (int i = 0; i < detalles.length(); i++) {
            JSONObject d = detalles.getJSONObject(i);
            texto(ficha, d.getString("equipoLocal") + " vs " + d.getString("equipoVisitante") + "\n" + d.getString("localidad") + ", "
                    + d.getString("fila") + d.getInt("numero") + ": " + dinero(centavos(d, "precio")) + "\nOcupante: "
                    + d.getString("ocupanteNombre"), 15, false);
        }
        texto(ficha, "Subtotal: " + dinero(centavos(f, "subtotal")) + "\nDescuento: " + dinero(centavos(f, "descuento")) + "\nIVA: "
                + dinero(centavos(f, "iva")) + "\nTotal: " + dinero(centavos(f, "total")), 15, false);
        if (credito) {
            String ruta = "/facturas/" + f.getString("numero") + "/amortizacion";
            boton(ficha, "Ver tabla de amortización", v -> pedir(v, api -> api.lista(ruta), cuotas -> {
                ficha.removeView(v);
                amortizacion(ficha, cuotas);
            }));
        }
    }

    private void amortizacion(LinearLayout ficha, JSONArray cuotas) throws JSONException {
        StringBuilder t = new StringBuilder(String.format("%3s %10s %10s %10s %11s", "#", "Cuota", "Interés", "Capital", "Saldo"));
        for (int i = 0; i < cuotas.length(); i++) {
            JSONObject c = cuotas.getJSONObject(i);
            t.append(String.format(Locale.US, "%n%3d %10.2f %10.2f %10.2f %11.2f", c.getInt("numero"), c.getDouble("valorCuota"),
                    c.getDouble("interesPagado"), c.getDouble("capitalPagado"), c.getDouble("saldo")));
        }
        TextView tabla = texto(formulario(), t.toString(), 13, false);
        ((LinearLayout) tabla.getParent()).removeView(tabla);
        tabla.setTypeface(Typeface.MONOSPACE);
        HorizontalScrollView marco = new HorizontalScrollView(this);
        marco.addView(tabla);
        ficha.addView(marco);
    }
}
