package com.ticketpremium.mobile;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** Available matches. */
public class PartidosActivity extends PantallaBase {

    private LinearLayout lista;
    private JSONArray partidos = new JSONArray();

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setTitle("Partidos disponibles");
        EditText buscar = campo(contenido, "Buscar equipo, estadio o ciudad", "");
        lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        contenido.addView(lista);
        buscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int c, int d) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int a, int c) {
                mostrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable e) {
            }
        });
        pedir(null, api -> api.lista("/partidos"), p -> {
            partidos = p;
            mostrar(buscar.getText().toString());
        });
    }

    private void mostrar(String filtro) {
        lista.removeAllViews();
        for (int i = 0; i < partidos.length(); i++) {
            JSONObject p = partidos.optJSONObject(i);
            String titulo = p.optString("equipoLocal") + " vs " + p.optString("equipoVisitante");
            String lugar = p.optString("estadio") + ", " + p.optString("ciudad");
            if ((titulo + lugar).toLowerCase(Locale.ROOT).contains(filtro.toLowerCase(Locale.ROOT))) {
                boton(lista, titulo + "\n" + lugar + "\n" + p.optString("fechaHora").replace('T', ' '),
                        v -> startActivity(new Intent(this, AsientosActivity.class).putExtra("codigo", p.optString("codigo"))
                                .putExtra("titulo", titulo)));
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Carrito").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        menu.add(0, 2, 1, "Mis compras");
        menu.add(0, 3, 2, "Cerrar sesión");
        menu.add(0, 4, 3, "Servidor");
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        menu.findItem(3).setVisible(token != null);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem opcion) {
        switch (opcion.getItemId()) {
            case 1 -> startActivity(new Intent(this, CarritoActivity.class));
            case 2 -> conSesion(() -> startActivity(new Intent(this, ComprasActivity.class)));
            case 3 -> cerrarSesion();
            case 4 -> cambiarServidor();
            default -> {
                return super.onOptionsItemSelected(opcion);
            }
        }
        return true;
    }

    private void cerrarSesion() {
        pedir(null, api -> {
            api.eliminar("/auth/sesion");
            return null;
        }, nada -> { });
        token = null;
        CARRITO.vaciar();
    }
}
