FROM node:26-alpine AS frontend
WORKDIR /bau
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

FROM maven:3-eclipse-temurin-25 AS backend
WORKDIR /bau
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /bau/dist ./src/main/resources/static
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:25-jre
RUN useradd --system --no-create-home mrtax
USER mrtax
COPY --from=backend /bau/target/mr-tax.jar /app/mr-tax.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/mr-tax.jar"]
