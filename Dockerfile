FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN printf '<settings><mirrors><mirror><id>google</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' > /tmp/settings.xml
RUN mvn -q -s /tmp/settings.xml -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
CMD ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
