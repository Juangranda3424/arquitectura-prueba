# TicketPremium · Mundial FIFA 2026

Venta de boletos con tres sistemas REST independientes en Java (Jakarta EE) y SQL Server.

| Sistema | Dirección | Base de datos |
|---|---|---|
| Cliente web | http://localhost:8090 | — |
| TicketPremium API | http://localhost:8080/api/v1 | `TicketPremiumDB` |
| FIFA API | http://localhost:8081/api/v1 | `FifaDB` |
| Banco API | http://localhost:8082/api/v1 | `BancoDB` |

## Puesta en marcha

Requisitos: Docker con Compose, JDK 17 o superior y Maven.

```bash
cp .env.example .env                      # cambiar las contraseñas
mvn -f servers/pom.xml package            # compila las tres API
docker compose up -d --build --wait fifa-api banco-api ticketpremium-api web
```

La primera vez tarda alrededor de un minuto mientras se crean las bases.

## Clientes

Los cuatro muestran partidos y localidades, compran en efectivo o a crédito y muestran las facturas. Necesitan las API encendidas. Los comandos se ejecutan desde la raíz.

| Cliente | Carpeta | Comando |
|---|---|---|
| Web | `clients/web` | `docker compose up -d --build web` y abrir http://localhost:8090 |
| Consola | `clients/console` | `mvn -q -f clients/console/pom.xml compile exec:java` |
| Escritorio (Swing) | `clients/desktop` | `mvn -q -f clients/desktop/pom.xml compile exec:java` |
| Móvil (Android) | `clients/mobile` | Ver abajo |

La administración, el reporte y los mashups están solo en la web. Consola y escritorio usan otra dirección si se define `TICKET_URL`.

**Móvil en un teléfono por USB** (con la depuración USB activada):

```bash
export ANDROID_HOME=~/Android/Sdk
cd clients/mobile && ./gradlew assembleDebug
adb -d install -r app/build/outputs/apk/debug/app-debug.apk
adb -d reverse tcp:8080 tcp:8080     # repetir cada vez que se reconecte el cable
```

Por Wi-Fi no hace falta `adb reverse`: en la app, menú **Servidor**, escriba `http://IP-DE-LA-COMPUTADORA:8080/api/v1`. En el emulador funciona sin configurar nada.

## Variables de entorno (`.env`)

| Variable | Uso |
|---|---|
| `MSSQL_SA_PASSWORD` | Administrador del SQL Server local |
| `FIFA_DB_PASSWORD`, `BANCO_DB_PASSWORD`, `TICKET_DB_PASSWORD` | Usuario de cada API, con acceso solo a su base |
| `TZ` | Zona horaria |
| `SQL_PORT`, `TICKET_PORT`, `FIFA_PORT`, `BANCO_PORT`, `WEB_PORT` | Puertos locales |
| `DB_HOST`, `DB_PORT`, `DB_ADMIN_USER`, `DB_ADMIN_PASSWORD` | Solo para AWS |

Las contraseñas necesitan al menos 8 caracteres con mayúsculas, minúsculas, números y símbolos.

## Usuarios de demostración

| Usuario | Clave | Para probar |
|---|---|---|
| `monster@ticketpremium.com` | `Admin2026!` | Administración, reporte y consulta de asientos |
| `1718765439`, `1709876542`, `1712345683` | `Cliente2026!` | Efectivo y crédito (máximo 2 160,00) |
| `1712345691` | `Cliente2026!` | Crédito rechazado: no es cliente del banco |

Son claves públicas de demostración: cámbielas antes de publicar el sistema.

Para ver cada motivo de rechazo: `GET http://localhost:8082/api/v1/clientes/{cedula}/elegibilidad` con `1712345680` (menor de 25 años), `1712345681` (inactivo) o `1712345682` (sin depósito en el último mes).

## Servicios principales

| Servicio | Ruta |
|---|---|
| Partidos disponibles | FIFA `GET /partidos/disponibles` |
| Localidades con precio y disponibilidad | FIFA `GET /partidos/{codigo}/localidades` |
| Disminuir la disponibilidad | FIFA `POST /reservas` y `POST /reservas/{id}/confirmacion` |
| Sujeto de crédito y monto máximo | Banco `GET /clientes/{cedula}/elegibilidad` y `/monto-maximo` |
| Crédito y amortización | Banco `POST /creditos` y `GET /creditos/{codigo}/amortizacion` |
| Compra | TicketPremium `POST /reservas` y `POST /facturas` |
| Reporte de ventas | TicketPremium `GET /admin/reportes/ventas/{partido}` |
| Factura, cliente y ocupante de un asiento | TicketPremium `GET /admin/asientos/{codigo}` |
| Conversión de moneda | TicketPremium `GET /conversion?importe=100&origen=USD&destino=MXN` |
| QR de una entrada y su lectura | TicketPremium `GET /facturas/{numero}/entradas/{asiento}/qr` y `GET /admin/entradas/{codigo}` |
| Estadios con coordenadas | TicketPremium `GET /estadios` |
| CRUD | TicketPremium `/admin/paises`, `/estadios`, `/localidades`, `/partidos`, `/clientes` |

Las API de FIFA y Banco no piden autenticación: son de uso interno y sus puertos solo se abren en `localhost`. No los exponga a Internet.

Las rutas privadas de TicketPremium usan la cabecera `Authorization: Bearer <token>`, con el token de `POST /auth/login`.

## Fechas de los partidos

Los datos originales iban del 11/06/2026 al 19/07/2026. `database/migrations/02_current_dates.sql` los corre 27 semanas en las bases de FIFA y TicketPremium: ahora van del **17/12/2026 al 24/01/2027**, con los mismos días de la semana y horarios. FIFA usa la fecha real, así que un partido deja de mostrarse al día siguiente de jugarse.

`APP_REFERENCE_DATE` ya no se lee del `.env`; si la línea sigue ahí, no tiene efecto.

## Mashups

Adaptan al proyecto los tres mashups del taller de EurekaBank. Necesitan conexión a Internet.

| Mashup del taller | En TicketPremium | Servicios externos |
|---|---|---|
| Conversión monetaria | Total del carrito y de la factura en pesos mexicanos, dólares canadienses o euros | Frankfurter, consultado desde Java |
| Códigos QR | Una entrada con QR por asiento; el administrador la lee en "Leer QR" y ve la factura, el comprador y el ocupante | ZXing en Java y `html5-qrcode` para la cámara |
| Mapa y mejor ruta | "Cómo llegar": ubicación actual o punto marcado, rutas alternativas, más rápida o más corta, e instrucciones | Leaflet, OpenStreetMap y OSRM |

- El QR identifica la entrada; no es un medio de pago, porque el enunciado solo admite efectivo y crédito directo.
- Desde Ecuador no hay ruta en auto hasta los estadios: para la demostración, marque en el mapa un punto cercano al estadio.
- La cámara y la ubicación solo funcionan en `localhost` o con HTTPS.

## Pruebas

```bash
mvn -f servers/pom.xml package     # pruebas unitarias
scripts/integration-test.sh        # pruebas HTTP en un entorno desechable
```

## Paso a AWS

1. Crear una instancia de Amazon RDS for SQL Server y permitir el puerto 1433 solo desde su IP.
2. Completar `DB_HOST`, `DB_PORT`, `DB_ADMIN_USER` y `DB_ADMIN_PASSWORD` en `.env`.
3. Ejecutar otra vez `docker compose up -d --build --wait fifa-api banco-api ticketpremium-api web`. El servicio `db-init` crea las bases y los usuarios en RDS.

No hay que cambiar código. Este paso aún no se ha probado contra una instancia real.

## Si todos los créditos se rechazan

Los depósitos de prueba se crean con la fecha de instalación. Pasado un mes hay que renovarlos con `database/adjustments/banco_movimientos.sql`.

Más detalles: [planificación](docs/PLANIFICACION.md).
