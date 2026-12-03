# Imagem para publicar o jogo (Render, Railway ou outro serviço que aceite Docker).
# Etapa 1: compila e roda os testes. Etapa 2: só o JRE e o jar.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B package
# Resumo da cobertura (JaCoCo) no log da construção: total e só o pacote dominio.
RUN awk -F, 'NR>1 {mi+=$4; ci+=$5; mb+=$6; cb+=$7} NR>1 && $2 ~ /dominio/ {dmi+=$4; dci+=$5; dmb+=$6; dcb+=$7} \
    END {printf "COBERTURA total: instrucoes %.1f%%, ramos %.1f%% | dominio: instrucoes %.1f%%, ramos %.1f%%\n", \
    100*ci/(mi+ci), 100*cb/(mb+cb), 100*dci/(dmi+dci), 100*dcb/(dmb+dcb)}' target/site/jacoco/jacoco.csv || true

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/consorcio-jogo.jar ./consorcio-jogo.jar
# O serviço de hospedagem informa a porta pela variável PORT; sem ela, 8080.
EXPOSE 8080
CMD ["java", "-jar", "consorcio-jogo.jar", "web"]
