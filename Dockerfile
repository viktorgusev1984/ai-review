FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn --batch-mode -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/ai-review-1.0.0-SNAPSHOT.jar /app/ai-review.jar
ENTRYPOINT ["java", "-jar", "/app/ai-review.jar"]
CMD ["run"]
