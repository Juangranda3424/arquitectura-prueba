# Settings of the disposable test stack. Source it, do not execute it.
export MSSQL_SA_PASSWORD='It_only_2026!' FIFA_DB_PASSWORD='It_fifa_2026!' BANCO_DB_PASSWORD='It_banco_2026!' \
  TICKET_DB_PASSWORD='It_ticket_2026!' FIFA_REFERENCE_DATE=2026-12-26 \
  SQL_PORT=24330 TICKET_PORT=28080 FIFA_PORT=28081 BANCO_PORT=28082 WEB_PORT=28090
export FIFA_URL=http://localhost:28081/api/v1 BANCO_URL=http://localhost:28082/api/v1 TICKET_URL=http://localhost:28080/api/v1
compose() { docker compose -p ticketpremium-it --env-file /dev/null "$@"; }
unset DB_HOST DB_PORT DB_ADMIN_USER DB_ADMIN_PASSWORD
