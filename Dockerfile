# Stage 1: build the WAR with Maven on Java 8
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
COPY images ./images
COPY icons ./icons
RUN --mount=type=cache,target=/root/.m2 mvn -B package

# Stage 2: run it on Java 8 + Tomcat 6.0.41, like the university server
FROM eclipse-temurin:8-jre
ADD --checksum=sha256:2eb2812b42f3559690542fcb9ea0c1f43dd0b0b7dca19787640c2b7755b0f953 \
    https://archive.apache.org/dist/tomcat/tomcat-6/v6.0.41/bin/apache-tomcat-6.0.41.tar.gz /tmp/tomcat.tar.gz
RUN mkdir /opt/tomcat \
    && tar -xzf /tmp/tomcat.tar.gz -C /opt/tomcat --strip-components=1 \
    && rm /tmp/tomcat.tar.gz
# Like the university server: Tomcat provides the MySQL driver, not the app.
# Same version as the server (shown on its /resqhub/hello page).
ADD --checksum=sha256:5e0919e152269070b2bbce75280e35920890eace3e7a5401f2144245d89b39e2 \
    https://repo1.maven.org/maven2/mysql/mysql-connector-java/5.1.31/mysql-connector-java-5.1.31.jar /opt/tomcat/lib/
COPY --from=build /app/target/*.war /opt/tomcat/webapps/
EXPOSE 8080
CMD ["/opt/tomcat/bin/catalina.sh", "run"]
