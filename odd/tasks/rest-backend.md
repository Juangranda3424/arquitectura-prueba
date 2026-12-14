# Feature: RESTful Java backend (FIFA, Banco, TicketPremium)
Branch `feat/rest-backend` | Delivery `ask-on-risk` | Design reference: `docs/PLANIFICACION.md`
Runner: `mvn -f servers/pom.xml test` (unit), `scripts/integration-test.sh` (HTTP tests against a disposable Docker stack)

## Specs
- **S1 Separation.** Three independent systems, each with its own REST API and database. "Se debe evidenciar que el sistema de TICKET PREMIUM y el de la Federación de Fútbol son dos diferentes sistemas." No system reads another system's database. REST in Java (user decision, instead of the brief's SOAP).
- **S2 FIFA matches.** "FECHA mayor o igual que la fecha actual." The date used as "today" is configurable (seed matches ended 2026-07-19).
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

## Tasks
- [ ] T1 Docker stack, adjustment scripts, three API skeletons (S1, S12) | inline
- [ ] T2 FIFA API (S2, S3, S4) | inline
- [ ] T3 Banco API (S5, S6, S7) | inline
- [ ] T4 TicketPremium: login, catalogue, CRUD (S9) | inline
- [ ] T5 TicketPremium: purchase, report, seat lookup (S8, S10, S11) | inline
- [ ] T6 Usage guide, full suite, independent verification (S1-S12) | inline + odd-verify (high-risk items 2 auth, 4 concurrency)

Out of scope here, next features: web, console, desktop and mobile clients; AWS (last, implemented by the user).

## Log
- L1 2026-12-14, user, verbatim: "Tengo que hacer este proyecto con resfullJava, lee los documentos y crea primero la planificacion."
- L2 2026-12-14, user, verbatim: "no te olvides java y restufull con bd en la nube con aws, pero AWS lo voy a implementar al final."
- L3 2026-12-14, user, verbatim: "Aplica ODD para el plan, a prioriza la onstruccion en RESFULL java"
- L4 Writers: none delegated; T2 and T3 are independent but T4-T5 depend on both and share conventions, so the parent writes inline. RDD is off (global), so no native review.
- L5 The reference date applies only to match availability in FIFA. A global shifted clock would go backwards on every restart. Bank movements are seeded relative to the creation date instead.
- L6 2026-12-14, user, verbatim: "Todo esto va subiendo a este repo https://github.com/Juangranda3424/arquitectura-prueba.git". Authorized credential: the HTTPS GitHub session already configured. Push `main` and the feature branch per finished task, never force.
