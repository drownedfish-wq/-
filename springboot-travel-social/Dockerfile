FROM openjdk:8-jre-alpine
WORKDIR /springboot
COPY ./target/springboot-travel-0.0.1-SNAPSHOT.jar .
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "springboot-travel-0.0.1-SNAPSHOT.jar"]