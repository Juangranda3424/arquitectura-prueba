FROM payara/micro:6.2025.1-jdk17
COPY target/ticketpremium-api.war /opt/payara/deployments/ROOT.war
CMD ["--deploymentDir", "/opt/payara/deployments", "--contextroot", "/", "--nocluster"]
