FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/
RUN sh mvnw -B -ntp clean package

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN mkdir -p /app/database && chown 10001:10001 /app/database
COPY --from=build /build/target/*.jar /app/estacionamento.jar
USER 10001:10001
ENV SPRING_H2_CONSOLE_ENABLED=false
ENTRYPOINT ["java", "-jar", "/app/estacionamento.jar"]
