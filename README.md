# Backoffice

> Provides a server-rendered internal administration panel for managing users, roles, and audit logs with form-based authentication.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)

## Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Ecosystem](#ecosystem)
- [Contributing](#contributing)

## Overview

Backoffice is a Spring Boot web application that serves as an internal administration panel. It supports user registration, role-based access control (Admin / User), profile management, audit logging, and user lifecycle operations (create, deactivate, reactivate, password reset). The UI is server-rendered with Thymeleaf templates and secured through Spring Security with form-based login. A `DataSeeder` provisions an initial admin account on first startup.

## Architecture

The application follows a standard Spring MVC layered architecture with server-side rendering:

```
Templates (Thymeleaf HTML)
    ↑ rendered by
Controllers (Auth, User, Profile, Audit, Home)
    ↓
Services (UserService, AuditService)
    ↓
Repositories (UserRepository, AuditLogRepository)
    ↓
PostgreSQL (backoffice)
```

- **AuthController** — Renders the login page; Spring Security handles authentication.
- **UserController** — CRUD operations for user management (list, create, delete, reactivate, role toggle, password reset).
- **ProfileController** — User profile viewing and editing, including initial profile setup flow.
- **AuditController** — Paginated audit log viewer.
- **HomeController** — Dashboard landing page.
- **SecurityConfig** — Configures form login, role-based URL access, and a custom authentication success handler that redirects incomplete profiles.
- **DataSeeder** — Seeds the database with an initial admin user on first run.

### Containerisation

A `Dockerfile` builds the application with Maven and produces a lightweight JRE image. The `docker-compose.yml` provisions both the application container (port `8080`) and a PostgreSQL 15 Alpine container (port `5432`).

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.x |
| Web Layer | Spring MVC |
| Templates | Thymeleaf |
| Security | Spring Security (form-based login, role-based access) |
| ORM | Spring Data JPA (Hibernate) |
| Database | PostgreSQL 15 |
| Migrations | Flyway |
| Validation | Jakarta Bean Validation |
| Build | Maven (with Maven Wrapper) |
| Containerisation | Docker, Docker Compose |

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+ (or use the included `mvnw` wrapper)
- Docker and Docker Compose (for containerised setup)

### Installation

```bash
# Clone the repository
git clone https://github.com/contatovictorhugos/bko-project.git
cd bko-project

# Install dependencies
./mvnw clean install
```

### Configuration

| Variable | Description | Example |
|---|---|---|
| `SPRING_DATASOURCE_URL` | JDBC connection string | `jdbc:postgresql://localhost:5432/backoffice` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `admin` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `adminpassword` |

### Running locally

```bash
# Start the database with Docker Compose
docker compose up -d db

# Run the application
./mvnw spring-boot:run
```

Or run the full stack in containers:

```bash
docker compose up --build
```

The application starts on **port 8080**. Navigate to `http://localhost:8080/login` to access the admin panel.

## Project Structure

```
bko-project/
├── src/
│   ├── main/
│   │   ├── java/com/backoffice/core/
│   │   │   ├── config/           # Data seeder
│   │   │   ├── controller/       # MVC controllers (Auth, User, Profile, Audit, Home)
│   │   │   ├── domain/           # JPA entities (User, AuditLog, RoleType)
│   │   │   ├── dto/              # Data transfer objects
│   │   │   ├── repository/       # Spring Data repositories
│   │   │   ├── security/         # Security config, UserDetails, success handler
│   │   │   └── service/          # Business logic (UserService, AuditService)
│   │   └── resources/
│   │       ├── db/migration/     # Flyway SQL migrations
│   │       ├── templates/        # Thymeleaf HTML templates
│   │       │   ├── fragments/    # Reusable template fragments (head, sidebar)
│   │       │   ├── login.html
│   │       │   ├── users-list.html
│   │       │   ├── profile-setup.html
│   │       │   ├── profile-edit.html
│   │       │   ├── audit-list.html
│   │       │   └── logout-success.html
│   │       └── application.yml
│   └── test/                     # Unit and integration tests
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Ecosystem

This project is part of the **Projetcs** suite. The following projects work together:

| Project | Role | Depends On |
|---|---|---|
| **key-management-service** | REST API — cryptographic key lifecycle management | PostgreSQL |
| **mail-notifier-service** | REST API — transactional email delivery with encryption | key-management-service API, PostgreSQL, Brevo |
| **fipe-csv** | REST API — FIPE vehicle pricing table to CSV export | FIPE public API |
| **bko-project** | Server-rendered web app — internal backoffice administration | PostgreSQL |
| **split-csv** | CLI tool — splits large CSV files into smaller parts | — |
| **mergeCSV** | CLI tool — merges multiple CSV files into one | — |
| **prj_extensao** | Mobile app (React Native / Expo) — Methodist church community app | Firebase |

> **This project**: `bko-project` (Backoffice) is a standalone internal administration panel. It does not depend on other projects in this suite; it manages its own PostgreSQL database for user and audit data.

## Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature-name`
3. Commit your changes: `git commit -m 'feat: add your feature'`
4. Push to the branch: `git push origin feature/your-feature-name`
5. Open a Pull Request.

Please follow [Conventional Commits](https://www.conventionalcommits.org/) for commit messages.
