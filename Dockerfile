# ── Stage 1: build ────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app
COPY pom.xml .

# Add Lombok annotation processor to pom.xml for compilation
RUN sed -i '/<\/plugins>/i \
            <plugin>\
                <groupId>org.apache.maven.plugins</groupId>\
                <artifactId>maven-compiler-plugin</artifactId>\
                <version>3.11.0</version>\
                <configuration>\
                    <annotationProcessorPaths>\
                        <path>\
                            <groupId>org.projectlombok</groupId>\
                            <artifactId>lombok</artifactId>\
                            <version>1.18.30</version>\
                        </path>\
                    </annotationProcessorPaths>\
                </configuration>\
            </plugin>' pom.xml

# Download dependencies first (layer cache)
RUN mvn dependency:go-offline -q

COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Stage 2: runtime ───────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=builder /app/target/franchise-api-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
