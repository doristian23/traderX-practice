# TraderX Service Inventory

This document provides a comprehensive inventory of all services in the TraderX application, including their technology stack, configuration, and deployment options.

## Service Matrix

| Service | Language / Framework | Exposed Ports | Key Environment Variables | Primary Docs | Deployment Modes |
|---------|---------------------|---------------|---------------------------|--------------|------------------|
| **database** | Java / H2 Database | 18082 (TCP), 18083 (PG), 18084 (Web) | `DATABASE_TCP_PORT`, `DATABASE_PG_PORT`, `DATABASE_WEB_PORT`, `DATABASE_DBUSER`, `DATABASE_DBPASS`, `DATABASE_WEB_HOSTNAMES` | [database/README.md](../database/README.md) | Docker Compose, K8s, Radius, Manual |
| **reference-data** | Node.js / NestJS | 18085 | `REFERENCE_DATA_SERVICE_PORT`, `REFERENCE_DATA_HOSTNAME` | [reference-data/README.md](../reference-data/README.md) | Docker Compose, K8s, Radius, Manual |
| **trade-feed** | Node.js / Socket.IO + Express | 18086 | `TRADE_FEED_PORT` | [trade-feed/README.md](../trade-feed/README.md) | Docker Compose, K8s, Radius, Manual |
| **people-service** | C# / .NET 9.0 + ASP.NET Core | 18089 | `ASPNETCORE_ENVIRONMENT` | [people-service/README.md](../people-service/README.md) | Docker Compose, K8s, Radius, Manual |
| **account-service** | Java / Spring Boot 3.x | 18088 | `ACCOUNT_SERVICE_PORT`, `DATABASE_TCP_HOST`, `DATABASE_TCP_PORT`, `PEOPLE_SERVICE_HOST` | [account-service/README.md](../account-service/README.md) | Docker Compose, K8s, Radius, Manual |
| **position-service** | Java / Spring Boot 3.x | 18090 | `POSITION_SERVICE_PORT`, `DATABASE_TCP_HOST`, `DATABASE_TCP_PORT` | [position-service/README.md](../position-service/README.md) | Docker Compose, K8s, Radius, Manual |
| **trade-service** | Java / Spring Boot 3.x | 18092 | `TRADING_SERVICE_PORT`, `DATABASE_TCP_HOST`, `PEOPLE_SERVICE_HOST`, `ACCOUNT_SERVICE_HOST`, `REFERENCE_DATA_HOST`, `TRADE_FEED_HOST` | [trade-service/README.md](../trade-service/README.md) | Docker Compose, K8s, Radius, Manual |
| **trade-processor** | Java / Spring Boot 3.x | 18091 | `TRADE_PROCESSOR_SERVICE_PORT`, `DATABASE_TCP_HOST`, `TRADE_FEED_HOST` | [trade-processor/README.md](../trade-processor/README.md) | Docker Compose, K8s, Radius, Manual |
| **web-front-end-angular** | TypeScript / Angular 18 | 18093 | `WEB_SERVICE_PORT` | [web-front-end/angular/README.md](../web-front-end/angular/README.md) | Docker Compose, K8s, Radius, Manual |
| **web-front-end-react** | TypeScript / React 18 | 18094 | `WEB_SERVICE_REACT_PORT` | [web-front-end/react/README.md](../web-front-end/react/README.md) | Manual only |
| **ingress** | Nginx | 8080 | `NGINX_HOST`, `TRADERX_FQDN` | [ingress/](../ingress/) | Docker Compose, K8s, Radius |

## Deployment Modes

TraderX supports multiple deployment modes to accommodate different development and production scenarios.

### Docker Compose

The primary local development mode. Run all services with:

```bash
docker-compose up --build
```

Access the application at `http://localhost:8080` via the ingress gateway.

### Kubernetes (GitOps/Tilt)

For Kubernetes deployment using Tilt for local development:

```bash
cd gitops/local
tilt up
```

Kubernetes manifests are located in `gitops/base/` with per-service configurations.

### Radius

For cloud-native deployment using Project Radius:

```bash
cd radius-traderx
rad deploy app.bicep
```

See [radius-traderx/README.md](../radius-traderx/README.md) for details.

### Manual (Local Development)

Each service can be run independently for development. See individual service READMEs for instructions.

## Ingress Routing

When running via Docker Compose, K8s, or Radius, the ingress gateway (port 8080) routes requests to backend services:

| Path | Target Service |
|------|----------------|
| `/` | web-front-end-angular:18093 |
| `/db-web/` | database:18084 |
| `/reference-data/` | reference-data:18085 |
| `/trade-feed/` | trade-feed:18086 |
| `/socket.io/` | trade-feed:18086 |
| `/people-service/` | people-service:18089 |
| `/account-service/` | account-service:18088 |
| `/position-service/` | position-service:18090 |
| `/trade-service/` | trade-service:18092 |
| `/trade-processor/` | trade-processor:18091 |

## Service Dependencies

The following diagram shows service dependencies (services depend on those they point to):

```
trade-service --> account-service --> people-service
      |                  |
      v                  v
reference-data       database <-- position-service
      |                  ^
      v                  |
trade-feed <-------- trade-processor
      ^
      |
web-front-end-angular
```

## Notes

- The **React frontend** (`web-front-end-react`) exists in the repository but is not included in Docker Compose, Kubernetes, or Radius deployments. It can only be run manually for local development.
- All Java services use **Spring Boot 3.x** with **Springdoc OpenAPI 2.x**, so Swagger UI is available at `/swagger-ui/index.html` (not `/swagger-ui.html`).
- Database credentials default to `sa`/`sa` for local development.
