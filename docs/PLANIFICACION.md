# Planificación: TicketPremium FIFA 2026 con RESTful Java

> **Estado (14/12/2026):** terminadas las fases 0 a 4 (las tres API y la web). Consola y escritorio también funcionan, pero el alcance quedó en la web; el cliente móvil no se hará. Falta AWS. Para instalar, ver el [README](../README.md).

Se construirán **tres sistemas independientes** (FIFA, Banco y TicketPremium) que se integran mediante servicios REST en Java, más **cuatro clientes** (consola, escritorio, web y móvil). Cada sistema tiene su propia aplicación, su propio puerto y su propia base de datos SQL Server. Se desarrolla con las bases en Docker y, al final, **las bases se migran a la nube en AWS**.

> **Advertencia:** el enunciado exige *"Web Services que utilicen el protocolo SOAP y como herramienta JAVA"*. Este plan usa RESTful Java por decisión del estudiante; conviene tener la aprobación del docente. Ver [decisión D1](#2-decisiones-por-confirmar).

## 1. Arquitectura

```text
 Consola   Escritorio   Web (MVC)   Móvil
    └──────────┴─────┬─────┴──────────┘
                     │ REST/JSON
             ┌───────▼────────┐
             │ TicketPremium  │──► TicketPremiumDB
             │ API     :8080  │
             └───┬────────┬───┘
            REST │        │ REST
        ┌────────▼──┐  ┌──▼─────────┐
        │ FIFA API  │  │ Banco API  │
        │ :8081     │  │ :8082      │
        └────┬──────┘  └──┬─────────┘
          FifaDB        BancoDB
```

**Reglas de la arquitectura**

- Ningún sistema lee la base de datos de otro. Toda integración pasa por REST.
- Los clientes solo hablan con TicketPremium, que a su vez consulta a FIFA y al Banco.
- FIFA es la autoridad sobre partidos disponibles, precios y estado de los asientos. TicketPremium es la autoridad sobre clientes y facturas.

### Tecnologías propuestas

| Elemento | Elección | Motivo |
|---|---|---|
| API REST | Jakarta EE 10: JAX-RS, CDI, JPA, Bean Validation | Es el estándar de RESTful Java |
| Servidor | Payara Micro 6 (`payara/micro:6.2025.1-jdk17`), un contenedor por sistema | Ya está descargado y consume poca memoria |
| Lenguaje | Java 17 (`maven.compiler.release=17`) | Coincide con el servidor; se compila con el JDK 25 instalado |
| Base de datos (desarrollo) | SQL Server 2022 en Docker | Los scripts entregados son T-SQL; la imagen ya está descargada |
| Base de datos (entrega) | Amazon RDS for SQL Server, una instancia con las tres bases | Mismo motor: se reutilizan los scripts y el código |
| Cliente de consola | Java con `java.net.http.HttpClient` | Sin dependencias de interfaz |
| Cliente de escritorio | Java Swing | Viene incluido en el JDK |
| Cliente web | HTML y JavaScript servidos por Nginx, que consumen la API REST | Cliente independiente del servidor; el CRUD se separa en modelo, servicio y recurso REST |
| Cliente móvil | Android nativo en Java | El SDK de Android está instalado |
| Pruebas | JUnit 5, y pruebas de integración contra SQL Server en Docker | |

### Preparación para AWS desde el inicio

La migración se hace al final, pero estas reglas se aplican desde la fase 0 para que solo cambie la configuración:

- El servidor, el usuario y la contraseña de cada base se leen de variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
- Las credenciales nunca se guardan en Git; solo se incluye un archivo `.env.example`.
- Cada API usa un usuario propio con acceso únicamente a su base, no el administrador.
- Los scripts de `database/` se pueden ejecutar tanto en Docker como en RDS.

### Estructura del repositorio

```text
PruebaJuan/
├── docs/                  planificación, modelo de datos, guía de uso
├── database/              scripts originales y scripts de ajuste
├── docker-compose.yml
├── servers/
│   ├── fifa-api/
│   ├── banco-api/
│   └── ticketpremium-api/
└── clients/
    ├── console/
    ├── desktop/
    ├── web/
    └── mobile/
```

Cada API se organiza en las capas `resource` (REST), `service` (reglas de negocio), `repository` (JPA), `model` y `dto`. TicketPremium agrega `client`, con los consumidores REST de FIFA y del Banco.

## 2. Decisiones por confirmar

El enunciado tiene contradicciones y vacíos. Si no hay otra indicación, se aplicará la propuesta.

| # | Problema | Propuesta |
|---|---|---|
| D1 | El enunciado pide SOAP; el estudiante eligió REST | **Decidido: RESTful Java.** Falta la aprobación del docente |
| D2 | El texto indica 35 % para el crédito máximo; la fórmula usa 30 % | 30 % (la fórmula), como valor configurable |
| D3 | "Talleres de MASHUPS vistos en clases" no están descritos | Mapa del estadio con Leaflet y OpenStreetMap. Se necesita la lista de talleres |
| D4 | No se indica el valor del IVA | 15 %, según la captura de la pantalla de pago |
| D5 | "Ser cliente de la empresa que comercializa" no se puede comprobar en el Banco | TicketPremium valida su propio cliente; el Banco valida que exista y esté `ACTIVO` en su base |
| D6 | El enunciado pide que los clientes invoquen el servicio de partidos de FIFA | Lo consumen a través de TicketPremium |
| D7 | Alcance de AWS | Solo las bases de datos; las API siguen ejecutándose localmente |

## 3. Problemas encontrados en los scripts

Los scripts originales se conservan sin cambios. Las correcciones irán en archivos nuevos dentro de `database/`.

| # | Problema verificado | Consecuencia | Solución |
|---|---|---|---|
| P1 | El último partido es el 19/07/2026 y la fecha actual es 14/12/2026 | `FECHA >= hoy` devuelve **cero partidos** | Fecha de referencia configurable (`APP_REFERENCE_DATE`) en FIFA, que decide qué partidos están disponibles |
| P2 | Ninguna cédula coincide entre los clientes de TicketPremium y los del Banco | **Todo crédito sería rechazado** | Registrar en ambos sistemas los clientes de prueba |
| P3 | El Banco no tiene cuentas ni movimientos | No se puede evaluar ningún crédito | Agregar cuentas, depósitos y retiros de tres meses |
| P4 | `Amortizaciones` no guarda interés, capital ni saldo | No se puede mostrar la tabla solicitada | Agregar `InteresPagado`, `CapitalPagado` y `Saldo` |
| P5 | Los partidos PAR-073 a PAR-104 tienen distinto estadio o fecha en FIFA y TicketPremium | Datos contradictorios en pantalla | Sincronizar TicketPremium desde los datos de FIFA |
| P6 | No se registra quién ocupa cada asiento | No se cumple "quién está sentado en esa localidad" | Agregar `OcupanteCedula` y `OcupanteNombre` a `DetallesFactura` |
| P7 | Nada impide vender dos veces el mismo asiento | Riesgo de doble venta | Índice único sobre `DetallesFactura.AsientoCodigo` |
| P8 | Eliminar un cliente elimina sus facturas en cascada | Pérdida de información contable | Quitar la cascada y rechazar el borrado con `409` |
| P9 | Nombres mal escritos: "Canadáá", "Haitííí", "Panamáá" | Textos y banderas incorrectos | Script de corrección |
| P10 | Los scripts de datos no eliminan clientes antes de insertarlos | Falla la segunda ejecución | Cargar los datos una sola vez, al crear el contenedor |

Además, `Capacidad` representa el aforo total (por ejemplo, 82 500), pero solo se generan 230 asientos por partido. La **disponibilidad** se calculará contando los asientos `LIBRE`, no a partir de `Capacidad`.

## 4. Servicios REST

Todas las rutas comienzan con `/api/v1`. Los errores usan un formato JSON común y los códigos `400`, `401`, `403`, `404`, `409` y `422`.

### FIFA

| Método y ruta | Función |
|---|---|
| `GET /partidos/disponibles` | Partidos con fecha mayor o igual a la actual |
| `GET /partidos/{codigo}/localidades` | Localidades con precio y disponibilidad mayor a cero |
| `GET /partidos/{codigo}/asientos` | Estado de cada asiento |
| `POST /reservas` | Reserva temporal de asientos por 10 minutos |
| `POST /reservas/{id}/confirmacion` | Marca los asientos como vendidos y disminuye la disponibilidad |
| `DELETE /reservas/{id}` | Libera los asientos |

La tabla `Asientos` de FIFA recibirá una columna `ReservaId` para identificar al dueño de cada reserva.

### Banco

| Método y ruta | Función |
|---|---|
| `GET /clientes/{cedula}/elegibilidad` | Indica si es sujeto de crédito y los motivos de rechazo |
| `GET /clientes/{cedula}/monto-maximo` | Monto máximo autorizado |
| `POST /creditos` | Reevalúa las reglas, aprueba y crea la amortización |
| `GET /creditos/{codigo}/amortizacion` | Tabla de amortización |
| `POST /creditos/anulaciones` | Revierte un crédito si la venta no pudo completarse |

`POST /creditos` recibirá el número de factura como referencia única: repetir la solicitud no creará un segundo crédito.

### TicketPremium

| Grupo | Rutas principales |
|---|---|
| Sesión | `POST /auth/login`, `POST /auth/registro` |
| Catálogo | `GET /partidos`, `GET /partidos/{codigo}/localidades`, `GET /partidos/{codigo}/asientos` |
| Compra | `POST /reservas`, `DELETE /reservas/{id}`, `POST /facturas` |
| Consultas | `GET /mis-compras`, `GET /facturas/{numero}` |
| Administración (solo `ADMIN`) | CRUD de `/admin/paises`, `/admin/estadios`, `/admin/localidades`, `/admin/partidos` y `/admin/clientes` |
| Reportes (solo `ADMIN`) | `GET /admin/reportes/ventas/{partido}`, `GET /admin/asientos/{codigo}` |

La factura, el cliente y el ocupante de un asiento solo serán visibles para el administrador. Los demás usuarios verán únicamente el estado del asiento.

## 5. Reglas de negocio

### Factura

```text
Subtotal  = suma de precios de los asientos
Descuento = 12 % del subtotal (solo en efectivo)
IVA       = 15 % de (Subtotal - Descuento)
Total     = Subtotal - Descuento + IVA
```

Comprobación con la captura del enunciado: 200,00 − 24,00 + 26,40 = **202,40**.

Una factura admite varios partidos y varias localidades por partido. Los precios se obtienen siempre en el servidor, nunca del cliente.

### Crédito directo

El solicitante debe cumplir todas estas condiciones:

1. Ser cliente registrado (ver D5).
2. Tener al menos un depósito en el último mes.
3. Si es de género masculino, tener 25 años o más.
4. No tener un crédito activo.

```text
Monto máximo = (promedio de depósitos - promedio de retiros) × 30 % × 6     [últimos 3 meses]
Cuota        = Valor / ((1 - (1 + i)^-n) / i)     con i = 16,5 % / 12  y  3 ≤ n ≤ 18
```

El crédito se aprueba si el total de la factura es menor o igual al monto máximo.

**Caso de prueba del enunciado:** 450,00 a 6 meses produce una cuota de **78,65** y un primer interés de 6,19 (comprobado). Al redondear cada fila a dos decimales queda un centavo de saldo; la última cuota lo absorbe para cerrar en 0,00.

### Flujo de compra

1. El usuario selecciona asientos y TicketPremium solicita la reserva a FIFA.
2. FIFA reserva **todos o ninguno**. Si alguno está ocupado, responde `409`.
3. El usuario elige la forma de pago e indica los ocupantes.
4. TicketPremium guarda la factura como `PENDIENTE`. Si el pago es a crédito, el Banco evalúa, aprueba y genera la amortización.
5. TicketPremium confirma la reserva en FIFA.
6. Con la confirmación, la factura pasa a `EMITIDA`.

Si el Banco rechaza el crédito, la factura se anula y la reserva sigue vigente para pagar en efectivo. Si FIFA rechaza la confirmación, se anulan el crédito y la factura. Si alguno no responde, la factura permanece `PENDIENTE` y el sistema reintenta cada 30 segundos. Para ello, `Facturas` tendrá las columnas `Estado`, `ReservaId` y `CreditoCodigo`.

## 6. Fases

Cada fase termina con algo que se puede demostrar.

| Fase | Contenido | Se considera terminada cuando |
|---|---|---|
| 0. Base | Git, Docker Compose, scripts de ajuste y proyectos Maven | Las tres bases se crean con un comando y las tres API responden |
| 1. FIFA | Partidos, localidades, asientos y reservas | Dos reservas simultáneas del mismo asiento producen un éxito y un `409` |
| 2. Banco | Elegibilidad, monto máximo, crédito y amortización | Pasan el caso de 450,00 y un caso de rechazo por cada regla |
| 3. TicketPremium | Sesión, CRUD, compra, factura y reporte | Se compra en efectivo y a crédito, y cada fallo revierte la operación |
| 4. Web | Pantallas de las capturas, mapa SVG, administración y mashups | Se completa una compra desde el navegador |
| 5. Consola | Partidos, localidades y compra | Se completa una compra desde la terminal |
| 6. Escritorio | Las mismas funciones con mapa de asientos | Se completa una compra desde JavaFX |
| 7. Móvil | Las mismas funciones en Android | Se completa una compra desde el emulador |
| 8. AWS | Instancia RDS, red y usuarios, carga de scripts y cambio de variables de entorno | Las tres API funcionan contra RDS sin cambios de código |
| 9. Cierre | Prueba integral contra AWS, guía de instalación y guion de demostración | Otra persona levanta el proyecto siguiendo la guía |

**Orden:** las fases 1 y 2 son independientes entre sí; la 3 depende de ambas; las fases 4 a 7 dependen de la 3; AWS se implementa al final, en la fase 8. Si el tiempo es limitado, la web tiene prioridad porque concentra más requisitos: CRUD, reporte, mapa y mashups.

### Pantallas web

Inicio, catálogo de partidos, selección de asientos, carrito y pago, mis compras, administración, reporte de ventas, y consulta de ocupante por asiento.

## 7. Riesgos

| Riesgo | Mitigación |
|---|---|
| Que no se acepte REST en lugar de SOAP | Consultar al docente cuanto antes. La lógica en `service` permitiría cambiar la capa de exposición |
| Venta doble de un asiento | Actualización condicionada al estado `LIBRE`, índice único y prueba de concurrencia |
| Fallo entre sistemas durante la compra | Estado `PENDIENTE`, reintentos y anulación |
| Memoria limitada (15 GB) con cuatro contenedores y el emulador | Payara Micro, límites de memoria y un dispositivo físico si es necesario |
| Incompatibilidad de las herramientas de Android con JDK 25 | Usar el JDK incluido en Android Studio o instalar JDK 17 |
| Costos inesperados en AWS | Revisar el precio de la instancia antes de crearla, configurar una alerta de presupuesto y eliminarla después de la entrega |
| Base de datos expuesta a Internet | Permitir el puerto 1433 solo desde la IP autorizada y exigir conexión cifrada |
| Mayor latencia con la base en la nube | Evitar consultas repetidas por asiento y usar un pool de conexiones |
| Falla de conexión durante la demostración | Conservar el entorno Docker como respaldo |
| Contraseñas de los usuarios de prueba desconocidas (solo hay hashes BCrypt) | Definir contraseñas nuevas en los datos de prueba |

## 8. Lista de requisitos

- [x] Tres sistemas separados, con tres bases de datos
- [x] Servicios FIFA: partidos, localidades y disminución de disponibilidad
- [ ] Clientes: web, consola y escritorio listos; móvil fuera de alcance
- [x] Compra de varios partidos y localidades en una factura con IVA
- [x] Reporte de ventas por partido: localidad, vendidos y total recaudado
- [x] CRUD con MVC de países, estadios, localidades, partidos y clientes
- [x] Pago en efectivo con 12 % de descuento
- [x] Crédito directo con sus reglas y tabla de amortización
- [x] Mapa del estadio con asientos libres, reservados y comprados
- [x] Consulta de factura, cliente y ocupante por asiento
- [ ] Mashups de los talleres de clase
- [ ] Bases de datos en AWS (fase final)

## Siguiente paso

Crear la instancia de AWS y completar las variables `DB_HOST`, `DB_PORT`, `DB_ADMIN_USER` y `DB_ADMIN_PASSWORD`.
