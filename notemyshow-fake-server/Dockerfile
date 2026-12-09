# Build context is the repository root: the fake compiles notemyshow-backend's domain sources and
# includes ../notemyshow-common. From the root: docker build -f notemyshow-fake-server/Dockerfile .
FROM gradle:9.9.3-jdk25 AS build
WORKDIR /workspace
COPY gradle/*.toml gradle/source-layout.gradle gradle/
COPY notemyshow-common notemyshow-common
COPY notemyshow-backend notemyshow-backend
COPY notemyshow-fake-server notemyshow-fake-server
RUN gradle --no-daemon -q -p notemyshow-fake-server installDist

FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
COPY --from=build /workspace/notemyshow-fake-server/build/install/notemyshow-fake-server /app
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["/app/bin/notemyshow-fake-server"]
