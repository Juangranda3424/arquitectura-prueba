// Mashup: stadiums of our API + Leaflet + OpenStreetMap + browser location + OSRM routes.
import { api } from './api.js';

const OSRM = 'https://router.project-osrm.org/route/v1/driving/';
const MANIOBRAS = { depart: 'Salga', arrive: 'Llegada', turn: 'Gire', 'new name': 'Continúe', continue: 'Continúe', merge: 'Incorpórese',
  'on ramp': 'Tome el acceso', 'off ramp': 'Tome la salida', fork: 'En la bifurcación', 'end of road': 'Al final de la vía, gire',
  roundabout: 'Entre en la rotonda', rotary: 'Entre en la rotonda' };
const GIROS = { left: 'a la izquierda', right: 'a la derecha', 'slight left': 'levemente a la izquierda', 'slight right': 'levemente a la derecha',
  'sharp left': 'cerrado a la izquierda', 'sharp right': 'cerrado a la derecha', straight: 'recto', uturn: 'en U' };

const texto = (etiqueta, contenido, clase = '') => Object.assign(document.createElement(etiqueta), { textContent: contenido, className: clase });
const km = (m) => `${(m / 1000).toLocaleString('es-EC', { maximumFractionDigits: 1 })} km`;
const tiempo = (s) => { const min = Math.round(s / 60); return min < 60 ? `${min} min` : `${Math.floor(min / 60)} h ${min % 60} min`; };

export async function mapa(vista) {
  const [estadios, partidos] = await Promise.all([api('GET', '/estadios'), api('GET', '/partidos')]);
  const sedes = estadios.filter((e) => Number.isFinite(e.latitud) && Number.isFinite(e.longitud));
  vista.innerHTML = `<h1>Cómo llegar al estadio</h1><p class="suave">Elija un estadio y su punto de partida para comparar las rutas en auto.</p>
    <div class="columnas"><div id="mapa"></div><aside class="panel">
      <label for="estadio">Estadio</label><select id="estadio"><option value="">Seleccione…</option></select><div id="datos"></div>
      <p><button id="ubicar" type="button">Usar mi ubicación</button></p><p class="suave" id="origen">También puede hacer clic en el mapa para marcar la salida.</p>
      <label for="criterio">Mejor ruta</label><select id="criterio"><option value="duration">Más rápida</option><option value="distance">Más corta</option></select>
      <div id="rutas" aria-live="polite"></div><p class="suave">Para calcular la ruta, su punto de partida se envía al servicio público OSRM. No lo guardamos.</p></aside></div>`;
  const $ = (s) => vista.querySelector(s);
  const L = window.L;
  if (!L) throw new Error('No se pudo cargar el mapa; revise la conexión a Internet');
  const m = L.map('mapa').setView([36, -98], 4);
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '© OpenStreetMap contributors' }).addTo(m);
  const trazos = L.layerGroup().addTo(m);
  let sede = null; let salida = null; let marca = null; let rutas = []; let pedido = 0;

  for (const e of sedes) {
    $('#estadio').append(new Option(`${e.nombre} · ${e.ciudad ?? ''}`, e.codigo));
    L.marker([e.latitud, e.longitud], { alt: e.nombre, title: e.nombre }).addTo(m).on('click', () => { $('#estadio').value = e.codigo; elegir(); });
  }

  function elegir() {
    sede = sedes.find((e) => e.codigo === $('#estadio').value) ?? null;
    $('#datos').replaceChildren();
    if (sede) {
      const enlace = texto('a', `Ver ${partidos.filter((p) => p.estadioCodigo === sede.codigo).length} partidos disponibles`);
      enlace.href = `#/partidos/${sede.codigo}`;
      $('#datos').append(texto('p', `${sede.ciudad ?? ''} · capacidad ${sede.capacidadTotal.toLocaleString('es-EC')}`), enlace);
      m.setView([sede.latitud, sede.longitud], 11);
    }
    calcular();
  }

  function partir(lat, lng, descripcion) {
    salida = [lat, lng];
    marca?.remove();
    marca = L.circleMarker(salida, { radius: 9, color: '#0b4f9c', fillOpacity: 0.9 }).addTo(m);
    $('#origen').textContent = descripcion;
    calcular();
  }

  async function calcular() {
    const turno = ++pedido;
    rutas = [];
    trazos.clearLayers();
    $('#rutas').replaceChildren();
    if (!sede || !salida) return;
    $('#rutas').append(texto('p', 'Calculando rutas…'));
    try {
      const puntos = `${salida[1]},${salida[0]};${sede.longitud},${sede.latitud}`;
      const r = await fetch(`${OSRM}${puntos}?alternatives=3&overview=full&geometries=geojson&steps=true`);
      const datos = await r.json();
      if (turno !== pedido) return;
      if (datos.code === 'NoRoute' || datos.code === 'NoSegment') throw new Error('No hay una ruta en auto desde ese punto. Marque otra salida en el mapa.');
      if (datos.code !== 'Ok') throw new Error('El servicio de rutas no está disponible. Intente más tarde.');
      rutas = datos.routes;
      mejor();
    } catch (e) {
      if (turno === pedido) $('#rutas').replaceChildren(texto('p', e instanceof TypeError ? 'El servicio de rutas no está disponible. Intente más tarde.' : e.message));
    }
  }

  function mejor() {
    const criterio = $('#criterio').value;
    if (rutas.length) dibujar(rutas.reduce((a, b) => (b[criterio] < a[criterio] ? b : a)));
  }

  function dibujar(elegida) {
    trazos.clearLayers();
    const trazo = (r, estilo) => L.geoJSON(r.geometry, { style: estilo }).addTo(trazos);
    rutas.filter((r) => r !== elegida).forEach((r) => trazo(r, { color: '#66727f', weight: 5, opacity: 0.7 }).on('click', () => dibujar(r)));
    m.fitBounds(trazo(elegida, { color: '#0b4f9c', weight: 6 }).getBounds(), { padding: [30, 30] });
    const lista = rutas.map((r, n) => {
      const b = texto('button', `Ruta ${n + 1}: ${km(r.distance)} · ${tiempo(r.duration)}`, r === elegida ? 'ruta' : 'ruta sec');
      b.type = 'button';
      b.setAttribute('aria-pressed', r === elegida);
      b.onclick = () => dibujar(r);
      return b;
    });
    const detalle = document.createElement('details');
    const pasos = document.createElement('ol');
    elegida.legs.flatMap((t) => t.steps).forEach((p) => {
      const giro = ['turn', 'fork', 'end of road', 'on ramp', 'off ramp'].includes(p.maneuver.type) ? GIROS[p.maneuver.modifier] ?? '' : '';
      pasos.append(texto('li', [MANIOBRAS[p.maneuver.type] ?? 'Continúe', giro, p.name && `por ${p.name}`, p.distance > 0 && `(${km(p.distance)})`].filter(Boolean).join(' ')));
    });
    detalle.append(texto('summary', 'Instrucciones del recorrido'), pasos);
    $('#rutas').replaceChildren(...lista, detalle);
  }

  $('#estadio').onchange = elegir;
  $('#criterio').onchange = mejor;
  m.on('click', (e) => partir(e.latlng.lat, e.latlng.lng, 'Salida: punto marcado en el mapa.'));
  $('#ubicar').onclick = () => {
    const fallo = () => { $('#origen').textContent = 'No se obtuvo su ubicación. Haga clic en el mapa para marcar la salida.'; };
    if (!navigator.geolocation) { fallo(); return; }
    navigator.geolocation.getCurrentPosition((p) => partir(p.coords.latitude, p.coords.longitude, 'Salida: su ubicación actual.'), fallo, { timeout: 10000 });
  };
}
