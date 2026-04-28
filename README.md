# Franchise API

REST API reactiva para gestión de franquicias, sucursales y productos.
Construida con **Spring Boot 3 + WebFlux**, **R2DBC + PostgreSQL** y empaquetada con **Docker**.

---

## Tecnologías

| Capa | Tecnología |
|---|---|
| Web | Spring WebFlux (anotaciones) |
| Persistencia | Spring Data R2DBC + PostgreSQL |
| Migraciones | Flyway |
| Tests | JUnit 5 + Mockito + Reactor StepVerifier |
| Contenedor | Docker + docker-compose |
| IaC | Terraform (Docker provider) |
| Build | Maven 3.9 / Java 17 |

---

## Arquitectura

El proyecto sigue **Clean Architecture** con separación estricta por capas:

```
src/main/java/com/accenture/franchise/
├── domain/               # Reglas de negocio puras — sin dependencias de frameworks
│   ├── model/            # Entidades de dominio (Franchise, Branch, Product, TopProduct)
│   ├── repository/       # Puertos (interfaces): FranchiseRepositoryPort, ...
│   └── exception/        # Excepciones de dominio
├── application/          # Casos de uso
│   └── service/          # FranchiseService, BranchService, ProductService
├── infrastructure/       # Adaptadores — implementan los puertos del dominio
│   ├── persistence/
│   │   ├── entity/       # Entidades R2DBC (@Table, @Id)
│   │   ├── r2dbc/        # ReactiveCrudRepository interfaces
│   │   ├── adapter/      # Implementan los RepositoryPort del dominio
│   │   └── mapper/       # EntityMapper (dominio ↔ entidad)
│   └── config/           # FlywayConfig (bridge JDBC/R2DBC)
└── web/                  # Capa HTTP
    ├── controller/       # FranchiseController, BranchController, ProductController
    ├── dto/              # Request y Response DTOs
    └── handler/          # GlobalExceptionHandler (RFC 9457 ProblemDetail)
```

---

## Levantar localmente

### Opción A — Docker Compose (recomendado)

```bash
# 1. Clonar el repositorio
git clone <repo-url>
cd franchise-api

# 2. Levantar PostgreSQL + API
docker compose up --build

# La API queda disponible en http://localhost:8080
```

### Opción B — Maven directo (requiere PostgreSQL corriendo)

```bash
# 1. Levantar solo la base de datos
docker compose up postgres -d

# 2. Ejecutar la aplicación
./mvnw spring-boot:run
```

### Opción C — Terraform (IaC para la base de datos)

```bash
cd terraform

# Inicializar providers
terraform init

# Ver plan
terraform plan

# Aprovisionar el contenedor de PostgreSQL
terraform apply -auto-approve

# Luego ejecutar la app con Maven (Opción B paso 2)
cd ..
./mvnw spring-boot:run
```

---

## Ejecutar los tests

```bash
./mvnw test
```

Los tests unitarios usan **Mockito** para aislar dependencias y **`StepVerifier`** (Reactor Test)
para verificar los flujos reactivos `Mono` y `Flux`.

---

## Endpoints

### Franquicias

| Método | URL | Descripción |
|--------|-----|-------------|
| `POST` | `/api/v1/franchises` | Agregar franquicia |
| `PATCH` | `/api/v1/franchises/{id}/name` | Actualizar nombre de franquicia |

### Sucursales

| Método | URL | Descripción |
|--------|-----|-------------|
| `POST` | `/api/v1/franchises/{franchiseId}/branches` | Agregar sucursal |
| `PATCH` | `/api/v1/branches/{branchId}/name` | Actualizar nombre de sucursal |

### Productos

| Método | URL | Descripción |
|--------|-----|-------------|
| `POST` | `/api/v1/branches/{branchId}/products` | Agregar producto |
| `DELETE` | `/api/v1/products/{productId}` | Eliminar producto |
| `PATCH` | `/api/v1/products/{productId}/stock` | Modificar stock |
| `PATCH` | `/api/v1/products/{productId}/name` | Actualizar nombre de producto |
| `GET` | `/api/v1/franchises/{franchiseId}/top-products` | Producto con mayor stock por sucursal |

---

## Documentación API

La API cuenta con documentación interactiva basada en **OpenAPI 3**. Una vez que la aplicación esté corriendo, puedes acceder a la interfaz de Swagger UI en:

`http://localhost:8080/webjars/swagger-ui/index.html`

Desde allí puedes visualizar todos los endpoints, probar las peticiones directamente y ver los esquemas de los modelos (DTOs) en tiempo real.

---

## Ejemplos de uso

```bash
# Crear franquicia
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonald'"'"'s"}'

# Agregar sucursal
curl -X POST http://localhost:8080/api/v1/franchises/1/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Centro"}'

# Agregar producto
curl -X POST http://localhost:8080/api/v1/branches/1/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Big Mac", "stock": 100}'

# Consultar producto con mayor stock por sucursal
curl http://localhost:8080/api/v1/franchises/1/top-products

# Actualizar nombre de franquicia
curl -X PATCH http://localhost:8080/api/v1/franchises/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Burger King"}'

# Actualizar nombre de sucursal
curl -X PATCH http://localhost:8080/api/v1/branches/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Sur"}'

# Actualizar nombre de producto
curl -X PATCH http://localhost:8080/api/v1/products/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Whopper"}'

# Actualizar stock de producto
curl -X PATCH http://localhost:8080/api/v1/products/1/stock \
  -H "Content-Type: application/json" \
  -d '{"stock": 150}'

# Eliminar producto
curl -X DELETE http://localhost:8080/api/v1/products/1
```

### Respuesta de top-products

```json
[
  {
    "productId": 1,
    "productName": "Big Mac",
    "stock": 100,
    "branchId": 1,
    "branchName": "Centro"
  },
  {
    "productId": 4,
    "productName": "McFlurry",
    "stock": 85,
    "branchId": 2,
    "branchName": "Norte"
  }
]
```

---

## Variables de entorno

| Variable | Default | Descripción |
|----------|---------|-------------|
| `DB_HOST` | `localhost` | Host de PostgreSQL |
| `DB_PORT` | `5432` | Puerto de PostgreSQL |
| `DB_NAME` | `franchise_db` | Nombre de la base de datos |
| `DB_USER` | `franchise_user` | Usuario |
| `DB_PASS` | `franchise_pass` | Contraseña |
