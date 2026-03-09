# FROM registry.redhat.io/jboss-eap-8/eap8-openjdk11
FROM quay.io/wildfly/wildfly:latest-jdk21

# COPY target/jboss-spring-app.war /opt/eap/standalone/deployments/
COPY target/jboss-spring-app.war /opt/jboss/wildfly/standalone/deployments/

EXPOSE 8080

# CMD ["/opt/eap/bin/standalone.sh", "-b", "0.0.0.0"]
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]