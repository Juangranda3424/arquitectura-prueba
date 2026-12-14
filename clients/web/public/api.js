// Model: the only place that talks to the TicketPremium REST API.
const BASE = '/api/v1';

export const sesion = {
  get datos() { return JSON.parse(sessionStorage.getItem('sesion') || 'null'); },
  guardar(datos) { datos ? sessionStorage.setItem('sesion', JSON.stringify(datos)) : sessionStorage.removeItem('sesion'); },
  get esAdmin() { return this.datos?.cliente.rol === 'ADMIN'; },
};

/** Downloads a protected image and returns a URL for an <img>. */
export async function imagen(ruta) {
  const r = await fetch(BASE + ruta, { headers: { Authorization: `Bearer ${sesion.datos?.token}` } });
  if (!r.ok) throw new Error('No se pudo cargar el código QR');
  return URL.createObjectURL(await r.blob());
}

export async function api(metodo, ruta, cuerpo) {
  const cabeceras = { 'Content-Type': 'application/json' };
  if (sesion.datos) cabeceras.Authorization = `Bearer ${sesion.datos.token}`;
  const r = await fetch(BASE + ruta, { method: metodo, headers: cabeceras, body: cuerpo && JSON.stringify(cuerpo) });
  const datos = r.status === 204 ? null : await r.json().catch(() => null);
  if (r.ok) return datos;
  if (r.status === 401 && sesion.datos) sesion.guardar(null);
  throw new Error([datos?.mensaje || 'El servicio no está disponible', ...(datos?.detalles || [])].join('. '));
}
