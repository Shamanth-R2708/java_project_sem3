# Builds the app, then prepares a class archive so that it starts quickly on a small server.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
# Online copies are for demonstrations: data lives in memory and returns to the samples on every start.
ENV SPRING_DATASOURCE_URL="jdbc:h2:mem:oota;DB_CLOSE_DELAY=-1" \
    SERVER_FORWARD_HEADERS_STRATEGY=native \
    JAVA_TOOL_OPTIONS="-Xmx200m -Xss512k -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:ReservedCodeCacheSize=48m"
COPY --from=build /src/target/oota.jar oota.jar
RUN java -Djarmode=tools -jar oota.jar extract --destination run && rm oota.jar \
    && java -XX:ArchiveClassesAtExit=oota.jsa -Dspring.context.exit=onRefresh -jar run/oota.jar \
    && useradd --system oota
USER oota
EXPOSE 8080
CMD ["java", "-XX:SharedArchiveFile=oota.jsa", "-jar", "run/oota.jar"]
