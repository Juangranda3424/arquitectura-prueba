import { api, imagen, sesion } from './api.js';
import { mapa } from './mapa.js';
import { detenerLector, lector } from './lector.js';

const $ = (selector, base = document) => base.querySelector(selector);
const vista = $('#vista');
const esc = (v) => String(v ?? '').replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);
const dinero = (n) => (Number(n) || 0).toLocaleString('es-EC', { style: 'currency', currency: 'USD' });
const fecha = (f) => new Date(f).toLocaleString('es-EC', { dateStyle: 'medium', timeStyle: 'short' });
const ruta = (v) => encodeURIComponent(v);

const carrito = {
  get items() { return JSON.parse(sessionStorage.getItem('carrito') || '[]'); },
  set items(v) { sessionStorage.setItem('carrito', JSON.stringify(v)); menu(); },
};

function avisar(texto, error = false) {
  const a = $('#aviso');
  a.textContent = texto;
  a.className = `ver ${error ? 'error' : ''}`;
  clearTimeout(avisar.reloj);
  avisar.reloj = setTimeout(() => { a.className = ''; }, 6000);
}

/** Runs an action with its button disabled and shows any failure. */
async function ejecutar(boton, accion) {
  if (boton) boton.disabled = true;
  try { await accion(); } catch (e) { avisar(e.message, true); menu(); } finally { if (boton) boton.disabled = false; }
}

/** Shows a USD amount in the currency the user picks, with rates from an external service. */
function conversor(contenedor, importe) {
  contenedor.innerHTML = `<label for="moneda">Ver el total en otra moneda</label><select id="moneda"><option value="">Dólar estadounidense</option><option value="MXN">Peso mexicano</option><option value="CAD">Dólar canadiense</option><option value="EUR">Euro</option></select><p id="convertido" aria-live="polite"></p>`;
  const convertir = async () => {
    const moneda = $('#moneda').value;
    $('#convertido').textContent = '';
    if (!moneda) return;
    const c = await api('GET', `/conversion?importe=${importe().toFixed(2)}&origen=USD&destino=${moneda}`);
    if ($('#moneda')?.value !== moneda) return;
    $('#convertido').innerHTML = `<b>${c.resultado.toLocaleString('es-EC', { style: 'currency', currency: moneda, currencyDisplay: 'code' })}</b><br><span class="suave">Tasa ${c.tasa}, de Frankfurter. Valor referencial: se cobra en dólares.</span>`;
  };
  $('#moneda').onchange = () => ejecutar(null, convertir);
  return () => ejecutar(null, convertir);
}

function menu() {
  const enlaces = [['#/partidos', 'Partidos'], ['#/mapa', 'Cómo llegar'], ['#/carrito', `Carrito (${carrito.items.length})`]];
  if (sesion.datos) enlaces.push(['#/compras', 'Mis compras']);
  if (sesion.esAdmin) enlaces.push(['#/admin/partidos', 'Administración'], ['#/reporte', 'Ventas'], ['#/asiento', 'Asientos'], ['#/lector', 'Leer QR']);
  $('#menu').innerHTML = enlaces.map(([h, t]) => `<a href="${h}" ${location.hash === h ? 'aria-current="page"' : ''}>${t}</a>`).join('');
  const c = sesion.datos?.cliente;
  $('#usuario').innerHTML = c ? `<span class="oro">${esc(c.nombre)} (${esc(c.rol)})</span> <button class="sec" id="salir">Cerrar sesión</button>`
    : '<a class="boton" href="#/login">Iniciar sesión</a>';
  $('#salir')?.addEventListener('click', async () => {
    await api('DELETE', '/auth/sesion').catch(() => {});
    sesion.guardar(null); carrito.items = []; location.hash = '#/login';
  });
}

const tarjeta = (p) => `<article class="panel"><div class="vs"><span>${esc(p.equipoLocal)}</span><span class="oro">VS</span><span>${esc(p.equipoVisitante)}</span></div>
  <div class="oro">${esc(p.estadio)}</div><p class="suave">${esc(p.ciudad)}<br>${fecha(p.fechaHora)}</p><a class="boton" href="#/partido/${ruta(p.codigo)}">Ver asientos</a></article>`;

async function partidos(estadio) {
  let lista = await api('GET', '/partidos');
  if (estadio) lista = lista.filter((p) => p.estadioCodigo === estadio);
  vista.innerHTML = `<h1>Catálogo de partidos</h1><p class="suave">Mundial FIFA 2026 · ${lista.length} partidos disponibles</p>
    <label for="buscar">Buscar equipo, estadio o ciudad</label><input id="buscar" type="search"><div class="rejilla"></div>`;
  const pintar = () => {
    const t = $('#buscar').value.toLowerCase();
    $('.rejilla').innerHTML = lista.filter((p) => [p.equipoLocal, p.equipoVisitante, p.estadio, p.ciudad].join(' ').toLowerCase().includes(t)).map(tarjeta).join('')
      || '<p>No hay partidos que coincidan.</p>';
  };
  $('#buscar').oninput = pintar;
  pintar();
}

async function partido(codigo) {
  const [lista, localidades, asientos] = await Promise.all([api('GET', '/partidos'),
    api('GET', `/partidos/${ruta(codigo)}/localidades`), api('GET', `/partidos/${ruta(codigo)}/asientos`)]);
  const p = lista.find((x) => x.codigo === codigo);
  if (!p) throw new Error('El partido no está disponible');
  const zonas = Map.groupBy ? Map.groupBy(asientos, (a) => a.localidadCodigo) : asientos.reduce((m, a) => m.set(a.localidadCodigo, [...(m.get(a.localidadCodigo) || []), a]), new Map());
  const dibujar = (grupo) => {
    const filas = {};
    grupo.forEach((a) => (filas[a.fila] ??= []).push(a));
    return `<section class="zona"><h3>${esc(grupo[0].localidad)} · ${dinero(grupo[0].precio)}</h3>${Object.values(filas).map((f) => `<div class="fila">${f.map((a) =>
      `<button class="asiento ${a.estado}" data-c="${esc(a.codigo)}" aria-pressed="false" title="Fila ${a.fila}, asiento ${a.numero}: ${a.estado}" aria-label="${esc(a.localidad)}, fila ${a.fila}, asiento ${a.numero}, ${a.estado}" ${a.estado === 'LIBRE' || sesion.esAdmin ? '' : 'disabled'}>${a.fila}${a.numero}</button>`).join('')}</div>`).join('')}</section>`;
  };
  const grupos = [...zonas.values()];
  const palcos = grupos.filter((g) => g[0].localidad.startsWith('Palco'));
  const resto = grupos.filter((g) => !g[0].localidad.startsWith('Palco'));
  const mitad = Math.ceil(resto.length / 2);
  vista.innerHTML = `<h1>${esc(p.equipoLocal)} <span class="oro">vs</span> ${esc(p.equipoVisitante)}</h1><p class="suave">${esc(p.estadio)} · ${esc(p.ciudad)} · ${fecha(p.fechaHora)}</p>
    <div class="columnas"><div class="panel"><p class="leyenda"><span><i style="background:var(--libre)"></i>Libre</span><span><i style="background:var(--reservado)"></i>Reservado</span><span><i style="background:var(--vendido)"></i>Comprado</span><span><i style="background:#fff"></i>Seleccionado</span></p>
      <div class="tabla">${palcos.slice(0, 1).map(dibujar).join('')}${resto.slice(0, mitad).map(dibujar).join('')}<div class="cancha">CANCHA</div>${resto.slice(mitad).map(dibujar).join('')}${palcos.slice(1).map(dibujar).join('')}</div></div>
    <aside><div class="panel"><h2>Localidades</h2><table><tr><th>Localidad</th><th class="num">Precio</th><th class="num">Libres</th></tr>${localidades.map((l) => `<tr><td>${esc(l.descripcion)}</td><td class="num">${dinero(l.precio)}</td><td class="num">${l.disponibilidad}</td></tr>`).join('')}</table></div>
      <div class="panel"><h2>Tus entradas</h2><p id="resumen"></p><a class="boton" href="#/carrito">Ir al carrito</a></div></aside></div>`;
  const pintar = () => {
    const codigos = carrito.items.map((i) => i.codigo);
    vista.querySelectorAll('.asiento').forEach((b) => { const s = codigos.includes(b.dataset.c); b.classList.toggle('elegido', s); b.setAttribute('aria-pressed', s); });
    const total = carrito.items.reduce((t, i) => t + i.precio, 0);
    $('#resumen').textContent = codigos.length ? `${codigos.length} asientos · ${dinero(total)} más IVA` : 'Elija sus asientos en el mapa.';
  };
  vista.querySelectorAll('.asiento').forEach((b) => b.addEventListener('click', () => {
    const a = asientos.find((x) => x.codigo === b.dataset.c);
    if (a.estado !== 'LIBRE') { location.hash = `#/asiento/${ruta(a.codigo)}`; return; }
    const items = carrito.items;
    if (items.some((i) => i.codigo === a.codigo)) carrito.items = items.filter((i) => i.codigo !== a.codigo);
    else if (items.length >= 20) avisar('Puede comprar hasta 20 asientos por factura', true);
    else carrito.items = [...items, { ...a, titulo: `${p.equipoLocal} vs ${p.equipoVisitante}` }];
    pintar();
  }));
  pintar();
}

function verCarrito() {
  const items = carrito.items;
  if (!items.length) { vista.innerHTML = '<h1>Carrito</h1><p>Su carrito está vacío.</p><a class="boton" href="#/partidos">Buscar partidos</a>'; return; }
  if (!sesion.datos) { vista.innerHTML = '<h1>Carrito</h1><p>Inicie sesión para completar la compra.</p><a class="boton" href="#/login">Iniciar sesión</a>'; return; }
  const c = sesion.datos.cliente;
  vista.innerHTML = `<h1>Facturación</h1><form class="columnas"><div>
    ${sesion.esAdmin ? '<div class="panel"><h2>Cliente</h2><label for="cliente">Cédula del cliente que compra</label><input id="cliente" value="' + esc(c.cedula) + '" required></div>' : ''}
    ${items.map((i, n) => `<fieldset class="panel"><legend class="oro">${esc(i.titulo)}</legend><p>${esc(i.localidad)} · fila ${esc(i.fila)}, asiento ${i.numero} · <b>${dinero(i.precio)}</b> <button type="button" class="sec" data-quitar="${esc(i.codigo)}">Quitar</button></p>
      <label for="oc${n}">Cédula del ocupante</label><input id="oc${n}" maxlength="20" value="${esc(c.cedula)}" required><label for="on${n}">Nombre del ocupante</label><input id="on${n}" maxlength="200" value="${esc(`${c.nombre} ${c.apellido}`)}" required></fieldset>`).join('')}</div>
    <aside class="panel"><h2>Total a pagar</h2><label for="pago">Forma de pago</label><select id="pago"><option value="EFECTIVO">Efectivo (12 % de descuento)</option><option value="CREDITO_DIRECTO">Crédito directo</option></select>
      <div id="zonaPlazo" hidden><label for="plazo">Plazo en meses (3 a 18)</label><input id="plazo" type="number" min="3" max="18" value="6"></div><table id="totales"></table><div id="conversor"></div><br><button>Pagar ahora</button></aside></form>`;
  const efectivo = () => $('#pago').value === 'EFECTIVO';
  let total = 0;
  const convertir = conversor($('#conversor'), () => total);
  const pintar = () => {
    // Preview only; the server calculates the invoice.
    const sub = items.reduce((t, i) => t + i.precio, 0); const desc = efectivo() ? sub * 0.12 : 0; const iva = (sub - desc) * 0.15;
    $('#zonaPlazo').hidden = efectivo(); $('#plazo').disabled = efectivo();
    $('#totales').innerHTML = [['Subtotal', sub], ['Descuento (12 %)', -desc], ['IVA (15 %)', iva], ['Total', sub - desc + iva]].map(([t, v]) => `<tr><td>${t}</td><td class="num">${dinero(v)}</td></tr>`).join('');
    total = sub - desc + iva;
    convertir();
  };
  $('#pago').onchange = pintar; pintar();
  vista.querySelectorAll('[data-quitar]').forEach((b) => { b.onclick = () => { carrito.items = carrito.items.filter((i) => i.codigo !== b.dataset.quitar); verCarrito(); }; });
  $('form').onsubmit = (e) => {
    e.preventDefault();
    ejecutar($('form button:not([type])'), async () => {
      const ocupantes = items.map((i, n) => ({ asiento: i.codigo, cedula: $(`#oc${n}`).value, nombre: $(`#on${n}`).value }));
      const solicitud = { metodoPago: $('#pago').value, ocupantes };
      if (!efectivo()) solicitud.plazoMeses = Number($('#plazo').value);
      if (sesion.esAdmin) solicitud.clienteCedula = $('#cliente').value;
      const reserva = await api('POST', '/reservas', { asientos: items.map((i) => i.codigo) });
      let factura;
      try { factura = await api('POST', '/facturas', { ...solicitud, reservaId: reserva.id }); } catch (error) {
        await api('DELETE', `/reservas/${reserva.id}`).catch(() => {}); // free the seats so another payment can be tried
        throw error;
      }
      carrito.items = [];
      avisar(factura.estado === 'EMITIDA' ? 'Compra completada' : 'La compra quedó pendiente; se confirmará en unos minutos');
      location.hash = `#/factura/${factura.numero}`;
    });
  };
}

async function compras() {
  const lista = await api('GET', '/mis-compras');
  vista.innerHTML = `<h1>Mis compras</h1>${lista.length ? '' : '<p>Aún no tiene compras.</p>'}<div class="rejilla">${lista.map((f) => `<article class="panel"><div class="oro">${esc(f.numero)}</div><p>${fecha(f.fecha)} · ${esc(f.estado)}<br>${f.detalles.length} asientos · ${f.metodoPago === 'EFECTIVO' ? 'Efectivo' : 'Crédito directo'}</p><p><b>${dinero(f.total)}</b></p><a class="boton" href="#/factura/${ruta(f.numero)}">Ver factura</a></article>`).join('')}</div>`;
}

async function factura(numero) {
  const f = await api('GET', `/facturas/${ruta(numero)}`);
  const cuotas = f.creditoCodigo ? await api('GET', `/facturas/${ruta(numero)}/amortizacion`) : [];
  vista.innerHTML = `<h1>Factura</h1><p class="oro">${esc(f.numero)}</p><p class="suave">${fecha(f.fecha)} · Cliente ${esc(f.clienteCedula)} · ${esc(f.estado)} · ${f.metodoPago === 'EFECTIVO' ? 'Efectivo' : `Crédito directo a ${f.plazoMeses} meses`}</p>
    <div class="panel tabla"><table><tr><th>Partido</th><th>Localidad</th><th>Asiento</th><th>Ocupante</th><th class="num">Precio</th></tr>${f.detalles.map((d) => `<tr><td>${esc(d.equipoLocal)} vs ${esc(d.equipoVisitante)}<br><span class="suave">${esc(d.estadio)}, ${fecha(d.fechaHora)}</span></td><td>${esc(d.localidad)}</td><td>${esc(d.fila)}${d.numero}</td><td>${esc(d.ocupanteNombre)}<br><span class="suave">${esc(d.ocupanteCedula)}</span></td><td class="num">${dinero(d.precio)}</td></tr>`).join('')}
    ${[['Subtotal', f.subtotal], ['Descuento', -f.descuento], ['IVA', f.iva], ['Total', f.total]].map(([t, v]) => `<tr><td colspan="4" class="derecha">${t}</td><td class="num"><b>${dinero(v)}</b></td></tr>`).join('')}</table><div id="conversor"></div></div>
    ${f.estado === 'EMITIDA' ? `<div class="panel"><h2>Entradas</h2><p class="suave">Presente el código QR de cada asiento al ingresar al estadio.</p><div class="rejilla">${f.detalles.map((d, n) => `<figure class="entrada"><img id="qr${n}" width="200" height="200" alt="Código QR del asiento ${esc(d.asiento)}"><figcaption><b>${esc(d.equipoLocal)} vs ${esc(d.equipoVisitante)}</b><br>${esc(d.localidad)}, ${esc(d.fila)}${d.numero}<br>${esc(d.ocupanteNombre)}</figcaption></figure>`).join('')}</div></div>` : ''}
    ${cuotas.length ? `<div class="panel tabla"><h2>Tabla de amortización</h2><table><tr><th># Cuota</th><th class="num">Valor cuota</th><th class="num">Interés pagado</th><th class="num">Capital pagado</th><th class="num">Saldo</th></tr><tr><td>0</td><td></td><td></td><td></td><td class="num">${dinero(f.total)}</td></tr>${cuotas.map((q) => `<tr><td>${q.numero}</td><td class="num">${dinero(q.valorCuota)}</td><td class="num">${dinero(q.interesPagado)}</td><td class="num">${dinero(q.capitalPagado)}</td><td class="num">${dinero(q.saldo)}</td></tr>`).join('')}</table></div>` : ''}`;
  conversor($('#conversor'), () => f.total);
  if (f.estado === 'EMITIDA') {
    await Promise.all(f.detalles.map(async (d, n) => {
      const url = await imagen(`/facturas/${ruta(numero)}/entradas/${ruta(d.asiento)}/qr`);
      const img = $(`#qr${n}`);
      if (img) { img.onload = () => URL.revokeObjectURL(url); img.src = url; }
    }));
  }
}

const campo = ([id, etiqueta, tipo = 'text', requerido = true], valor = '') => {
  const req = requerido ? 'required' : '';
  const control = Array.isArray(tipo) ? `<select id="c-${id}" ${req}>${tipo.map((o) => `<option ${o === valor ? 'selected' : ''}>${o}</option>`).join('')}</select>`
    : `<input id="c-${id}" type="${tipo}" value="${esc(tipo === 'datetime-local' ? String(valor).slice(0, 16) : valor)}" ${tipo === 'number' ? 'step="any"' : ''} ${req}>`;
  return `<label for="c-${id}">${etiqueta}</label>${control}`;
};
const leer = (campos) => Object.fromEntries(campos.map(([id, , tipo]) => [id, tipo === 'number' && $(`#c-${id}`).value !== '' ? Number($(`#c-${id}`).value) : $(`#c-${id}`).value]).filter(([, v]) => v !== ''));

const CLIENTE = [['cedula', 'Cédula'], ['nombre', 'Nombre'], ['apellido', 'Apellido'], ['fechaNacimiento', 'Fecha de nacimiento', 'date'], ['genero', 'Género', ['MASCULINO', 'FEMENINO', 'OTRO']],
  ['telefono', 'Teléfono', 'tel', false], ['email', 'Correo', 'email', false], ['clave', 'Clave (mínimo 8 caracteres)', 'password', false]];

function login() {
  vista.innerHTML = `<div class="columnas"><form class="panel" id="entrar"><h1>Iniciar sesión</h1><label for="u">Cédula o correo</label><input id="u" autocomplete="username" required><label for="k">Clave</label><input id="k" type="password" autocomplete="current-password" required><br><br><button>Entrar</button></form>
    <form class="panel" id="registro"><h2>Crear cuenta</h2>${CLIENTE.map((c) => campo(c)).join('')}<br><br><button>Registrarme</button></form></div>`;
  const entrar = async (usuario, clave) => { sesion.guardar(await api('POST', '/auth/login', { usuario, clave })); location.hash = carrito.items.length ? '#/carrito' : '#/partidos'; };
  $('#entrar').onsubmit = (e) => { e.preventDefault(); ejecutar($('#entrar button'), () => entrar($('#u').value, $('#k').value)); };
  $('#registro').onsubmit = (e) => { e.preventDefault(); ejecutar($('#registro button'), async () => { const d = leer(CLIENTE); await api('POST', '/auth/registro', d); await entrar(d.cedula, d.clave); }); };
}

const TABLAS = {
  partidos: { titulo: 'Partidos', campos: [['codigo', 'Código (PAR-105)'], ['equipoLocal', 'Equipo local'], ['equipoVisitante', 'Equipo visitante'], ['fechaHora', 'Fecha y hora', 'datetime-local'], ['estadioCodigo', 'Código del estadio']] },
  paises: { titulo: 'Países', campos: [['codigo', 'Código'], ['nombre', 'Nombre'], ['continente', 'Continente', 'text', false]] },
  estadios: { titulo: 'Estadios', campos: [['codigo', 'Código'], ['nombre', 'Nombre'], ['ciudad', 'Ciudad', 'text', false], ['capacidadTotal', 'Capacidad', 'number'], ['paisCodigo', 'Código del país'], ['latitud', 'Latitud', 'number', false], ['longitud', 'Longitud', 'number', false]] },
  localidades: { titulo: 'Localidades', campos: [['codigo', 'Código'], ['descripcion', 'Descripción'], ['capacidad', 'Capacidad', 'number'], ['precioBase', 'Precio base', 'number'], ['estadioCodigo', 'Código del estadio']] },
  clientes: { titulo: 'Clientes', campos: [...CLIENTE, ['rol', 'Rol', ['CLIENTE', 'ADMIN']]] },
};

async function admin(tabla) {
  const { titulo, campos } = TABLAS[tabla];
  const filas = await api('GET', `/admin/${tabla}`);
  const clave = campos[0][0];
  const visibles = campos.filter(([id]) => id !== 'clave');
  vista.innerHTML = `<h1>Administración</h1><div class="pestanas">${Object.entries(TABLAS).map(([t, d]) => `<a class="boton" ${t === tabla ? 'aria-current="page"' : 'style="opacity:.6"'} href="#/admin/${t}">${d.titulo}</a>`).join('')}</div>
    <div class="columnas"><div class="panel tabla"><h2>${titulo} (${filas.length})</h2><table><tr>${visibles.map((c) => `<th>${c[1].replace(/ \(.*/, '')}</th>`).join('')}<th>Acciones</th></tr>${filas.map((f, n) => `<tr>${visibles.map(([id, , t]) => `<td>${esc(t === 'datetime-local' ? fecha(f[id]) : f[id])}</td>`).join('')}<td><button class="sec" data-e="${n}">Editar</button> <button class="sec" data-b="${n}">Eliminar</button></td></tr>`).join('')}</table></div><form class="panel"></form></div>`;
  const formulario = (fila) => {
    $('form').innerHTML = `<h2>${fila ? `Editar ${esc(fila[clave])}` : 'Nuevo registro'}</h2>${campos.map((c) => campo(c, fila?.[c[0]])).join('')}<br><br><button>Guardar</button> ${fila ? '<button type="button" class="sec" id="nuevo">Cancelar</button>' : ''}`;
    if (fila) { $(`#c-${clave}`).readOnly = true; $('#nuevo').onclick = () => formulario(); }
    $('form').onsubmit = (e) => { e.preventDefault(); ejecutar($('form button'), async () => {
      await api(fila ? 'PUT' : 'POST', `/admin/${tabla}${fila ? `/${ruta(fila[clave])}` : ''}`, leer(campos)); await admin(tabla); avisar('Registro guardado'); }); };
  };
  formulario();
  vista.querySelectorAll('[data-e]').forEach((b) => { b.onclick = () => { formulario(filas[b.dataset.e]); $('form').scrollIntoView({ block: 'nearest' }); }; });
  vista.querySelectorAll('[data-b]').forEach((b) => { b.onclick = () => { const k = filas[b.dataset.b][clave]; if (confirm(`¿Eliminar ${k}?`)) ejecutar(b, async () => { await api('DELETE', `/admin/${tabla}/${ruta(k)}`); await admin(tabla); avisar('Registro eliminado'); }); }; });
}

async function reporte(codigo) {
  const lista = await api('GET', '/admin/partidos');
  vista.innerHTML = `<h1>Resumen de ventas de un partido</h1><label for="p">Partido</label><select id="p"><option value="">Seleccione…</option>${lista.map((p) => `<option value="${esc(p.codigo)}" ${p.codigo === codigo ? 'selected' : ''}>${esc(`${p.codigo} · ${p.equipoLocal} vs ${p.equipoVisitante}`)}</option>`).join('')}</select><div id="r"></div>`;
  $('#p').onchange = () => { location.hash = `#/reporte/${$('#p').value}`; };
  if (!codigo) return;
  const r = await api('GET', `/admin/reportes/ventas/${ruta(codigo)}`);
  $('#r').innerHTML = `<div class="panel"><p><b>Partido:</b> ${esc(r.partido)}<br><b>Fecha:</b> ${fecha(r.fecha)}</p>${r.localidades.length ? `<table><tr><th>Localidad</th><th class="num">Vendidos</th><th class="num">Total recaudado</th></tr>${r.localidades.map((l) => `<tr><td>${esc(l.localidad)}</td><td class="num">${l.vendidos}</td><td class="num">${dinero(l.totalRecaudado)}</td></tr>`).join('')}</table><p class="suave">Suma de precios, sin descuento ni IVA.</p>` : '<p>Este partido aún no tiene ventas.</p>'}</div>`;
}

async function asiento(codigo = '') {
  vista.innerHTML = `<h1>Consulta de asiento</h1><form class="panel"><label for="a">Código del asiento</label><input id="a" value="${esc(codigo)}" placeholder="AS-L-PAR-045-3-A1" required><br><br><button>Consultar</button></form><div id="r"></div>`;
  $('form').onsubmit = (e) => { e.preventDefault(); location.hash = `#/asiento/${ruta($('#a').value)}`; };
  if (!codigo) return;
  const o = await api('GET', `/admin/asientos/${ruta(codigo)}`);
  $('#r').innerHTML = ocupacion(o);
}

const ocupacion = (o) => `<div class="panel"><p><b>Asiento:</b> ${esc(o.asiento)}</p><p><b>Factura:</b> <a href="#/factura/${ruta(o.factura)}">${esc(o.factura)}</a></p><p><b>Comprado por:</b> ${esc(o.clienteNombre)} ${esc(o.clienteApellido)} (${esc(o.clienteCedula)})</p><p><b>Ocupante:</b> ${esc(o.ocupanteNombre)} (${esc(o.ocupanteCedula)})</p></div>`;

const leerQr = () => lector(vista, async (codigo) => ocupacion(await api('GET', `/admin/entradas/${ruta(codigo)}`)));

function inicio() {
  vista.innerHTML = `<section class="panel"><h1>Mundial de Fútbol <span class="oro">2026</span></h1><p class="suave">Reserve sus boletos en los estadios de Estados Unidos, México y Canadá.</p><p><b class="oro">3</b> países · <b class="oro">48</b> selecciones · <b class="oro">104</b> partidos · <b class="oro">16</b> estadios</p><a class="boton" href="#/partidos">Ver partidos disponibles</a></section>`;
}

const RUTAS = { '': inicio, partidos, mapa: () => mapa(vista), partido, lector: leerQr, carrito: verCarrito, compras, factura, login, admin, reporte, asiento };

async function navegar() {
  const [nombre = '', parametro] = location.hash.replace(/^#\/?/, '').split('/').map(decodeURIComponent);
  menu();
  await detenerLector();
  vista.innerHTML = '<p class="suave">Cargando…</p>';
  try { await (RUTAS[nombre] || inicio)(parametro); } catch (e) { if (vista.textContent === 'Cargando…') vista.innerHTML = ''; avisar(e.message, true); menu(); }
  vista.focus({ preventScroll: true });
}
addEventListener('hashchange', navegar);
navegar();
