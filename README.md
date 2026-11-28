\# CloudStore - order-service



Microservicio de órdenes (Spring Boot 3, Java 17) desplegado en Docker Swarm sobre AWS EC2,

con CI/CD en GitHub Actions, cola SQS y función Lambda.



\## Arquitectura



\- \*\*Microservicios:\*\* product (8081), order (8082), payment (8083)

\- \*\*Orquestación:\*\* Docker Swarm (2 réplicas por servicio)

\- \*\*Registro de imágenes:\*\* GitHub Container Registry (`ghcr.io/josh-yoshin/cloudstore-order-service`)

\- \*\*Mensajería:\*\* AWS SQS (`order-events`) -> AWS Lambda (`order-processor`)

\- \*\*CI/CD:\*\* GitHub Actions (`.github/workflows/ci-cd.yml`)



\## Pipeline CI/CD



1\. \*\*build-test:\*\* `mvn clean verify`

2\. \*\*docker-publish:\*\* construye la imagen y la publica en GHCR (tags `latest` y hash del commit)

3\. \*\*deploy:\*\* por SSH ejecuta `docker service update` en el manager y hace un smoke test a `/actuator/health`



Secrets requeridos en GitHub: `EC2\_HOST`, `EC2\_USER`, `EC2\_SSH\_KEY`.



\## Docker local



```bash

docker build -t order-service .

docker run -d -p 8082:8082 order-service

curl http://localhost:8082/actuator/health

```



\## Docker Swarm



\### 1. Inicializar el clúster (en el nodo manager)



```bash

docker swarm init --advertise-addr <IP\_PRIVADA\_DEL\_MANAGER>

```



\### 2. Agregar nodos



Obtener el token y ejecutar el comando que entrega en cada nodo nuevo:



```bash

\# Nodo worker

docker swarm join-token worker



\# Nodo manager adicional

docker swarm join-token manager

```



Verificar los nodos:



```bash

docker node ls

```



Puertos que deben estar abiertos entre nodos: 2377/tcp, 7946/tcp y udp, 4789/udp.



\### 3. Login en el registro (si el paquete es privado)



```bash

echo <TOKEN> | docker login ghcr.io -u josh-yoshin --password-stdin

```



\### 4. Desplegar el stack



```bash

docker stack deploy -c docker-compose.yml --with-registry-auth cloudstore

docker stack services cloudstore

```



\### 5. Escalar servicios



```bash

docker service scale cloudstore\_order-service=4

docker service scale cloudstore\_order-service=2

```



\### 6. Actualizar un servicio



```bash

docker service update --force --with-registry-auth cloudstore\_order-service

```



\### 7. Diagnóstico



```bash

docker service ps cloudstore\_order-service --no-trunc

docker service logs cloudstore\_order-service

```



\## Cola y función serverless



\- \*\*Cola SQS:\*\* `order-events` (Standard, us-east-2). Desacopla la creación de órdenes de su procesamiento.

\- \*\*Lambda `order-processor`:\*\* Python 3.12, disparada por la cola SQS. Lee cada mensaje y registra la orden en CloudWatch.



Probar: SQS -> `order-events` -> Enviar mensaje:



```json

{"event":"ORDER\_CREATED","orderId":1,"productId":1,"amount":100}

```



Luego revisar CloudWatch -> Log groups -> `/aws/lambda/order-processor`.



Código de la función: ver `lambda/order\_processor.py`.



\## Endpoints



\- `GET /actuator/health`

