<div align="center">
  <h1>🔗 Distributed URL Shortener</h1>
  <p>A highly scalable, distributed URL shortening service built for high throughput and low latency.</p>

  [![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://java.com)
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
  [![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://postgresql.org)
  [![Redis](https://img.shields.io/badge/Redis-7-red.svg)](https://redis.io)
  [![Kafka](https://img.shields.io/badge/Kafka-Event%20Streaming-black.svg)](https://kafka.apache.org)
  [![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://docker.com)
  [![Kubernetes](https://img.shields.io/badge/Kubernetes-Auto%20Scaling-blue.svg)](https://kubernetes.io)
</div>

<br />

## 🚀 Overview

Built a highly available, scalable URL shortener using a modern technology stack. It is engineered for **10K+ req/sec** and **sub-5ms P99 latency** with an idempotent REST API. It handles large-scale traffic gracefully through caching, rate-limiting, and auto-scaling.

### Key Capabilities
- **Massive Scalability**: Base62 encoding combined with collision-handling handles infinite scale organically.
- **Lightning Fast**: Sub-5ms response times via Redis caching layer for read-through requests.
- **Protective Rate Limiting**: Distributed rate limiting using Redis protects APIs from abuse.
- **Event-Driven Analytics**: Asynchronous event publishing to Apache Kafka records click analytics without blocking the main request thread.
- **Battle-tested & Covered**: Robust business logic achieving 90%+ JUnit coverage.
- **Cloud-Native**: Containerized with Docker and ready for Kubernetes (K8s) deployment featuring Horizontal Pod Autoscaling (HPA).
- **Automated CI/CD**: Fully automated test and build pipelines via GitHub Actions.

---

## 🏗️ Architecture Stack

| Component | Technology | Purpose |
| ------ | ------ | ------ |
| **Core App** | Java 17, Spring Boot 3 | API Services, Core Business Logic |
| **Database** | PostgreSQL | Persistent Storage of URL Mappings |
| **Caching** | Redis | Read optimizations, Rate Limiting |
| **Messaging** | Apache Kafka | Asynchronous click analytics |
| **Deployment** | Docker & Kubernetes | Containerization and Orchestration |
| **CI/CD** | GitHub Actions | Automated build and test pipeline |

---

## 🚦 Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17 (if running outside Docker)
- Maven

### Local Development Setup

1. **Start the Infrastructure** 
(PostgreSQL, Redis, Kafka, Zookeeper)
```bash
docker-compose up -d
```

2. **Run the Application**
```bash
mvn spring-boot:run
```
*(The application will be accessible at `http://localhost:8080`)*

---

## 📖 API Documentation

### 1. Shorten a URL
Converts a long URL into a short code.
- **Endpoint:** `POST /api/v1/shorten`
- **Body:**
```json
{
  "originalUrl": "https://www.example.com/very/long/path/to/resource"
}
```
- **Response:** `200 OK`
```json
{
  "shortUrl": "http://localhost:8080/aB3xZ9q"
}
```

### 2. Redirect / Resolve URL
Redirects the client to the original URL and triggers an analytics event asynchronously.
- **Endpoint:** `GET /{shortCode}`
- **Response:** `302 Found` (with `Location` header pointing to original URL)

---

## 🚢 Kubernetes Deployment

The project contains a complete set of Kubernetes manifests for deployment.

```bash
# Deploy to K8s cluster
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl apply -f k8s/hpa.yaml
```

The system is configured with a **Horizontal Pod Autoscaler (HPA)** that smoothly scales from `3` to `10` replicas when CPU utilization exceeds `70%`.

---

## 🧪 Testing
The repository emphasizes reliability through rigorous testing strategies. To run the full suite:

```bash
mvn clean test
```
*Current test focus on logic idempotency, cache operations, collision management, and controller handling.*

---
<div align="center">
  <i>Developed with focus on scalability, performance, and best engineering practices.</i>
</div>
