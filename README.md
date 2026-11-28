# cloudstore-order-service

Microservicio Spring Boot 3.2 (Java 17). Puerto **8082**, base `/api/orders`. Base de datos H2 en memoria.

## Ejecutar en local (sin Docker)
```bash
git clone https://github.com/Josh-Yoshin/cloudstore-order-service.git
cd cloudstore-order-service
mvn clean package
java -jar target/order-service-0.0.1-SNAPSHOT.jar
```

## Ejecutar con Docker
```bash
docker build -t ghcr.io/josh-yoshin/cloudstore-order-service:latest .
docker run -p 8082:8082 ghcr.io/josh-yoshin/cloudstore-order-service:latest
curl http://localhost:8082/actuator/health
```

## Probar
```bash
curl -X POST http://localhost:8082/api/orders -H "Content-Type: application/json" -d '{"customerEmail":"cliente@duoc.cl","totalAmount":15990,"items":[{"productId":1,"quantity":2,"price":7995}]}'
curl http://localhost:8082/api/orders
```

## CI/CD
`.github/workflows/ci-cd.yml`: build + test con Maven, imagen a GHCR (solo en `main`) y despliegue
al cluster Docker Swarm por SSH (solo si existen los secrets `EC2_HOST`, `EC2_USER`, `EC2_SSH_KEY`).
Cluster, cola SQS, Lambda y API Gateway: repositorio `cloudstore-infra`.
