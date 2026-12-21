FROM eclipse-temurin:27-jre

LABEL "ORG.opencontainers.image.authors"="OpenJDK Community"

COPY target/accounts-*.jar /app/accounts.jar
ENTRYPOINT ["java", "-jar", "/app/accounts.jar"]