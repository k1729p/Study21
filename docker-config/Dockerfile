FROM maven:3.9.11-eclipse-temurin-25 AS maven_tool
COPY pom.xml /tmp/
COPY src /tmp/src/
WORKDIR /tmp/
RUN mvn clean package -DskipTests

FROM eclipse-temurin:25
COPY --from=maven_tool /tmp/target/Study21-jar-with-dependencies.jar application.jar