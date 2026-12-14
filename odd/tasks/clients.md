# Feature: console, desktop and mobile clients
Branch `feat/clients` | Delivery `ask-on-risk` | Builds on `odd/tasks/rest-backend.md`
Runner: `mvn -f clients/console/pom.xml compile`, `mvn -f clients/desktop/pom.xml compile`, `gradle -p clients/mobile assembleDebug test`; behavior is checked against the running REST APIs

## Specs
- **S1 Four clients.** "deberá crear un cliente de consola, escritorio, web y móvil que invoque el Web Service especificado en el punto 3 de la aplicación anterior." Every client lists the available matches (through TicketPremium, which asks FIFA).
- **S2 Localities.** "Funcionalidad que despliegue las localidades con su respectivo precio para el espectáculo seleccionado en la funcionalidad 1."
- **S3 Purchase.** "Funcionalidad que registre la compra de boletos y genere la factura final ... debe incluir el valor de IVA ... se puede comprar varios partidos y varias localidades por partido." Cash and direct credit; a failed purchase gives the seats back.
- **S4 Invoice.** Shows totals and, for credit, the amortization table. "Mis compras" lists earlier invoices.
- **S5 Configuration.** The API address can be changed without editing code.

## Tasks
- [ ] T1 Restore console and desktop clients, check them against the current API (S1-S5) | inline
- [ ] T2 Android client in Java (S1-S5) | inline
- [ ] T3 Guide, plan and delivery | inline

## Log
- L1 2026-12-14, user, verbatim: "Aplica ODD para los demas clientes"
- L2 Supersedes "solo es web" in `odd/tasks/rest-backend.md` (L8, L13). Console and desktop are restored from commit 47fffa7.
- L3 Assumption: administration, reports and mashups stay in the web client; the brief asks the other clients only for S1-S3.
