# Imagem para publicar o jogo (Render, Railway ou outro serviço que aceite Docker).
# Etapa 1: compila e roda os testes. Etapa 2: só o JRE e o jar.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/consorcio-jogo.jar ./consorcio-jogo.jar
# O serviço de hospedagem informa a porta pela variável PORT; sem ela, 8080.
EXPOSE 8080
CMD ["java", "-jar", "consorcio-jogo.jar", "web"]
