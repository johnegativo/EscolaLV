
# Etapa 1: compilação do projeto
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copia o projeto para o container
COPY . .

# Compila e gera o WAR
RUN mvn -B clean package -DskipTests \
    && WAR="$(find target -maxdepth 1 -type f -name '*.war' -print -quit)" \
    && test -n "$WAR" \
    && cp "$WAR" /tmp/ROOT.war

# Etapa 2: servidor GlassFish 8
FROM ghcr.io/eclipse-ee4j/glassfish:8.0.5

# Instala a aplicação no GlassFish
COPY --from=build /tmp/ROOT.war /deploy/ROOT.war

# Porta HTTP
EXPOSE 8080
