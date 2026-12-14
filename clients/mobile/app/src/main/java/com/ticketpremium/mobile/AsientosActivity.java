package com.ticketpremium.mobile;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Localities with price and availability, and the seat map of one match. */
public class AsientosActivity extends PantallaBase {

    private static final int LIBRE = Color.rgb(63, 163, 77);
    private static final int RESERVADO = Color.rgb(217, 123, 41);
    private static final int VENDIDO = Color.rgb(102, 114, 127);

    private record Datos(JSONArray localidades, JSONArray asientos) {
    }

    private TextView resumen;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setTitle(getIntent().getStringExtra("titulo"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        String ruta = "/partidos/" + getIntent().getStringExtra("codigo");
        pedir(null, api -> new Datos(api.lista(ruta + "/localidades"), api.lista(ruta + "/asientos")), this::mostrar);
    }

    private void mostrar(Datos datos) throws JSONException {
        contenido.removeAllViews();
        for (int i = 0; i < datos.localidades().length(); i++) {
            JSONObject l = datos.localidades().getJSONObject(i);
            texto(contenido, l.getString("descripcion") + ": " + dinero(centavos(l, "precio")) + " · "
                    + l.getInt("disponibilidad") + " libres", 15, false);
        }
        resumen = texto(contenido, "", 17, true);
        boton(contenido, "Ir al carrito", v -> startActivity(new Intent(this, CarritoActivity.class)));
        texto(contenido, "Verde: libre · Naranja: reservado · Gris: comprado · Amarillo: elegido", 13, false);
        Map<String, GridLayout> zonas = new LinkedHashMap<>();
        for (int i = 0; i < datos.asientos().length(); i++) {
            JSONObject a = datos.asientos().getJSONObject(i);
            String zona = a.getString("localidad");
            GridLayout rejilla = zonas.get(zona);
            if (rejilla == null) {
                rejilla = nuevaZona(zona);
                zonas.put(zona, rejilla);
            }
            int fila = a.getString("fila").charAt(0) - 'A';
            rejilla.addView(asiento(a), new GridLayout.LayoutParams(GridLayout.spec(fila), GridLayout.spec(a.getInt("numero") - 1)));
        }
        actualizarResumen();
    }

    private GridLayout nuevaZona(String nombre) {
        texto(contenido, nombre, 17, true);
        GridLayout rejilla = new GridLayout(this);
        HorizontalScrollView marco = new HorizontalScrollView(this);
        marco.addView(rejilla);
        contenido.addView(marco, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return rejilla;
    }

    private Button asiento(JSONObject a) throws JSONException {
        String estado = a.getString("estado");
        Asiento asiento = new Asiento(a.getString("codigo"), getIntent().getStringExtra("titulo"), a.getString("localidad"),
                a.getString("fila"), a.getInt("numero"), centavos(a, "precio"));
        Button b = new Button(this);
        b.setText(asiento.fila() + asiento.numero());
        b.setTextSize(12);
        b.setPadding(0, 0, 0, 0);
        b.setMinimumWidth(0);
        b.setMinWidth(dp(48));
        b.setMinHeight(dp(48));
        b.setMinimumHeight(0);
        b.setContentDescription(asiento.localidad() + ", fila " + asiento.fila() + ", asiento " + asiento.numero() + ", " + estado);
        boolean libre = estado.equals("LIBRE");
        b.setEnabled(libre);
        pintar(b, asiento, libre ? LIBRE : estado.equals("RESERVADO") ? RESERVADO : VENDIDO);
        b.setOnClickListener(v -> {
            if (!CARRITO.alternar(asiento)) {
                avisar("Puede comprar hasta " + Carrito.MAXIMO + " asientos por factura");
            }
            pintar(b, asiento, LIBRE);
            actualizarResumen();
        });
        return b;
    }

    private static void pintar(Button b, Asiento asiento, int color) {
        boolean elegido = CARRITO.contiene(asiento.codigo());
        b.setSelected(elegido);
        b.setTextColor(elegido ? Color.BLACK : Color.WHITE);
        b.setBackgroundTintList(ColorStateList.valueOf(elegido ? Color.YELLOW : color));
    }

    private void actualizarResumen() {
        resumen.setText(CARRITO.lista().size() + " asientos elegidos · " + dinero(CARRITO.totales(false)[0]) + " más IVA");
    }
}
