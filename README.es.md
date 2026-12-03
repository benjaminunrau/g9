# CRM Inmobiliario

Español · [English](README.md)

Proyecto académico de **Programación de Aplicaciones en Redes**, FP-UNA, 2026. Un CRM interno, pequeño y funcional, para una organización inmobiliaria: API REST con Spring Boot, aplicación de página única en Angular y PostgreSQL.

## Alcance del proyecto

La versión académica es una herramienta interna para una organización precargada:

- Los **administradores** gestionan inmuebles, clientes, consultas y cuentas de agentes.
- Los **agentes** trabajan con los inmuebles que tienen asignados, además de los clientes y las consultas de sus inmuebles.
- Los datos viven en PostgreSQL y se exponen mediante una API REST de Spring Boot; una SPA de Angular la consume.

Flujo principal: iniciar sesión, gestionar un inmueble y un cliente, registrar una consulta que los vincule y actualizar el estado de esa consulta.

**Fuera del alcance del MVP académico:** portal público de inmuebles, alta de varias organizaciones o gestión de inquilinos (SaaS), facturación, administración de propiedades, manejo de contratos, automatización de WhatsApp y funciones de IA.

## Funcionalidades

- Inicio de sesión con sesión de servidor y protección CSRF; dos roles (ADMIN, AGENT) aplicados en el backend con `@PreAuthorize` y controles de pertenencia.
- CRUD completo de **inmuebles** y **clientes**; las **consultas** vinculan un cliente con un inmueble y pasan por los estados Nueva → Contactado → Visita agendada → Cerrada.
- Panel con contadores; las tarjetas «Disponibles» y «Consultas nuevas» abren la lista correspondiente ya filtrada. Las listas de inmuebles y consultas tienen filtro por estado.
- **Gestión de agentes (solo ADMIN):** listar, crear, editar, activar/desactivar y restablecer la contraseña de las cuentas de agentes (pantalla `/agents`, API `/api/users/agents`). Un agente desactivado no puede iniciar sesión; sus inmuebles asignados se conservan.
- Validación con Bean Validation y errores JSON uniformes, documentación OpenAPI/Swagger, migraciones Flyway, CORS restringido al origen del frontend, guards de rutas en Angular e interceptor HTTP que envía las credenciales y la cabecera CSRF.
- Estados de carga, vacío y error en todas las pantallas; formularios con validación.

## Tecnología y versiones

Las versiones de abajo fueron verificadas contra las publicadas en Educa.

| Componente | Versión |
|---|---|
| Java | 21 (JDK, no solo JRE; JDK 21 es la configuración validada) |
| Spring Boot | 4.1.2 |
| Angular / Angular CLI | 22.2 / 22.2.5 |
| Node.js | 22.22.3 u otra versión compatible con Angular 22 |
| PostgreSQL | 18 (imagen de contenedor `postgres:18-alpine`) |
| Maven | 3.10.0 mediante Maven Wrapper |

Las contraseñas se almacenan con **BCrypt** a través de la abstracción `PasswordEncoder` de Spring Security, configurada en un único lugar (`SecurityConfiguration`) para poder cambiar el algoritmo después del curso. Argon2id queda diferido a propósito; ver [docs/execution-plan.md](docs/execution-plan.md).

Para el mapeo de requisitos y la secuencia de trabajo ver [docs/execution-plan.md](docs/execution-plan.md); para la verificación ver [docs/test-plan.md](docs/test-plan.md). Las herramientas de IA utilizadas y los prompts sin editar se declaran en [AI.md](AI.md).

## Desarrollo local

Se necesitan tres terminales: base de datos, backend y frontend.

### Requisitos previos

- **JDK 21** (un JDK completo con `javac`). Si hay varios JDK instalados, seleccioná el correcto de forma explícita, por ejemplo `export JAVA_HOME=/usr/lib/jvm/java-21-openjdk`. Maven falla con «release version 21 not supported» cuando toma un Java que es solo JRE o es anterior.
- Node.js 22.22.3 u otra versión compatible con Angular 22, y npm.
- Docker Compose o Podman Compose.
- Acceso a la red en la primera instalación para descargar las dependencias de Maven y npm.

### 1. Configurar e iniciar la base de datos

Desde la raíz del proyecto:

```sh
cp .env.example .env
docker compose up -d db        # o: podman compose up -d db
```

La base de datos escucha solo en localhost. Las credenciales de `.env.example` son para desarrollo local y nunca deben usarse en un entorno desplegado. En el primer arranque del backend, Flyway crea las tablas y la organización de demostración.

### 2. Cuentas de demostración y datos de ejemplo

Las cuentas y los datos de ejemplo son opcionales y se controlan desde `.env` (ignorado por git). Para usar las cuentas de demostración, definí:

```dotenv
DEMO_ADMIN_EMAIL=admin@demo.test
DEMO_ADMIN_PASSWORD=Admin12345!
DEMO_AGENT_EMAIL=agent@demo.test
DEMO_AGENT_PASSWORD=Agent12345!
DEMO_DATA_ENABLED=true
```

| Rol | Correo | Contraseña | Qué puede hacer |
|---|---|---|---|
| ADMIN | `admin@demo.test` | `Admin12345!` | Todo: crear/eliminar inmuebles, asignar agentes, eliminar clientes, gestionar cuentas de agentes, ver todas las consultas |
| AGENT | `agent@demo.test` | `Agent12345!` | Editar solo los inmuebles asignados; gestionar clientes; trabajar con las consultas de sus inmuebles |

Son valores solo para desarrollo local.

- **Cuentas:** el correo y la contraseña de un rol se definen juntos. Una cuenta se crea solo si su correo todavía no existe; las contraseñas existentes nunca se restablecen. Dejá los valores en blanco si no querés cuentas de demostración.
- **Datos de ejemplo:** con `DEMO_DATA_ENABLED=true`, el primer arranque carga 10 inmuebles (todos los tipos, estados y ambas monedas), 6 clientes y 8 consultas. Solo se ejecuta cuando todavía no hay inmuebles ni clientes, y asigna algunos inmuebles al agente de demostración: el agente ve 5 de las 8 consultas y el administrador ve las 8.
- **Empezar de cero:** ejecutá `docker compose down -v` (o `podman compose down -v`) y volvé a iniciar la base de datos y el backend.

### 3. Ejecutar el backend

```sh
cd backend
set -a
. ../.env
set +a
./mvnw spring-boot:run
```

- API: `http://localhost:8080` — verificación de estado en `/api/health`.
- Swagger UI: `http://localhost:8080/swagger-ui.html`. El estado de salud y la documentación de la API son públicos; el resto de la API requiere sesión.
- `GET /api/auth/csrf` entrega la cookie CSRF necesaria antes de `POST /api/auth/login`; luego están disponibles `GET /api/auth/me` y `POST /api/auth/logout`.

### 4. Ejecutar el frontend

```sh
cd frontend
npm ci
npm start
```

Abrí `http://localhost:4200` e iniciá sesión con una cuenta de demostración. Si la pantalla de login muestra «No se pudo conectar con el servidor», el backend no está en ejecución. La URL base de la API se define en [frontend/src/app/core/api-config.ts](frontend/src/app/core/api-config.ts).

### Pruebas

```sh
(cd backend && ./mvnw test)                       # requiere JDK 21; no necesita base de datos
(cd frontend && npm test -- --watch=false)
(cd frontend && npm run build)
```

Detené la base de datos con `docker compose down`; agregá `-v` para borrar también sus datos.

## Principios de diseño

- Las reglas de negocio viven en los servicios, no en los controladores.
- La autorización se aplica en el backend; los guards de Angular no son una frontera de seguridad.
- Los identificadores de agente u organización enviados por el cliente nunca eluden los controles de pertenencia.
- Los estados persistidos son neutrales respecto del idioma; las etiquetas se traducen en la interfaz.
- Los registros referenciados no se eliminan físicamente: no se puede borrar un inmueble o cliente mientras haya consultas que lo referencien.
- Las cuentas ADMIN no se pueden crear, editar ni desactivar mediante la API; solo se gestionan cuentas AGENT.
- Las garantías de multi-tenencia para producción están fuera del alcance; una columna `organizationId` por sí sola no es aislamiento entre inquilinos.

## Estructura del repositorio

```text
backend/       API Spring Boot, migraciones Flyway y pruebas del backend
frontend/      SPA Angular y pruebas del frontend
docs/          Plan de ejecución y plan de pruebas
compose.yaml   Servicio local de PostgreSQL
AI.md          Declaración de uso de IA y prompts sin editar
README.md      Versión en inglés de este archivo
```
