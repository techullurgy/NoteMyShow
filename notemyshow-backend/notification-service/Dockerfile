# Build context is the repository root: the backend includes ../notemyshow-common and
# ../gradle/app.versions.toml. From the root: docker build -f notemyshow-backend/notification-service/Dockerfile .
FROM gradle:9.9.3-jdk25 AS build
WORKDIR /workspace
COPY gradle/*.toml gradle/source-layout.gradle gradle/
COPY notemyshow-common notemyshow-common
COPY notemyshow-backend notemyshow-backend
RUN gradle --no-daemon -q -p notemyshow-backend :notification-service:bootJar \
 && find notemyshow-backend/notification-service/build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} /workspace/app.jar \;

FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
COPY --from=build /workspace/app.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
