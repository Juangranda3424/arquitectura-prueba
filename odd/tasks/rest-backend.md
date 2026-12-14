# Feature: RESTful Java backend (FIFA, Banco, TicketPremium)
Branch `feat/rest-backend` | Delivery `ask-on-risk` | Design reference: `docs/PLANIFICACION.md`
Runner: `mvn -f servers/pom.xml test` (unit), `scripts/integration-test.sh` (HTTP tests against a disposable Docker stack)

## Specs
- **S1 Separation.** Three independent systems, each with its own REST API and database. "Se debe evidenciar que el sistema de TICKET PREMIUM y el de la Federación de Fútbol son dos diferentes sistemas." No system reads another system's database. REST in Java (user decision, instead of the brief's SOAP).
- **S2 FIFA matches.** "FECHA mayor o igual que la fecha actual." "Today" is the real date; the seed matches are moved 27 weeks ahead (2026-12-17 to 2027-01-24). Only the tests set another date.
- **S3 FIFA localities.** "Solo se deberán desplegar las localidades cuya DISPONIBILIDAD sea mayor a cero. Este web service debe recibir como parámetro el código del partido". Includes price. Availability = number of sellable seats.
- **S4 FIFA decrement.** "Web Service que decrementa el valor de la DISPONIBILIDAD. Este Web Service será invocado cuando el cliente compre un boleto de determinada localidad." Reservation is all-or-nothing, lasts 10 minutes, a seat is never sold twice.
- **S5 Credit eligibility.** Customer exists and is active; "al menos posea una transacción de depósito en el último mes"; "no sea menor de 25 años si género es masculino"; "actualmente no tenga un crédito activo en el banco".
- **S6 Credit maximum.** "((Promedio Depósitos – Promedio Retiros) * 30%) * 6" over the last 3 months (brief text says 35%; percentage configurable). Approve when price <= maximum.
- **S7 Amortization.** Fixed monthly instalment, 3 to 18 months, 16.5% yearly. Columns: # Cuota, Valor Cuota, Interés Pagado, Capital Pagado, Saldo. Example: 450 over 6 months = 78.65, first interest 6.19, final balance 0.00.
- **S8 Invoice.** "debe incluir el valor de IVA", "se puede comprar varios partidos y varias localidades por partido". Cash gets "un descuento del 12% del precio de venta"; credit calls the bank first. VAT 15% (screenshot): 200.00 - 24.00 + 26.40 = 202.40.
- **S9 CRUD.** "CRUD ... países, estadios, localidades, partidos, clientes"; administrators only. Deletes never remove invoices.
- **S10 Report.** "Resumen de Ventas de un Partido": match, date, and per locality: Localidad, Vendidos, Total recaudado.
- **S11 Seat lookup.** Seat status per match: bought, reserved or free; "identificar esa localidad en que factura fue comprada por que cliente y quien está sentado en esa localidad" (administrators only).
- **S12 Configuration.** Database URL, user and password come from environment variables so AWS can be adopted last without code changes. No secrets in Git.
- **S13 Mashups.** "Además debe incluir las funcionalidades de los talleres de MASHUPS vistos en clases." From the EurekaBank workshop: currency conversion through an external REST service, QR generation and reading, and a map with the current location, alternative routes and the best one by time or distance.

## Tasks
- [x] T1 Docker stack, adjustment scripts, three API skeletons (S1, S12) | inline | 8218eda
- [x] T2 FIFA API (S2, S3, S4) | inline | 0571be4
- [x] T3 Banco API (S5, S6, S7) | inline | 6cde191
- [x] T4 TicketPremium: login, catalogue, CRUD (S9) | inline | d41edf9
- [x] T5 TicketPremium: purchase, report, seat lookup (S8, S10, S11) | inline | d41edf9
- [x] T6 Usage guide, full suite, independent verification (S1-S12) | inline + odd-verify (high-risk items 2 auth, 4 concurrency) | closing commit
- [x] T7 Mashups: currency, QR tickets, map and routes (S13) | inline | commit "feat: add workshop mashups"
- [x] T8 Current match dates in both databases, real date in the compose file (S2) | inline | commit "fix: move matches to current dates"

Also delivered: web client, the only client in scope. Pending: AWS (last, implemented by the user).

## Log
- L1 2026-12-14, user, verbatim: "Tengo que hacer este proyecto con resfullJava, lee los documentos y crea primero la planificacion."
- L2 2026-12-14, user, verbatim: "no te olvides java y restufull con bd en la nube con aws, pero AWS lo voy a implementar al final."
- L3 2026-12-14, user, verbatim: "Aplica ODD para el plan, a prioriza la onstruccion en RESFULL java"
- L4 Writers: none delegated; T2 and T3 are independent but T4-T5 depend on both and share conventions, so the parent writes inline. RDD is off (global), so no native review.
- L5 The reference date applies only to match availability in FIFA. A global shifted clock would go backwards on every restart. Bank movements are seeded relative to the creation date instead.
- L6 2026-12-14, user, verbatim: "Todo esto va subiendo a este repo https://github.com/Juangranda3424/arquitectura-prueba.git". Authorized credential: the HTTPS GitHub session already configured. Push `main` and the feature branch per finished task, never force.
- L7 2026-12-14, user, verbatim: "Para las variables de entorno mandame cuales tengo que poner. Es un proyecto que tengo que acabar en 1 hora a lo mucho."
- L8 2026-12-14, user, verbatim: "solo es web". Mobile client dropped; console and desktop already existed and stay as optional.
- L9 RED/GREEN observed: FIFA 7 failing then passing, Banco 4, TicketPremium 8, JSON validation errors 1. Final run on a fresh database: 21 HTTP tests and 8 unit tests pass.
- L10 Outage check: bank frozen during a credit purchase returned 202 PENDIENTE; the retry later left the invoice EMITIDA, the credit ACTIVO and the seat VENDIDO.
- L11 Independent verification: no double sale and no permission bypass. D1 (validation errors returned as HTML) fixed. D2 (FIFA and Banco without authentication) accepted: ports bound to localhost, documented. D3 (generic conflict code when two invoices race) accepted as harmless.
- L12 Not verified: a real AWS RDS instance. Teacher approval of REST instead of SOAP is pending. Risk: items 2 and 4 (auth, concurrency), verified independently.
- L13 2026-12-14, user, verbatim: "Borra todo lo que no sea para la WEB. creo que estabas hacieno escritorio y movil, solo necesito la funcionalidad web". Console and desktop clients deleted (last present in commit 47fffa7); mobile never existed. The three APIs stay because the web client needs them.
- L14 2026-12-14, user: gave the workshop "TALLER MASHUP EUREKABANK JAVA_MySQL.docx" ("aqui esta el taller") as the missing mashup definition.
- L15 T7 RED 3 failing, GREEN 24 HTTP tests on a new database. Migration applied over a database with invoices and repeated without effect. Browser check: two alternative routes compared, no-route message from Ecuador, conversion to MXN, QR shown, camera opened with a simulated device. Not checked: scanning a printed QR with a real camera.
- L16 Adaptation: the workshop uses QR to pay shops; here it identifies tickets, because the brief allows only cash and direct credit. Risk: item 1 (adds columns to existing tables; additive and repeatable).
- L17 2026-12-14, user, verbatim: "Las fechas de la BD deben ser actuales, actualizalo" and "actualiza la data y el compose". Replaces L5: no reference date in normal use.
- L18 Risk: item 1 (changes stored match dates). Checked: repeated run changes nothing, both databases match, matches created by an administrator are not touched.
