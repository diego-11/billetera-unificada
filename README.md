# 💳 Billetera Unificada

**Proyecto final – Desarrollo de Software III – Univalle**

Aplicación web basada en microservicios que centraliza, en un solo lugar, las cuentas de varios bancos. El usuario vincula sus cuentas con su consentimiento y puede:

- ver su saldo total,
- ver todos sus movimientos juntos y categorizados,
- ver en qué gasta su dinero,
- recibir alertas cuando supera un presupuesto,
- conversar con **FinanBot**, un asistente que analiza sus gastos, le sugiere cuánto ahorrar y le ayuda a cumplir sus metas de ahorro.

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

**Usuarios de prueba** (vienen precargados, no hay que crear nada):

| Usuario | Contraseña | Rol | Para qué sirve |
|---|---|---|---|
| `demo@billetera.com` | `demo123` | ADMIN | Usuario principal de la demostración: 3 cuentas, 4 presupuestos y 3 metas. Ve el menú de administración. |
| `ana@billetera.com` | `ana123` | USUARIO | Segundo usuario con sus propias cuentas. Sirve para mostrar que un usuario normal no ve la administración y que no puede consultar datos de otro (403). |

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
                 └──┬────────┬──────────────────────────┐
        /api/usuarios/**     │  /api/titulares, bancos,  │  /api/analisis/**, /api/metas/**
                    │        │  cuentas, presupuestos,   │
                    │        │  movimientos, categorias  │
                    │        │                   ┌───────▼──────────┐
                    │        │                   │ analisis-service │ :8084  (FinanBot)
                    │        │                   └───────┬──────────┘
                    │        │◄──────────────────────────┘  consulta movimientos, presupuestos y cuentas
        ┌───────────▼──┐  ┌──▼────────────────┐   Circuit Breaker + Adapter    ┌────────────────┐
        │  usuarios-   │  │  agregador-service │ ─────────────────────────────► │ banco-andino   │ (formato A)
        │  service     │  │  (dominio)         │ ─────────────────────────────► │ banco-pacifico │ (formato B)
        │  :8081       │  │  :8082             │ ─────────────────────────────► │ banco-coopera  │ (formato C)
        └──────┬───────┘  └─────────┬──────────┘                                └────────────────┘
               │                    │                                            bancos-simulados :8083
         ┌─────▼────────────────────▼────────────────────┐
         │  MySQL 8.4                                    │
         │  db_usuarios  │  db_agregador  │  db_analisis │  (una BD por microservicio)
         └───────────────────────────────────────────────┘
```

| Microservicio | Puerto | Responsabilidad |
|---|---|---|
| `gateway` | 8080 | **API Gateway**: punto único de entrada; enruta cada petición al servicio correcto |
| `usuarios-service` | 8081 | Registro, login (contraseñas con **BCrypt**), CRUD de usuarios |
| `agregador-service` | 8082 | **Dominio principal**: titulares, bancos, cuentas vinculadas, movimientos y presupuestos |
| `analisis-service` | 8084 | **FinanBot**: analista de gastos, asistente de presupuesto y ahorro, metas de ahorro y chat |
| `bancos-simulados` | 8083 | **Entidad secundaria**: simula la API de 3 bancos (una imagen, 3 contenedores) |
| `frontend` | 8090 | Interfaz web con Thymeleaf; consume la API **solo a través del gateway** |

### Patrones utilizados

- **API Gateway** (Spring Cloud Gateway).
- **Circuit Breaker** (Resilience4j): hay un circuito por banco. Si un banco falla, el circuito se abre y la app sigue funcionando con los demás bancos y con los últimos datos guardados.
- **Adapter**: cada banco responde con un formato JSON distinto, y `AndinoAdapter`, `PacificoAdapter` y `CooperaAdapter` lo traducen a un modelo común.
- **DTO + Service + Repository**: los controladores nunca exponen entidades JPA.
- **Database per Service**: cada microservicio tiene su propia base de datos.
- **Composición de servicios**: `analisis-service` no copia los movimientos; los consulta en vivo a `agregador-service` (con `RestClient` y *timeouts*) y reenvía el usuario autenticado, así que el control de propiedad del agregador también protege a FinanBot.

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

### 🧪 Datos de demostración

Los datos se cargan solos al arrancar, con el `data.sql` de cada servicio (`INSERT IGNORE`, así que reiniciar no los duplica). Cualquier integrante que clone el repositorio y ejecute `docker compose up --build` obtiene **los mismos datos**:

| Base | Datos precargados |
|---|---|
| `db_usuarios` | 2 usuarios: demo (ADMIN) y Ana (USUARIO) |
| `db_agregador` | 3 bancos; titular demo con 3 cuentas (una por banco) y 4 presupuestos del mes actual; titular Ana con 2 cuentas y 2 presupuestos |
| `db_analisis` | 4 metas de ahorro: 3 del demo (una ya cumplida) y 1 de Ana |

Los **movimientos** no se guardan en `data.sql`: los entregan los bancos simulados y se importan al iniciar sesión en la web (unos 200 para el usuario demo, de los últimos 60 días). Los bancos los generan a partir del número de cuenta, así que en cualquier computador salen los mismos movimientos (las fechas se calculan desde el día actual, para que siempre haya datos del mes en curso).

> Para volver a los datos iniciales (por ejemplo, después de ensayar la demostración), ejecutar `docker compose down -v` y luego `docker compose up --build`. Ojo: `-v` borra todo lo que se haya creado a mano.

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

### FinanBot (analisis-service)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/analisis/info` | Información del servicio |
| GET | `/api/analisis/gastos?titularId=1&mes=2026-12&comparar=2026-11` | **Analista de gastos**: total, top de categorías, comparación justa contra los mismos días del otro mes y hallazgos en lenguaje natural |
| GET | `/api/analisis/ahorro?titularId=1&mes=2026-12` | **Asistente de ahorro**: proyección del mes, ahorro estimado, estado de cada presupuesto, alertas y sugerencias |
| POST | `/api/analisis/chat` | **Chat**: responde preguntas sobre gastos, presupuestos, ahorro, metas y saldo |
| GET / POST | `/api/metas?titularId=1` · `/api/metas` | Listar / crear metas de ahorro |
| GET / PUT / DELETE | `/api/metas/{id}` | Buscar / actualizar / eliminar |
| POST | `/api/metas/{id}/abonos` | Abonar dinero a una meta |

`mes` es opcional (por defecto, el mes actual) y no puede ser un mes futuro. Ejemplo de chat:

```json
POST /api/analisis/chat
{ "titularId": 1, "pregunta": "¿Cuánto llevo en comida este mes?" }
```

**Cómo entiende FinanBot las preguntas:** reconoce la *intención* por palabras clave (sin tildes ni mayúsculas, y con sinónimos: "comida" → Alimentación, "taxi" → Transporte...) y responde **solo con datos reales** del usuario. No usa un modelo de lenguaje externo, así que no necesita claves de API y sus respuestas son predecibles. Si no entiende una pregunta, lo dice y sugiere preguntas que sí sabe responder. FinanBot **solo consulta**: nunca hace transferencias ni mueve dinero.

### APIs de los bancos simulados (red interna de Docker)
| Banco | Formato | Endpoints |
|---|---|---|
| Banco Andino | A | `GET /api/v1/accounts/{numero}` · `GET /api/v1/accounts/{numero}/transactions` |
| Banco Pacífico | B | `GET /pacifico/saldo?cuenta=` · `GET /pacifico/movimientos?cuenta=` |
| CooperaCafé | C | `GET /coop/socios/{numero}/estado` |

---

## 🎬 Guion para la demostración

1. Ejecutar `docker compose up --build` y entrar con el usuario demo. Al iniciar sesión se importan los movimientos de los bancos y el tablero muestra el saldo de los 3 bancos sumado.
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
6. **FinanBot:** entrar a **🤖 FinanBot**. Muestra cuánto se gastó frente al mismo periodo del mes anterior, en qué categorías subió o bajó el gasto, el ahorro estimado y sugerencias. En el chat, preguntar por ejemplo *"¿en qué gasto más?"*, *"¿cuánto llevo en comida?"* o *"¿cómo van mis presupuestos?"*. Una pregunta fuera de tema muestra cómo FinanBot reconoce lo que no sabe.
7. **Metas de ahorro:** desde FinanBot, ir a **🏁 Mis metas de ahorro**, crear una meta con fecha límite (calcula cuánto separar al mes) y abonarle dinero hasta cumplirla.

> Si se reinicia un solo servicio (`docker compose up -d --build analisis-service`), conviene reiniciar también el gateway (`docker compose restart gateway`), porque guarda en caché la IP anterior del contenedor.

---

## 📁 Estructura

```
billetera-unificada/
├── docker-compose.yml
├── mysql/init.sql
├── gateway/              (Spring Cloud Gateway)
├── usuarios-service/     (usuarios + BCrypt)
├── agregador-service/    (dominio: entity, repository, dto, service, controller, integracion, config)
├── analisis-service/     (FinanBot: analista de gastos, asistente de ahorro, metas y chat)
├── bancos-simulados/     (3 APIs bancarias ficticias)
└── frontend/             (Thymeleaf)
```

Cada carpeta tiene su propio `pom.xml` y `Dockerfile` (multi-stage: compila con Maven y ejecuta con un JRE liviano).

**Tecnologías:** Java 21 · Spring Boot 3.5 · Spring Cloud 2025.0 (Gateway, CircuitBreaker Resilience4j) · Spring Data JPA · MySQL 8.4 · Thymeleaf · Docker
