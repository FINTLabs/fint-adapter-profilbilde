FROM eclipse-temurin:17-jdk-noble AS builder
WORKDIR /home/gradle
COPY . .
ARG apiVersion
ARG version=0.0.1-SNAPSHOT
RUN sh ./gradlew --no-daemon "-PapiVersion=${apiVersion}" "-Pversion=${version}" build

FROM eclipse-temurin:17-noble
ENV JAVA_TOOL_OPTIONS=-XX:+ExitOnOutOfMemoryError
COPY --from=builder /home/gradle/build/deps/external/*.jar /data/
COPY --from=builder /home/gradle/build/deps/fint/*.jar /data/
COPY --from=builder /home/gradle/build/libs/fint-adapter-profilbilde-*.jar /data/fint-adapter-profilbilde.jar
VOLUME /images
CMD ["java", "-jar", "/data/fint-adapter-profilbilde.jar"]
