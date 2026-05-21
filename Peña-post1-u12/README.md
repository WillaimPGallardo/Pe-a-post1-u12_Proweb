# Gestión de Productos — API REST

> **Programación Web — Unidad 12: Despliegue y CI/CD**
> Post-Contenido 1 — Laboratorio: Contenedorización con Docker y despliegue en Railway

Aplicación Spring Boot 3.3 (Java 21) que expone una API REST para gestión de productos, contenedorizada con un `Dockerfile` multi-stage, orquestada localmente con Docker Compose + PostgreSQL, y desplegada en Railway con base de datos PostgreSQL conectada.

**Universidad de Santander (UDES)** — Ingeniería de Sistemas



### Endpoints en producción

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/actuator/health` | Estado de la aplicación |
| GET | `/api/productos` | Listar todos los productos |
| GET | `/api/productos/{id}` | Buscar producto por ID |
| GET | `/api/productos/categoria/{categoria}` | Filtrar productos por categoría |
| POST | `/api/productos` | Crear un nuevo producto |
| PUT | `/api/productos/{id}` | Actualizar un producto existente |
| DELETE | `/api/productos/{id}` | Eliminar un producto |



## 🛠 Tecnologías

| Componente | Versión |
|---|---|
| Java | 21 (Eclipse Temurin) |
| Spring Boot | 3.3.5 |
| Spring Data JPA | 3.3.5 |
| PostgreSQL (producción) | 16 (Alpine) |
| H2 (desarrollo local) | 2.x |
| Maven | 3.9+ |
| Docker | 24+ |
| Docker Compose | v2 |

---

## 📁 Estructura del proyecto

```
gestion-productos/
├── .mvn/                            # Maven wrapper
├── src/
│   ├── main/
│   │   ├── java/com/udes/productos/
│   │   │   ├── GestionProductosApplication.java
│   │   │   ├── controller/ProductoController.java     # 6 endpoints REST
│   │   │   ├── service/ProductoService.java
│   │   │   ├── repository/ProductoRepository.java
│   │   │   ├── model/Producto.java
│   │   │   └── exception/ProductoNotFoundException.java
│   │   └── resources/
│   │       ├── application.properties                  # perfil dev (H2)
│   │       ├── application-prod.properties             # perfil prod (PostgreSQL)
│   │       └── data.sql                                # datos de ejemplo (dev)
│   └── test/
│       └── java/com/udes/productos/
│           └── ProductoServiceTest.java                # 4 pruebas unitarias
├── Dockerfile                       # Build multi-stage (JDK builder + JRE runtime)
├── .dockerignore
├── docker-compose.yml               # Orquestación local app + PostgreSQL
├── mvnw / mvnw.cmd                  # Maven wrapper
├── pom.xml
└── README.md
```

---

## 💻 Ejecución local sin Docker

Perfil **dev** (H2 en memoria, con 5 productos precargados):

```bash
./mvnw spring-boot:run
```

Acceso: http://localhost:8080/api/productos

---

## 🐳 Ejecución local con Docker

### Construir la imagen

```bash
docker build -t gestion-productos:local .
```

La imagen final pesa **~121 MB** gracias al build multi-stage que separa el ambiente de compilación (JDK + Maven) del de ejecución (solo JRE).

### Levantar el stack completo (app + PostgreSQL)

```bash
docker compose up -d --build
```

Verificar:

```bash
docker compose ps                          # ambos servicios Up/healthy
curl http://localhost:8080/actuator/health # {"status":"UP"}
curl http://localhost:8080/api/productos   # lista de productos
```

Bajar el stack:

```bash
docker compose down


## ☁️ Despliegue en Railway

La aplicación está desplegada en Railway conectada a una instancia de PostgreSQL gestionada por la misma plataforma.

### Variables de entorno configuradas

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
| `DB_USER` | `${{Postgres.PGUSER}}` |
| `DB_PASS` | `${{Postgres.PGPASSWORD}}` |

Las referencias `${{Postgres.XXX}}` son **variables de referencia** de Railway que apuntan dinámicamente a las credenciales del servicio de PostgreSQL, garantizando que nunca queden expuestas en el código.
