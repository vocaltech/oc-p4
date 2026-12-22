# 🌿 EcoReno

> **EcoReno** is an internal management web application designed for EcoRéno team members.

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Key features](#-key-features)
- [Tech stack](#-tech-stack)
- [Architecture](#-architecture)
- [Screenshots](#-screenshots)
- [Domain & data model](#-domain--data-model)
- [Renovation request workflow](#-renovation-request-workflow)
- [REST API reference](#-rest-api-reference)
- [Getting Started](#-getting-started)
- [Online Demo](#-online-demo)
- [Testing](#-testing)
- [Accessibility](#-accessibility)
- [License](#-license)

---

## 🔍 Overview

EcoReno provides a centralized platform for managing green home renovation projects.<br> 
The application enforces strict business rules and status transition workflows.

---

## ✨ Key features

- 🔒 **Role-Based Authentication & Security**: Secure login supporting `EMPLOYE` and `ADMIN` user roles - with granular access controls.
- 👥 **Client management**: Create, list, and view client profiles with contact details and residential addresses.
- 🏗️ **Renovation project lifecycle**: Comprehensive tracking of renovation requests across distinct workflow statuses.
- 🔎 **Filtering and pagination**: Multi-criteria filtering by project status and renovation type - with pagination capability.
- 👤 **Workload assignment**: Role-restricted update permissions allowing admins to reassign projects across employees.
- 📚 **Interactive API documentation**: Built-in Swagger UI powered by Springdoc OpenAPI.
- ♿ **WCAG AA compliance**: High-contrast, keyboard-navigable UI with full ARIA and semantic layout compliance.

---

## 🛠️ Tech stack

| Category | Technology | Description |
| :--- | :--- | :--- |
| **Language** | Java 25 | Latest Java platform features and modern syntax |
| **Framework** | Spring Boot 4.0 | Core backend framework and auto-configuration |
| **Data access** | Spring Data JPA | ORM layer for database mapping and repository abstractions |
| **Database** | SQLite JDBC | Lightweight, embedded relational database engine |
| **Security** | Spring Security | Authentication, authorization, and session management |
| **Frontend templates**| Spring Boot starter Thymeleaf | Server-side HTML rendering engine |
| **Security dialect** | Thymeleaf extras SpringSecurity6 | Role-based UI element rendering in templates |
| **Validation** | Spring Boot starter validation | Bean validation annotations (`@NotNull`, `@Email`, etc.) |
| **Web MVC** | Spring Boot starter WebMVC | REST controllers and MVC pattern routing |
| **API Docs** | Springdoc OpenAPI starter UI | Automated OpenAPI v3 spec generation & Swagger UI |
| **Utilities** | Lombok | Automatic code generation for DTOs and entities |
| **Testing** | Spring Boot test starter | Integration and unit testing suite |

**Miscellaneous tools**:
- IDE: IntelliJ JetBrains
- Code quality: SonarQube
- UML Diagram: PlantUML
- AI Coding Agent: Kilo Code

---

## 🏗️ Architecture

### Architecture

The application is a **modular layered monolith** following a classic Spring Boot MVC + Thymeleaf hybrid pattern.<br>
It exposes both:

- **HTML views** (Thymeleaf) for the browser UI
- **REST JSON APIs** (`/api/**`) for programmatic / Swagger access

Using this architecture has a lot of advantages:
- The 3-layer structure follows the pattern **Separation of Concerns**: Controller -> Service -> Repository
- Single deployment unit: One JAR only (zero infrastructure overhead)
- Simpler data consistency: One SQLite file (no distributed transactions)
- Faster iteration: Adding a feature touches controllers, services, and repositories in the same repo

**Trade-off accepted**: this app can't scale for high traffic, but it's a good fit for an internal tool. 

### Package structure tree

```
com.ecoreno
├── EcorenoApplication          # @SpringBootApplication + @EnableJpaAuditing + data seeders
├── config/
│   ├── WebSecurityConfig          # Security filter chain, in-memory users, BCrypt
│   ├── OpenApiConfig              # OpenAPI 3 definition, BasicAuth scheme, server profiles
│   └── EncryptDecryptConverter    # JPA AttributeConverter for AES field encryption
├── controller/
│   ├── ProjectController          # @RestController /api/demandes (JSON CRUD)
│   ├── ClientController           # @RestController /api/clients (JSON)
│   ├── EmployeController          # @RestController /api/employes (JSON, list only)
│   ├── ProjectPageController      # @Controller Thymeleaf MVC (/, /projects/*, /logout-success)
│   ├── ClientPageController       # @Controller Thymeleaf MVC (/clients)
│   ├── LoginController            # @Controller (/login)
│   └── AdviceController           # @RestControllerAdvice (global exception handling)
├── service/
│   ├── ProjectService             # Business logic: pagination, specs, status transitions, ownership
│   ├── ClientService              # Paged/sorted client listing
│   ├── EmployeService             # Employee list → DTO mapping
│   └── ClientNormalizationRunner  # CommandLineRunner: normalizes client names at startup
├── model/
│   ├── Project                    # JPA entity (audited, @ManyToOne client/employe)
│   ├── Client                     # JPA entity (name normalization, @OneToMany projects)
│   ├── Employe                    # JPA entity (AES-encrypted password, role enum)
│   ├── ProjectStatus              # Enum + state-machine transition validation
│   ├── TypeRenovation             # Enum
│   └── Role                       # Enum (EMPLOYEE, ADMIN)
├── dto/
│   ├── ProjectDto                 # Java record for create/update input (validated)
│   └── EmployeDto                 # Java record for employee read output
├── repository/
│   ├── ProjectRepository          # JpaRepository + JpaSpecificationExecutor
│   ├── ClientRepository           # JpaRepository + findByNom
│   └── EmployeRepository          # JpaRepository
│   └── ProjectSpecifications      # JPA Criteria API specs (type, status, employee)
├── util/
│   └── EncryptDecryptUtil         # AES-256 encryption with hardcoded UUID secret
└── exception/
    └── ResourceNotFoundException  # RuntimeException for 404 mapping
```

### Dual interface: HTML + REST

**Thymeleaf controllers** (`@Controller`) return view names (`projects`, `clients`, `create-project`, `update-project`, `login`, `logout`) — server-side rendered HTML.

**REST controllers** (`@RestController` under `/api`) return JSON (`Page<Project>`, `Project`, `List<Client>`, etc.) and are documented with Springdoc OpenAPI annotations (`@Operation`, `@ApiResponse`, `@SecurityRequirement`).

### Security model

- **Authentication:** In-memory `UserDetailsService` with two hard-coded users (`john_user`/`pass_staff` = `ROLE_USER`, `jane_admin`/`pass_admin` = `ROLE_ADMIN`). Passwords encoded with BCrypt.
- **Session:** `SessionCreationPolicy.IF_REQUIRED` (stateful HTTP sessions, cookie `JSESSIONID`). CSRF is enabled (`Customizer.withDefaults()`), and a `/csrf-token` endpoint issues tokens for AJAX/fetch clients.
- **Authorization:** URL-level — all requests except the whitelist (`/login`, `/api/auth/login`, `/v3/api-docs/**`, `/swagger-ui/**`, `/css/**`) require authentication. Role-based enforcement (admin vs. employee) is done manually in the service layer via `SecurityContextHolder`, not via `@PreAuthorize`.
- **`EncryptDecryptConverter`:** The `Employe.motDePasse` column is transparently AES-256 encrypted at the JPA layer using a hardcoded UUID secret (`d92fccd1-9c14-48b1-904f-4ff78a48e999`).

---

## 🖼️ Screenshots

*Below are key UI interfaces of the EcoReno platform:*


| | |
|:-------------------------:|:-------------------------:|
| <a href="docs/screenshots/login.png" target="_blank"><img src="docs/screenshots/login.png" alt="login" width="200"></a><br>**1. Login screen** | <a href="docs/screenshots/login_error.png" target="_blank"><img src="docs/screenshots/login_error.png" alt="Login error" width="200"></a><br>**2. Login error** |
| <a href="docs/screenshots/projets_liste.png" target="_blank"><img src="docs/screenshots/projets_liste.png" alt="Projets Liste" width="200"></a><br>**3. Projects list** | <a href="docs/screenshots/projets_liste_hover.png" target="_blank"><img src="docs/screenshots/projets_liste_hover.png" alt="Projets liste hover.png" width="200"></a><br>**4. Projects list hover** |
| <a href="docs/screenshots/projets_liste_filter_status.png" target="_blank"><img src="docs/screenshots/projets_liste_filter_status.png" alt="Projets Liste - filtrés par statut" width="200"></a><br>**5. Projects list filtered by status** | <a href="docs/screenshots/projets_liste_filter_type.png" target="_blank"><img src="docs/screenshots/projets_liste_filter_type.png" alt="Projets Liste - filtrés par type" width="200"></a><br>**6. Projects list filtered by type** |
| <a href="docs/screenshots/projet_creation.png" target="_blank"><img src="docs/screenshots/projet_creation.png" alt="Projet creation" width="200"></a><br>**7. Project creation** | <a href="docs/screenshots/projet_creation_error.png" target="_blank"><img src="docs/screenshots/projet_creation_error.png" alt="Projet Creation Error.png" width="200"></a><br>**8. Project creation validation** |
| <a href="docs/screenshots/projets_update.png" target="_blank"><img src="docs/screenshots/projets_update.png" alt="Projet Update" width="200"></a><br>**9. Project update** | <a href="docs/screenshots/clients_liste.png" target="_blank"><img src="docs/screenshots/clients_liste.png" alt="Clients List.png" width="200"></a><br>**10. Clients list** |

---

## 📊 Domain & data model

The EcoReno data model consists of three primary entities:

<details>
<summary>Expand to view entity-relationship diagram</summary>

```mermaid
erDiagram
    CLIENT ||--o{ DEMANDE : "requests"
    UTILISATEUR ||--o{ DEMANDE : "manages"

    CLIENT {
        bigint id PK
        varchar nom
        varchar email
        varchar telephone
        varchar adresse_logement
    }

    UTILISATEUR {
        bigint id PK
        varchar nom
        varchar email
        varchar password_hash
        enum role "EMPLOYE | ADMIN"
    }

    DEMANDE {
        bigint id PK
        varchar reference UK
        text description
        enum type_renovation "ISOLATION | CHAUFFAGE | VENTILATION | MENUISERIES | AUTRE"
        enum statut "REÇU | QUALIFIÉ | DEVIS_ENVOYÉ | PLANIFIÉ | TERMINÉ | REJETÉ"
        decimal montant_estime
        datetime date_creation
        datetime date_maj
        bigint client_id FK
        bigint employe_id FK
    }
```
</details>

---

## 🔄 Renovation request workflow

Requests transition through strict state validation rules to prevent unauthorized status skips:

<details>
<summary>Expand to view state transition diagram</summary>

```mermaid
stateDiagram-v2
    [*] --> REÇU
    REÇU --> QUALIFIÉ
    QUALIFIÉ --> DEVIS_ENVOYÉ
    QUALIFIÉ --> REJETÉ : Refusal
    DEVIS_ENVOYÉ --> PLANIFIÉ
    DEVIS_ENVOYÉ --> REJETÉ : Refusal
    PLANIFIÉ --> TERMINÉ
    TERMINÉ --> [*]
    REJETÉ --> [*]
```
</details>

- **States**: `REÇU` (Received), `QUALIFIÉ` (Qualified), `DEVIS ENVOYÉ` (Quote Sent), `PLANIFIÉ` (Scheduled), `TERMINÉ` (Completed), `REJETÉ` (Rejected).
- **Rules**: Terminal states (`TERMINÉ`, `REJETÉ`) cannot be reverted. Admins can update and reassign any request; employees only edit assigned requests.

---

## 🌐 REST API reference

<a href="docs/screenshots/swagger.png" target="_blank">
 <img src="docs/screenshots/swagger.png" alt="swagger" width="300">
</a>

All API exchanges use standard JSON payloads and HTTP status codes.

| Method | Endpoint | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Public | Authenticate user & receive session token |
| `GET` | `/api/demandes` | Authenticated | List demands with optional `?statut=` and `?type=` |
| `POST` | `/api/demandes` | Authenticated | Create a new renovation request |
| `GET` | `/api/demandes/{id}` | Authenticated | Fetch detailed information for a request |
| `PUT` | `/api/demandes/{id}` | Assignee / Admin | Update request status, budget, or assignment |
| `GET` | `/api/clients` | Authenticated | Retrieve list of all clients |
| `POST` | `/api/clients` | Authenticated | Register a new client profile |

> 💡 Interactive API documentation is available online at: <a href="https://ocp4.vocaltech.fr/swagger-ui/index.html" target="_blank">https://ocp4.vocaltech.fr/swagger-ui/index.html</a>

---

## 🚀 Getting Started

### Prerequisites
- **JDK 25** installed and configured in your `PATH`%
- **Build Tool**: Maven 3.9+

### 1. Clone the repository
```bash
git clone https://github.com/vocaltech/oc-p4.git
cd ecoreno
```

### 2. Configure the database
The application uses SQLite out of the box.<br>
Ensure your `application.yml` has SQLite configured:

```yaml
spring:
  datasource:
    url: jdbc:sqlite:ecoreno.db
    driver-class-name: org.sqlite.JDBC
  jpa:
    database-platform: org.hibernate.community.dialect.SQLiteDialect
    hibernate:
      ddl-auto: update
```

### 3. Build & Run
```bash
./mvnw clean spring-boot:run
```

Access the application in your browser at `http://localhost:8080`.

---

## 🔑 Online Demo

Below are the hard-coded credentials used in this demo application:

| Role | Username / Identifier | Password | Access Rights |
| :--- | :--- | :--- | :--- |
| **Employee** | `john_user` | `[staff_password]` | Manage assigned renovation requests |
| **Admin** | `jane_admin` | `[admin_password]` | Full system access, reassign requests |

<br>

> Online demo is available at: <a href="https://ocp4.vocaltech.fr/" target="_blank">https://ocp4.vocaltech.fr</a>

---

## 🧪 Testing

Execute unit and integration test suites covering Spring MVC controllers, Security, Data JPA repositories, and validation constraints:

```bash
# Run Maven tests
./mvnw test
```

> <a href="https://vocaltech.github.io/oc-p4/docs/surefire/index.html" target="_blank">Navigate to Surefire report</a>

---

## ♿ Accessibility

EcoReno adheres strictly to **WCAG 2.1 AA Guidelines**:
- **Semantic HTML**: Proper landmarks (`<header>`, `<nav>`, `<main>`, `<footer>`) and strict heading hierarchy (`<h1>`-`<h3>`).
- **Form Association**: `<label>` tags explicitly paired with inputs, error messages tied to fields via `aria-describedby`.
- **Keyboard Navigation**: Fully accessible tab stops with visible focus rings.
- **Color Independence**: Statuses use both color badges and explicit text labels.

**Accessibility for `projects.html` (Axe)**

<a href="docs/wcag/axe-projects.png" target="_blank">
 <img src="docs/wcag/axe-projects.png" alt="Axe for projects" width="300">
</a>

**Keyboard focus (Wave)**

<a href="docs/wcag/keyboard-nav-projects_1.png" target="_blank">
 <img src="docs/wcag/keyboard-nav-projects_1.png" alt="Wave Keyboard focus" width="300">
</a>

**Accessibility for `projects.html` (Wave)**

<a href="docs/wcag/wave-accessibility-projects.png" target="_blank">
 <img src="docs/wcag/wave-accessibility-projects.png" alt="Wave for projects" width="300">
</a>

<br><br>

> <a href="https://vocaltech.github.io/oc-p4/docs/lighthouse/lighthouse_report_list_projets.html" target="_blank">Navigate to Lighthouse report</a>

---

## 📝 License

Distributed under the MIT License. See `LICENSE` for more information.

