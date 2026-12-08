# Imagem de produção da API Agrofácil (Java 21 + Spring Boot 4), pronta para Render ou VPS.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app && mkdir -p /data/files && chown app:app /data/files
USER app
COPY --from=build /src/target/agrofacil-api-*.jar /app/app.jar
EXPOSE 8080
# Limite de 60% de heap mantém folga para metaspace/OpenHTMLtoPDF em containers de 512 MB (Render Free).
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60.0", "-jar", "/app/app.jar"]
