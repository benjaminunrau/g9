# AI Use Declaration

AI assistants used:

- GitHub Copilot SDK in VS Code (2026-10-30 and 2026-10-31): reviewing the assignment/planning documents, project documentation, initial Spring Boot and Angular scaffolds, the health check, the Property/Client/Inquiry APIs and session authentication.
- Claude Code (CLI), model Claude Sonnet 5.5 (2026-12-01 and 2026-12-02): auditing the docs against the assignment PDF, backend role/ownership authorization (`@PreAuthorize`, `PropertyAccess`, `InquiryAccess`, agent assignment, `GET /api/users/agents`), the whole Angular frontend (auth service, interceptor, guards, screens), tests, a scripted headless-browser walkthrough (Playwright, kept outside the repository), README/docs updates and the git commits. All generated code and documentation must be reviewed and understood by both project members before submission or defense.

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
