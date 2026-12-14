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
- [x] T1 Restore console and desktop clients, check them against the current API (S1-S5) | inline | ccb9858
- [x] T2 Android client in Java (S1-S5) | inline | commit "feat(clients): add android client"
- [x] T3 Guide, plan and delivery | inline | same commit as T2

## Log
- L1 2026-12-14, user, verbatim: "Aplica ODD para los demas clientes"
- L2 Supersedes "solo es web" in `odd/tasks/rest-backend.md` (L8, L13). Console and desktop are restored from commit 47fffa7.
- L3 Assumption: administration, reports and mashups stay in the web client; the brief asks the other clients only for S1-S3.
- L4 Checked on a disposable stack: console bought two matches on credit and, after a refused credit, the seat was free again; desktop bought one seat in cash; Android bought two seats on credit in the emulator (API 34) and showed the amortization.
- L5 Android: 3 unit tests pass (totals, toggling a seat, 20-seat limit). They were written together with the class, so no RED was observed. Not checked: refused payment in the app, Wi-Fi connection.
- L6 Incident: the first adb commands had no target device and reached the user's phone instead of the emulator. From then on every command names its device. The user later offered the phone; the app was installed there with their consent.
- L7 Risk: none (new clients; no API or database change).
