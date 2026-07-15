# Plataforma de Cursos Online

Arquitectura cloud native: microservicios productor/consumidor, RabbitMQ + DLQ, EFS compartido → S3, IDaaS Azure AD y **Spring Cloud Gateway** como API Manager.

## Arquitectura

```
Cliente
   │
   ▼
api-gateway :8082  (API Manager)
   ├── /api/auth|cursos|inscripciones|examenes|calificaciones|...  → cursos-producer :8080
   └── /api/mensajes                                               → cursos-consumer :8081
                                                                      ▲
RabbitMQ (inscripcion-resumen-queue + DLQ) ───────────────────────────┘
   ▲
cursos-producer escribe resumen en EFS y publica mensaje
cursos-consumer hace pull, sube a S3 y persiste resumen_compra
```

| Servicio | Puerto | Rol |
|----------|--------|-----|
| `api-gateway` | 8082 | API Manager (entrada unica) |
| `cursos-producer` | 8080 | API de negocio, EFS, publica cola, JWT/IDaaS |
| `cursos-consumer` | 8081 | Pull de cola → EFS→S3 → `resumen_compra` |
| RabbitMQ | 5672 / 15672 | Colas + management UI |

## Se debe configurar

Todo se concentra en el archivo **`.env`** (copia desde `.env.example`):

| Variable | Donde sale | Para que |
|----------|------------|----------|
| `SPRING_DATASOURCE_URL` | Oracle Cloud → Connection strings (usar alias del wallet, ej. `duocuc_high`) | JDBC con wallet montado en `/app/wallet` |
| `SPRING_DATASOURCE_USERNAME` / `PASSWORD` | Usuario/schema de Autonomous DB | Acceso a tablas |
| `AWS_ACCESS_KEY_ID` / `SECRET` / `SESSION_TOKEN` | AWS IAM / academia | Subida a S3 desde el consumer |
| `AWS_REGION` | Region del bucket | Ej. `us-east-1` |
| `AWS_S3_BUCKET_NAME` | Nombre del bucket S3 | Almacenamiento de resumenes |
| `SPRING_RABBITMQ_*` | Local: dejar `admin`/`admin123` | Solo cambiar en prod |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` | Azure Portal → Tenant ID | Validar JWT de Azure AD (IDaaS) |
| `DOCKERHUB_USERNAME` | Docker Hub | Solo CI/CD y `docker-compose.prod.yml` |

**Wallet Oracle (obligatorio para Docker/cloud):**
- Carpetas: `cursos-producer/Wallet_DUOCUC` y `cursos-consumer/Wallet_DUOCUC`
- Deben contener los archivos del wallet descargado de Autonomous DB (`tnsnames.ora`, `ewallet.p12`, etc.)
- El alias en `SPRING_DATASOURCE_URL` debe coincidir con un alias de `tnsnames.ora` (ej. `duocuc_high`)

**Opcional local (sin Docker Oracle/S3):**
- Corre solo el producer con H2: `cd cursos-producer && ./mvnw spring-boot:run`
- JWT demo: `estudiante/est123`, `instructor/inst123`, `admin/admin123`
- RabbitMQ: `docker compose up -d rabbitmq`

## Arranque con Docker

```bash
cp .env.example .env
# Completar la tabla de arriba

docker compose up --build
```

- API Manager: http://localhost:8082  
- Info gateway: http://localhost:8082/api/gateway/info  
- Swagger (via gateway): http://localhost:8082/swagger-ui.html  
- Producer directo: http://localhost:8080  
- Consumer: http://localhost:8081  
- RabbitMQ UI: http://localhost:15672 (`admin` / `admin123`)

## Arranque local (solo producer + H2)

```bash
docker compose up -d rabbitmq
cd cursos-producer
./mvnw spring-boot:run
```

Usuarios demo (JWT local):

| Usuario | Password | Rol |
|---------|----------|-----|
| admin | admin123 | ADMIN |
| instructor | inst123 | INSTRUCTOR |
| estudiante | est123 | ESTUDIANTE |

## Flujo funcional

1. `POST /api/auth/login` (via gateway :8082) → token
2. `GET /api/cursos` / `POST /api/cursos`
3. `POST /api/inscripciones` → persiste, escribe EFS, publica a RabbitMQ
4. `POST /api/mensajes` (consumer) → pull, S3, guarda `resumen_compra`
5. `GET /api/resumen-compra`
6. Stubs: `GET /api/examenes`, `GET /api/calificaciones`

Probar DLQ: inscripcion con `nombreEstudiante: "error"` y luego `POST /api/mensajes`.

## Dominio

- **Implementado:** cursos, inscripciones, resumenes, auth/roles, colas, S3/EFS
- **Stubs:** examenes y calificaciones (`/api/examenes`, `/api/calificaciones`) — preparados para LMS completo

## IDaaS (Azure AD)

Profile `cloud` / Docker activa resource server JWT contra Azure AD (mismo issuer de referencia que GuideFilesVer2).  
Localmente el login JWT propio sigue disponible para demos.

## Oracle

Wallet en `cursos-producer/Wallet_DUOCUC` y `cursos-consumer/Wallet_DUOCUC`.  
Compose monta el wallet y usa `SPRING_DATASOURCE_*` del `.env`.

## Produccion

```bash
docker compose -f docker-compose.prod.yml up -d
```

CI/CD (`.github/workflows/ci-cd.yml`): test producer → build/push 3 imagenes → deploy compose en EC2.

## Estructura del repo

```
cursos/
├── api-gateway/          # Spring Cloud Gateway (API Manager)
├── cursos-producer/      # Microservicio API + productor MQ
├── cursos-consumer/      # Microservicio consumidor pull
├── docker-compose.yml
├── docker-compose.prod.yml
└── .env.example
```
