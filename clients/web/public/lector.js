// Reads ticket QR codes with the camera (html5-qrcode) or typed by hand.
let activo = null;

export async function detenerLector() {
  const anterior = activo;
  activo = null;
  if (anterior?.isScanning) await anterior.stop().catch(() => {});
}

export function lector(vista, consultar) {
  vista.innerHTML = `<h1>Leer entrada</h1><p class="suave">Escanee el código QR de la entrada o escriba su código.</p>
    <div class="columnas"><div class="panel"><button id="camara">Usar la cámara</button><div id="video"></div>
      <form><label for="codigo">Código de la entrada</label><input id="codigo" required><br><br><button>Consultar</button></form></div>
    <div id="entrada" aria-live="polite"></div></div>`;
  const salida = vista.querySelector('#entrada');
  const boton = vista.querySelector('#camara');
  const mostrar = async (codigo) => {
    vista.querySelector('#codigo').value = codigo;
    try {
      salida.innerHTML = await consultar(codigo);
    } catch (e) {
      salida.innerHTML = '<div class="panel"><b></b></div>';
      salida.querySelector('b').textContent = e.message;
    }
  };
  vista.querySelector('form').onsubmit = (e) => { e.preventDefault(); mostrar(vista.querySelector('#codigo').value.trim()); };
  boton.onclick = async () => {
    boton.disabled = true;
    try {
      await detenerLector();
      activo = new window.Html5Qrcode('video');
      await activo.start({ facingMode: 'environment' }, { fps: 10, qrbox: 220 }, async (texto) => {
        await detenerLector();
        boton.disabled = false;
        mostrar(texto);
      }, () => {});
    } catch {
      activo = null;
      boton.disabled = false;
      salida.innerHTML = '<div class="panel">No se pudo usar la cámara. Revise el permiso o escriba el código.</div>';
    }
  };
}
