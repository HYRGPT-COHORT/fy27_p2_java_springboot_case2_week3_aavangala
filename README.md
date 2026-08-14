# Issue Tracking System

Spring Boot microservices project using Eureka, OpenFeign, Spring Cloud Gateway, MySQL, and Swagger.

## Services

| Service | Port | Responsibility |
| --- | --- | --- |
| eureka-server | 8761 | Service discovery dashboard |
| api-gateway | 8080 | Gateway for all `/api/**` endpoints |
| user-service | 8081 | Users, roles, and login |
| project-service | 8082 | Projects owned by project owners |
| issue-service | 8083 | Issues assigned to assignees |

## Local Configuration

Set these environment variables before starting the database-backed services:

```text
DB_USERNAME=root
DB_PASSWORD=your-mysql-password
```

The default database user is `root`. Each service creates its database automatically when MySQL is available on `localhost:3306`.

## Roles and Authorization

- `PROJECT_OWNER` creates, updates, and deletes only their own projects.
- A project cannot be deleted while it still has issues.
- A project owner creates issues only in projects they own and assigns an `ASSIGNEE`.
- `ASSIGNEE` updates and deletes only issues assigned to them.
- Protected requests include `X-User-Id`, which identifies the caller for this training project. It is not a replacement for production authentication.

## Demo Workflow

1. Start Eureka, then user-service, project-service, issue-service, and api-gateway.
2. Create one `PROJECT_OWNER` user and one `ASSIGNEE` user at `POST /api/users`.
3. Create a project at `POST /api/projects` with the owner's `X-User-Id` header.
4. Create an issue at `POST /api/issues` with the owner's `X-User-Id` header, the generated project ID, and the assignee user ID.
5. Update or delete that issue with the assignee's `X-User-Id` header.

## Identifier Guide

| Field | Meaning |
| --- | --- |
| `userId` | Generated ID of a user |
| Project `id` | Generated ID of a project |
| Issue `id` | Generated ID of an issue |
| Issue `project` | ID of the project containing the issue |
| Issue `assignee` | ID of the user assigned to the issue |
| Project `projectOwner` | ID of the user who owns the project; set from `X-User-Id` |

Swagger is available directly from each business service:

- `http://localhost:8081/swagger-ui.html`
- `http://localhost:8082/swagger-ui.html`
- `http://localhost:8083/swagger-ui.html`
