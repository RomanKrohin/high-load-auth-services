FROM gradle:8-jdk21 AS build
WORKDIR /app

COPY . .

RUN gradle build --stacktrace --info

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=build /app/build/libs/auth-service-*.jar /app/auth-service.jar
EXPOSE 8081
CMD ["java", "-jar", "auth-service.jar"]