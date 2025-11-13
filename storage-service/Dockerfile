# syntax=docker/dockerfile:1
FROM maven:3.9.11-eclipse-temurin-17-alpine AS dependencies
WORKDIR /app

# Copy only pom.xml first for better layer caching
COPY pom.xml ./
# Download dependencies and cache them
RUN mvn dependency:go-offline -B

FROM dependencies AS build
WORKDIR /app

# Copy source code
COPY src ./src
# Build application
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Copy jar from build stage
COPY --from=build /app/target/*.jar storageEntity.jar

# Create non-root user for security
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup
USER appuser

ENTRYPOINT ["java", "-jar", "storageEntity.jar"]
