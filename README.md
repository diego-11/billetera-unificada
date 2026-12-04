# 💳 Billetera Unificada

**Proyecto final – Desarrollo de Software III – Univalle**

Aplicación web basada en microservicios que centraliza, en un solo lugar, las cuentas de varios bancos. El usuario vincula sus cuentas con su consentimiento y puede:

- ver su saldo total,
- ver todos sus movimientos juntos y categorizados,
- ver en qué gasta su dinero,
- recibir alertas cuando supera un presupuesto.

> ⚠️ Los bancos (Banco Andino, Banco Pacífico y CooperaCafé) son **ficticios** y sus datos son **simulados**, con fines académicos. La aplicación nunca pide claves bancarias reales.

---

## 🚀 Cómo ejecutarlo

Requisitos: **Docker** y **Docker Compose**. No hace falta tener Java, Maven ni MySQL instalados.

```bash
docker compose up --build
```

La primera vez tarda varios minutos porque Maven descarga las dependencias dentro de los contenedores.

| Qué | URL |
|---|---|
| Aplicación web | http://localhost:8090 |
| API REST (gateway) | http://localhost:8080/api/... |
| MySQL | `localhost:3307` (usuario `root`, contraseña `root`) |

**Usuario de prueba:** `demo@billetera.com` / `demo123`

Para apagarlo: `docker compose down`. Para borrar también la base de datos: `docker compose down -v`.

---

## 🏗️ Arquitectura

```
                 ┌──────────────┐
  Navegador ───► │   frontend   │ :8090  (Spring Boot + Thymeleaf)
                 └──────┬───────┘
                        │ HTTP (RestClient)
                 ┌──────▼───────┐
  Postman ─────► │  API Gateway │ :8080  (Spring Cloud Gateway)
                 └──┬────────┬──┘
        /api/usuarios/**     │  /api/titulares, bancos, cuentas, presupuestos, movimientos, categorias
                    │        │
        ┌───────────▼──┐  ┌──▼────────────────┐   Circuit Breaker + Adapter    ┌────────────────┐
        │  usuarios-   │  │  agregador-service │ ─────────────────────────────► │ banco-andino   │ (formato A)
        │  service     │  │  (dominio)         │ ─────────────────────────────► │ banco-pacifico │ (formato B)
        │  :8081       │  │  :8082             │ ─────────────────────────────► │ banco-coopera  │ (formato C)
        └──────┬───────┘  └─────────┬──────────┘                                └────────────────┘
               │                    │                                            bancos-simulados :8083
         ┌─────▼────────────────────▼─────┐
         │  MySQL 8.4                     │
         │  db_usuarios   │  db_agregador │  (una BD por microservicio)
         └────────────────────────────────┘
```

| Microservicio | Puerto | Responsabilidad |
|---|---|---|
| `gateway` | 8080 | **API Gateway**: punto único de entrada; enruta cada petición al servicio correcto |
| `usuarios-service` | 8081 | Registro, login (contraseñas con **BCrypt**), CRUD de usuarios |
| `agregador-service` | 8082 | **Dominio principal**: titulares, bancos, cuentas vinculadas, movimientos y presupuestos |
| `bancos-simulados` | 8083 | **Entidad secundaria**: simula la API de 3 bancos (una imagen, 3 contenedores) |
| `frontend` | 8090 | Interfaz web con Thymeleaf; consume la API **solo a través del gateway** |

### Patrones utilizados

- **API Gateway** (Spring Cloud Gateway).
- **Circuit Breaker** (Resilience4j): hay un circuito por banco. Si un banco falla, el circuito se abre y la app sigue funcionando con los demás bancos y con los últimos datos guardados.
- **Adapter**: cada banco responde con un formato JSON distinto, y `AndinoAdapter`, `PacificoAdapter` y `CooperaAdapter` lo traducen a un modelo común.
- **DTO + Service + Repository**: los controladores nunca exponen entidades JPA.
- **Database per Service**: cada microservicio tiene su propia base de datos.

---

## 🗄️ Base de datos (`db_agregador`)

| Tabla | Tipo | Llaves foráneas |
|---|---|---|
| `titular` | **A** – principal | — (guarda `usuario_id` de usuarios-service; no es FK porque está en otro servicio) |
| `banco` | **B** – principal | — |
| `cuenta_vinculada` | **C** – relación | `titular_id` → titular, `banco_id` → banco |
| `presupuesto` | **D** – dependiente | `titular_id` → titular |
| `movimiento` | E – dependiente | `cuenta_id` → cuenta_vinculada |

```
TITULAR 1 ──< N CUENTA_VINCULADA N >── 1 BANCO
   │                   │
   1                   1
   │                   │
   N                   N
PRESUPUESTO        MOVIMIENTO
```

Los datos iniciales se cargan automáticamente con `data.sql` en cada servicio: 3 bancos, el titular demo, 3 cuentas y 4 presupuestos del mes actual. Los movimientos se importan desde los bancos simulados al iniciar sesión.

---

## 🔌 Endpoints (todos a través de `http://localhost:8080`)

### Usuarios (usuarios-service)
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/usuarios/registro` | Registrar usuario |
| POST | `/api/usuarios/login` | Iniciar sesión |
| GET | `/api/usuarios` | Listar |
| GET | `/api/usuarios/{id}` | Buscar |
| PUT | `/api/usuarios/{id}` | Actualizar |
| DELETE | `/api/usuarios/{id}` | Eliminar |

### Agregador (agregador-service)
| Método | Ruta | Descripción |
|---|---|---|
| GET / POST | `/api/titulares` | Listar / crear titular |
| GET / PUT / DELETE | `/api/titulares/{id}` | Buscar / actualizar / eliminar |
| GET | `/api/titulares/usuario/{usuarioId}` | Titular de un usuario |
| GET | `/api/titulares/{id}/resumen` | Tablero: saldo total, gastos, presupuestos y alertas |
| POST | `/api/titulares/{id}/sincronizar` | Sincroniza todas sus cuentas |
| GET / POST | `/api/bancos` | Listar / crear banco |
| GET / PUT / DELETE | `/api/bancos/{id}` | Buscar / actualizar / eliminar |
| GET | `/api/cuentas?titularId=1` | Listar cuentas vinculadas |
| POST | `/api/cuentas` | **Vincular** cuenta (verifica con el banco) |
| GET / PUT / DELETE | `/api/cuentas/{id}` | Buscar / cambiar alias / desvincular |
| POST | `/api/cuentas/{id}/sincronizar` | Sincronizar una cuenta |
| GET | `/api/presupuestos?titularId=1&mes=2026-12` | Listar presupuestos (con gastado y %) |
| POST | `/api/presupuestos` | Crear |
| GET / PUT / DELETE | `/api/presupuestos/{id}` | Buscar / actualizar / eliminar |
| GET | `/api/movimientos?titularId=1&mes=&categoria=&cuentaId=&tipo=` | Movimientos unificados con filtros |
| GET | `/api/movimientos/{id}` | Buscar |
| PUT | `/api/movimientos/{id}/categoria` | Corregir categoría |
| GET | `/api/categorias` | Lista de categorías |

Ejemplo para vincular una cuenta:

```json
POST /api/cuentas
{ "titularId": 1, "bancoId": 1, "numeroCuenta": "4005556677", "alias": "Mi otra cuenta", "consentimiento": true }
```

### APIs de los bancos simulados (red interna de Docker)
| Banco | Formato | Endpoints |
|---|---|---|
| Banco Andino | A | `GET /api/v1/accounts/{numero}` · `GET /api/v1/accounts/{numero}/transactions` |
| Banco Pacífico | B | `GET /pacifico/saldo?cuenta=` · `GET /pacifico/movimientos?cuenta=` |
| CooperaCafé | C | `GET /coop/socios/{numero}/estado` |

---

## 🎬 Guion para la demostración

1. Ejecutar `docker compose up --build` y entrar con el usuario demo. El tablero muestra el saldo de los 3 bancos sumado.
2. Ir a **Cuentas** y vincular una cuenta nueva con cualquier número de 6 a 12 dígitos. Se importan sus movimientos al instante.
3. Ir a **Movimientos**, filtrar por categoría y cambiar la categoría de un movimiento.
4. En **Presupuestos**, el de *Entretenimiento* (límite bajo) aparece **superado** con su alerta en el inicio.
5. **Circuit Breaker en vivo:**
   ```bash
   docker stop banco-pacifico
   ```
   Pulsar **Sincronizar bancos**. Los otros dos bancos se sincronizan y Banco Pacífico aparece como "no disponible", sin que la app se caiga. Si se pulsa varias veces, el circuito se **abre** (se puede ver en `docker logs agregador-service`). Después:
   ```bash
   docker start banco-pacifico
   ```
   Pasados unos 20 segundos, el circuito vuelve a cerrarse.

---

## 📁 Estructura

```
billetera-unificada/
├── docker-compose.yml
├── mysql/init.sql
├── gateway/              (Spring Cloud Gateway)
├── usuarios-service/     (usuarios + BCrypt)
├── agregador-service/    (dominio: entity, repository, dto, service, controller, integracion, config)
├── bancos-simulados/     (3 APIs bancarias ficticias)
└── frontend/             (Thymeleaf)
```

Cada carpeta tiene su propio `pom.xml` y `Dockerfile` (multi-stage: compila con Maven y ejecuta con un JRE liviano).

**Tecnologías:** Java 21 · Spring Boot 3.5 · Spring Cloud 2025.0 (Gateway, CircuitBreaker Resilience4j) · Spring Data JPA · MySQL 8.4 · Thymeleaf · Docker
