FROM gradle:8.3.0-jdk17 as builder
WORKDIR /app
COPY . .
RUN gradle clean build

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar

ENV DB_URL=""
ENV DB_USERNAME=""
ENV DB_PASSWORD=""
ENV INVEST_TOKEN=""
ENV PARSER_URL=""

EXPOSE 8080
CMD ["java", "-jar", "app.jar"]