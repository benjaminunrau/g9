# AI Use Declaration

AI assistants used:

- GitHub Copilot SDK in VS Code (2026-10-30 and 2026-10-31): reviewing the assignment/planning documents, project documentation, initial Spring Boot and Angular scaffolds, the health check, the Property/Client/Inquiry APIs and session authentication.
- Claude Code (CLI), model Claude Sonnet 5.5 (2026-12-01 and 2026-12-02): auditing the docs against the assignment PDF, backend role/ownership authorization (`@PreAuthorize`, `PropertyAccess`, `InquiryAccess`, agent assignment, `GET /api/users/agents`), the whole Angular frontend (auth service, interceptor, guards, screens), tests, a scripted headless-browser walkthrough (Playwright, kept outside the repository), README/docs updates, an opt-in demo data seeder (`DemoDataSeeder`), the admin agent-management API and Angular screen, inquiry/property status filters, and the git commits. All generated code and documentation must be reviewed and understood by both project members before submission or defense.

Prompts below are reproduced as provided (a screenshot attached to one prompt is not reproduced). Continue appending prompts without editing their original wording when AI tools are used on this project.

## Unedited prompt log

### 2026-10-30 — Project context

```text
The goal in the current project is to combine doing a project for some homework, while also taking advantage and creating something I've ben meaning to create anyways, as I think ill be able to find potential clients for a realestate software. The pdf in this folder is the instructions for the project, Agents(old) is some principles I've chased with past projects, and README.md is a conversation I have already had about this same project, but now I feel like it's time to move to make things more concrete, and slowly fleshing out the whole development
```

### 2026-10-30 — Scope decision

```text
Course-first internal CRM (Recommended): properties, clients, inquiries, login and roles; defer the public website
```

### 2026-10-30 — Version preference

```text
If the pdf requests any, I'll use those otherwise, the latest models
```

### 2026-10-30 — Planning documentation

```text
Can you write an execution plan and a new readme, and test plan skeleton?
```

### 2026-10-30 — Initial project scaffold

```text
Can you start making the skeleton thn?
```

### 2026-10-30 — Password hashing migration requirement

```text
Can you add in the docs that bcrypt is suppoed to be implemented in a way that will allow it to be replaced with Argon2id after the project?
```

### 2026-10-31 — Begin implementation checklist

```text
Can you start ratteling down that list?
```

### 2026-10-31 — Continue domain/API implementation

```text
Can you start ratteling down that list?
```

### 2026-12-01 — Audit of the docs against the assignment PDF (Claude Code)

```text
can you check the pdf, and .md files in this folder? Proyecto_Final_Enunciado_ProgRedes_2026.pdf is of the highest validity, the instructions for the school project, basically check its instructions against the implementation .md's in docs/
```

### 2026-12-01 — Versions and roles

```text
versions: jdk 21 lts, springboot 4.1.x, maven the one the project provided, postgresql 18, angular 22.x with cli 22 and ts 6, node.js 24 lts. The teacher also clarified that since there can be complications between certain versions of software and so on, these are only the recommended versions, and we wont loose points for using later versions. GGALEANOPY is a colaborator, I'm not sure what roles are gonna be necessary for now, can you check if there is something in the docs or somewhere were we talked about which would be necessary?
```

### 2026-12-01 — Approve simplified role policy

```text
Yes, do that
```

### 2026-12-01 — Frontend

```text
yes, lets do the frontend next
```

### 2026-12-01 — Browser pass

```text
lets do the browser pass first, before updating ai.md and then  spliting the commits
```

### 2026-12-02 — Demo credentials

```text
what are the users and passwords?
```

### 2026-12-02 — README and login error

```text
yes, add the demo accounts to the README, also, i did podman compose up and npm start, why is it showing [Image #1]
```

### 2026-12-02 — Port already in use

```text
***************************
APPLICATION FAILED TO START
***************************

Description:

Web server failed to start. Port 8080 was already in use.

Action:

Identify and stop the process that's listening on port 8080 or configure this application to listen on another port.

[INFO] ------------------------------------------------------------------------
[ERROR] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  24.367 s
[INFO] Finished at: 2026-12-01T23:53:19-03:00
[INFO] ------------------------------------------------------------------------
[ERROR] Failed to execute goal org.springframework.boot:spring-boot-maven-plugin:4.1.2:run (default-cli) on project real-estate-crm: Process terminated with exit code: 1 -> [Help 1]
[ERROR] 
[ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
[ERROR] Re-run Maven using the -X switch to enable full debug logging.
[ERROR] 
[ERROR] For more information about the errors and possible solutions, please read the following articles:
[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoExecutionException
```

### 2026-12-02 — AI declaration and commits

```text
it works now, lets update ai.md, and then youre wellcome to make the commits
```

### 2026-12-02 — Pending work review (Claude Code)

```text
what is still needed to finish the project, other than commits from my partner?
```

Resumen de la respuesta: Claude revisó el repositorio, el plan de ejecución, el plan de pruebas y el PDF del enunciado, y listó lo pendiente: agregar al profesor como colaborador, confirmar las versiones de Educa, pruebas de persistencia contra PostgreSQL, pruebas manuales por rol, prueba de arranque limpio, completar el plan de pruebas y la entrega en Educa.

### 2026-12-02 — Full test suites (Claude Code)

```text
yes, run the full test suites
```

Resumen de la respuesta: Claude ejecutó las pruebas del backend (53 pruebas, 0 fallos) y del frontend (8 pruebas, 0 fallos) y el build de producción de Angular. Aclaró que las pruebas del backend usan mocks y que no cubren la persistencia real en PostgreSQL.

### 2026-12-02 — Mock data (Claude Code)

```text
could we generate some mock listings for the site, and any other mock data needed to prove it's working?
```

Resumen de la respuesta: Claude creó `DemoDataSeeder`, un cargador opcional (`DEMO_DATA_ENABLED=true`) que inserta 10 inmuebles, 6 clientes y 8 consultas la primera vez que se inicia contra una base vacía. Lo verificó contra PostgreSQL: el administrador ve 8 consultas y el agente 5. Documentó la opción en el README y descubrió que Maven solo compila con JDK 21 en esta máquina.

### 2026-12-02 — Dashboard filter and agent management (Claude Code)

```text
[Image #1] there is a path to /inqueries twice, and one of them states 5 for the new ones, i think it would make sense to have there be a filter to see them also. Also, it still lacks a management board for agents, like creation, etc
```

Resumen de la respuesta: Claude agregó un filtro por estado en la lista de consultas (con contadores) y en la de inmuebles; las tarjetas "Consultas nuevas" y "Disponibles" del panel ahora abren la lista ya filtrada. Además creó la gestión de agentes solo para administradores: API `/api/users/agents` (listar, crear, editar, activar/desactivar, restablecer contraseña con BCrypt) y la pantalla `/agents` en Angular. Agregó pruebas (64 en total, 0 fallos), lo verificó en vivo contra PostgreSQL y corrigió un error donde `createdAt` volvía nulo al crear un agente.

### 2026-12-02 — Commit, push and hand-in checklist (Claude Code)

```text
All looks perfect, can you commit and push so i can do the last things? i had to do a clean run still. Please point out any thing that is still missing for handing in, (my partner is not going to make a commit, so ill leave that out)
```

Resumen de la respuesta: Claude hizo tres commits (datos de demostración, API de agentes, frontend) y los subió a `main`. Indicó lo que falta para entregar: la prueba de arranque limpio, agregar a `ggaleanopy` como colaborador, actualizar `AI.md`, corregir el párrafo de estado del README, completar `docs/test-plan.md`, confirmar versiones en Educa, etiquetar y entregar. Advirtió que el requisito R11 exige commits de ambos integrantes.

### 2026-12-02 — AI.md update (Claude Code)

```text
1. I did a clean run in .../claude/cleanrun/g9 successfully, 2. is done, 3. add all promts from this chat please, with a summary of the return, (the summary should be in spanish)
```

Resumen de la respuesta: Claude agregó a este registro todos los prompts de esta conversación, sin editar su redacción, cada uno con un resumen en español de la respuesta, y actualizó la lista de herramientas de IA usadas.

### 2026-12-02 — README update and Spanish translation (Claude Code)

```text
Update the readme please, and also translate it to spanish, as also 2. The educa versions have been checked and are aokay
```

Resumen de la respuesta: Claude reescribió `README.md` (estado actual, funcionalidades, versiones confirmadas con Educa, pasos de arranque con cuentas y datos de demostración, nota sobre JDK 21), creó `README.es.md` como traducción al español, marcó como hechos los puntos correspondientes del plan de ejecución y subió los cambios.

### 2026-12-02 — Test plan (Claude Code)

```text
fill in the test plan, clean-run was run on fedora too, as sadly my partners computer has had some issues, which is why she couldnt test it, as its the same system as the development system, there was no needs to fix anything other than having to use -p g9clean because there was already an older copy on the machine.the test was completed with " fresh clone on development machine"
```

Resumen de la respuesta: Claude ejecutó una verificación en vivo contra PostgreSQL (23 comprobaciones: CRUD, flujo de consultas, errores 400/401/403/404/409, CORS) y revisó la separación en capas; con eso completó `docs/test-plan.md` (entorno Fedora 43, estados de cada prueba, listas de verificación y registro de ejecuciones, incluida la prueba de arranque limpio). Dejó como bloqueado el requisito R11 (commits de ambos integrantes) y como pendiente la revisión manual de los filtros en el navegador.
