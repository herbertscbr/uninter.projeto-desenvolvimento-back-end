# Usa uma imagem leve do Java 17 (ou 21)
# objetivo: criar a imagem da API em Spring Boot

# ==========================================
# ESTÁGIO 1: Build (Compilação com Maven)
# ==========================================
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copia o pom.xml e baixa as dependências primeiro (otimiza o cache do Docker)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copia o resto do código fonte e gera o .jar
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================
# ESTÁGIO 2: Execução (Imagem final leve)
# ==========================================
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# Copia APENAS o .jar gerado no estágio anterior
# NAO ESQUECER: pegar o nome do artefato no "artifactId" do pom.xml
COPY --from=build /app/target/back-end-raizes-nordeste-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
