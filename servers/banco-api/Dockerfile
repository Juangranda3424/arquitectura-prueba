FROM payara/micro:6.2025.1-jdk17
COPY target/banco-api.war /opt/payara/deployments/ROOT.war
CMD ["--deploymentDir", "/opt/payara/deployments", "--contextroot", "/", "--nocluster"]
