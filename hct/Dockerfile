# Etapa 1: compilar
# Imagen con Maven y Java 25, solo para construir el .jar
FROM maven:3.9-eclipse-temurin-25 AS build
# Carpeta de trabajo dentro del contenedor
WORKDIR /app
# Primero las librerías: así Docker las guarda en caché
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
# Luego el código fuente
COPY src ./src
# Genera el .jar (sin ejecutar pruebas)
RUN mvn -B -q package -DskipTests

# Etapa 2: ejecutar (imagen más liviana)
# Imagen final: solo Java
FROM eclipse-temurin:25-jre
WORKDIR /app
# Copia el .jar construido en la etapa 1
COPY --from=build /app/target/*.jar app.jar
# Puerto del backend
EXPOSE 8080
# Comando que arranca la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
