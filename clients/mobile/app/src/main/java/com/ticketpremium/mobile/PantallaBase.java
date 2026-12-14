package com.ticketpremium.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONException;
import org.json.JSONObject;

/** Session, cart and interface helpers shared by every screen. */
abstract class PantallaBase extends Activity {

    interface Tarea<T> {
        T ejecutar(Api api) throws Api.ErrorApi, JSONException;
    }

    interface Resultado<T> {
        void recibir(T valor) throws JSONException;
    }

    /** The emulator reaches the computer at 10.0.2.2; a phone on USB, at localhost after "adb reverse tcp:8080 tcp:8080". */
    private static final String SERVIDOR = "http://" + (Build.HARDWARE.equals("ranchu") ? "10.0.2.2" : "localhost") + ":8080/api/v1";
    private static final ExecutorService HILO = Executors.newSingleThreadExecutor();

    static final Carrito CARRITO = new Carrito();
    static String token;
    static String nombreUsuario = "";
    static String cedulaUsuario = "";

    protected LinearLayout contenido;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setPadding(dp(16), dp(12), dp(16), dp(24));
        ScrollView marco = new ScrollView(this);
        marco.addView(contenido);
        // Android 15+ draws behind the system bars.
        marco.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 35) {
                android.graphics.Insets b = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime()
                        | WindowInsets.Type.displayCutout());
                v.setPadding(b.left, b.top, b.right, b.bottom);
            }
            return insets;
        });
        setContentView(marco);
    }

    protected int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    static String dinero(long centavos) {
        return String.format(Locale.US, "$%,.2f", centavos / 100.0);
    }

    static long centavos(JSONObject origen, String campo) throws JSONException {
        return Math.round(origen.getDouble(campo) * 100);
    }

    protected TextView texto(LinearLayout destino, String valor, int tamano, boolean destacado) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamano);
        t.setPadding(0, dp(4), 0, dp(4));
        t.setTextColor(getColor(destacado ? R.color.oro : android.R.color.white));
        destino.addView(t);
        return t;
    }

    protected Button boton(LinearLayout destino, String valor, View.OnClickListener accion) {
        Button b = new Button(this);
        b.setText(valor);
        b.setAllCaps(false);
        b.setOnClickListener(accion);
        destino.addView(b);
        return b;
    }

    protected EditText campo(LinearLayout destino, String etiqueta, String valor) {
        TextView rotulo = texto(destino, etiqueta, 14, false);
        EditText e = new EditText(this);
        e.setId(View.generateViewId());
        e.setSingleLine();
        e.setText(valor);
        rotulo.setLabelFor(e.getId());
        destino.addView(e);
        return e;
    }

    protected LinearLayout formulario() {
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setPadding(dp(20), dp(8), dp(20), 0);
        return f;
    }

    private SharedPreferences preferencias() {
        return getSharedPreferences("ajustes", MODE_PRIVATE);
    }

    protected void avisar(String mensaje) {
        new AlertDialog.Builder(this).setMessage(mensaje).setPositiveButton("Aceptar", null).show();
    }

    /** Calls the API in the background; the result or the error arrives on the interface thread. */
    protected <T> void pedir(View bloqueado, Tarea<T> tarea, Resultado<T> resultado) {
        Api api = new Api(preferencias().getString("servidor", SERVIDOR), token);
        if (bloqueado != null) {
            bloqueado.setEnabled(false);
        }
        HILO.execute(() -> {
            T valor = null;
            String error = null;
            try {
                valor = tarea.ejecutar(api);
            } catch (Api.ErrorApi e) {
                error = e.getMessage();
            } catch (JSONException | ClassCastException e) {
                error = "El servidor envió una respuesta inesperada";
            }
            T recibido = valor;
            String fallo = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (bloqueado != null) {
                    bloqueado.setEnabled(true);
                }
                try {
                    if (fallo == null) {
                        resultado.recibir(recibido);
                    } else {
                        avisar(fallo);
                    }
                } catch (JSONException e) {
                    avisar("El servidor envió una respuesta inesperada");
                }
            });
        });
    }

    /** Runs the action now, or after a successful login. */
    protected void conSesion(Runnable accion) {
        if (token != null) {
            accion.run();
            return;
        }
        LinearLayout f = formulario();
        EditText usuario = campo(f, "Cédula o correo", "");
        EditText clave = campo(f, "Clave", "");
        clave.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("Iniciar sesión").setView(f).setNegativeButton("Cancelar", null)
                .setPositiveButton("Entrar", (d, w) -> pedir(null, api -> api.enviar("/auth/login", new JSONObject()
                        .put("usuario", usuario.getText().toString().trim()).put("clave", clave.getText().toString())), s -> {
                            JSONObject cliente = s.getJSONObject("cliente");
                            token = s.getString("token");
                            cedulaUsuario = cliente.getString("cedula");
                            nombreUsuario = cliente.getString("nombre") + " " + cliente.getString("apellido");
                            accion.run();
                        })).show();
    }

    protected void cambiarServidor() {
        LinearLayout f = formulario();
        EditText servidor = campo(f, "Dirección de la API", preferencias().getString("servidor", SERVIDOR));
        servidor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        TextView ayuda = texto(f, "Con cable USB use localhost; por Wi-Fi, la IP de la computadora.", 13, false);
        ayuda.setGravity(Gravity.START);
        new AlertDialog.Builder(this).setTitle("Servidor").setView(f).setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", (d, w) -> {
                    preferencias().edit().putString("servidor", servidor.getText().toString().trim().replaceAll("/+$", "")).apply();
                    token = null;
                    recreate();
                }).show();
    }
}
