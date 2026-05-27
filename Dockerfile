FROM payara/micro:6.2025.10-jdk21
COPY target/citydrop-0.1.war $DEPLOY_DIR
