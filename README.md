# Foundry Backend

Spring Boot 3 + PostgreSQL REST API for the **Foundry** lost & found board. It replaces the React app's
`localStorage` "database" with a real one, and replaces the demo plain-text login with BCrypt-hashed
passwords and JWT authentication.

## Tech stack

| Concern            | Choice                                                         |
|--------------------|----------------------------------------------------------------|
| Language / runtime | Java 17, Spring Boot 3.3                                       |
| Web                | `spring-boot-starter-web` (REST + Jackson)                     |
| Database           | PostgreSQL 16 via `spring-boot-starter-data-jpa` (Hibernate)   |
| Auth               | `spring-boot-starter-security`, BCrypt, JWT (`jjwt` 0.12)      |
| Validation         | `spring-boot-starter-validation` (Jakarta Bean Validation)     |
| API docs           | springdoc-openapi -> Swagger UI                                |
| Tests              | JUnit 5 (`spring-boot-starter-test`)                           |
| Local infra        | Docker Compose (PostgreSQL + the API)                          |

## Quick start

You need **JDK 17+**, **Maven 3.9+** and **Docker** (or any local PostgreSQL).

```bash
# 1. start PostgreSQL (database "foundry", user "foundry", password "foundry")
docker compose up -d db

# 2. run the API
mvn spring-boot:run
```

- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html
- On first start in an empty database it seeds a demo account: **demo@foundry.app / demo1234**
  and the four sample notices from the frontend (disable with `SEED_DATA=false`).

Tables are created automatically on startup (`spring.jpa.hibernate.ddl-auto=update`).

Everything in containers: `docker compose up --build`.

Without Docker, create the database yourself:

```sql
CREATE USER foundry WITH PASSWORD 'foundry';
CREATE DATABASE foundry OWNER foundry;
```

## Configuration

All settings live in `src/main/resources/application.yml` and can be overridden with environment variables
(see `.env.example`):

| Variable            | Default                                  | Purpose                                      |
|---------------------|------------------------------------------|----------------------------------------------|
| `DB_URL`            | `jdbc:postgresql://localhost:5432/foundry` | JDBC URL                                   |
| `DB_USER` / `DB_PASSWORD` | `foundry` / `foundry`              | Database credentials                         |
| `JWT_SECRET`        | dev-only placeholder                     | HMAC key, **min 32 chars - change it!**      |
| `JWT_EXPIRATION_MS` | `86400000` (24h)                         | Token lifetime                               |
| `CORS_ORIGINS`      | `http://localhost:5173,http://localhost:3000` | Allowed frontend origins (comma-separated) |
| `SEED_DATA`         | `true`                                   | Insert demo data into an empty database      |
| `PORT`              | `8080`                                   | HTTP port                                    |

## Database schema

```
users        id, name, email (unique), password_hash, phone, created_at
items        id, type (LOST|FOUND), title, category, description, location, event_date,
             image (text, base64 data URL), status (OPEN|RESOLVED), owner_id -> users, created_at
messages     id, item_id -> items (ON DELETE CASCADE), from_user_id (nullable), from_name,
             from_contact, body, created_at
saved_items  id, user_id -> users, item_id -> items (both ON DELETE CASCADE), created_at,
             UNIQUE (user_id, item_id)
```

## Endpoints

"Auth" means `Authorization: Bearer <token>` is required (token comes from signup/login).

| Method & path                      | Auth | What it does                                                     |
|------------------------------------|------|------------------------------------------------------------------|
| `POST /api/auth/signup`            | no   | Create account -> `{ token, user }`                              |
| `POST /api/auth/login`             | no   | Log in -> `{ token, user }`                                      |
| `GET  /api/auth/me`                | yes  | Current user                                                     |
| `GET  /api/items`                  | no   | Browse. Query: `q, type, category, includeResolved, sort(newest/oldest/az), page, size` |
| `GET  /api/items/{id}`             | no   | One notice                                                       |
| `GET  /api/items/mine`             | yes  | Your notices, each with `messageCount` (dashboard)               |
| `POST /api/items`                  | yes  | Post a notice                                                    |
| `PUT  /api/items/{id}`             | yes  | Edit (owner only)                                                |
| `PATCH /api/items/{id}/status`     | yes  | `{ "status": "resolved" }` or `"open"` (owner only)              |
| `DELETE /api/items/{id}`           | yes  | Delete (owner only; messages & bookmarks cascade)                |
| `POST /api/items/{id}/messages`    | no   | Send a message / claim - guests allowed                          |
| `GET  /api/items/{id}/messages`    | yes  | Read messages on a notice (owner only)                           |
| `GET  /api/saved`                  | yes  | Your bookmarked notices                                          |
| `PUT  /api/saved/{itemId}`         | yes  | Bookmark (idempotent)                                            |
| `DELETE /api/saved/{itemId}`       | yes  | Remove bookmark                                                  |
| `GET  /api/stats`                  | no   | `{ activeLost, activeFound, resolved }` for the homepage         |

Errors always look like `{ timestamp, status, error, message, fieldErrors? }`.

### Try it

```bash
# log in as the demo user
TOKEN=$(curl -s localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"demo@foundry.app","password":"demo1234"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["token"])')

# browse found keys
curl 'localhost:8080/api/items?type=found&category=Keys'

# post a notice
curl -X POST localhost:8080/api/items -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"type":"lost","title":"Silver bike helmet","category":"Sports Equipment",
       "description":"Left at the riverside bench.","location":"Riverside Park","date":"2026-09-11"}'

# send a claim as a guest (no token)
curl -X POST localhost:8080/api/items/2/messages -H 'Content-Type: application/json' \
  -d '{"fromName":"Jordan Lee","fromContact":"jordan@email.com","text":"The keychain has a scratched star."}'
```

## Connecting the React app

1. Copy `frontend-integration/api.js` to `src/api/client.js` in the React project and set
   `VITE_API_URL=http://localhost:8080/api` in its `.env`.
2. Swap the contexts' `localStorage` calls for these functions:
   - `AuthContext`: `login/signup` -> store `token` with `setToken`, keep `user` in state; on load call `fetchMe()`.
   - `ItemsContext`: `searchItems`, `getItem`, `createItem`, `setItemStatus`, `deleteItem`, `sendMessage`, `getMessages`.
   - `SavedContext`: `listSaved`, `saveItem`, `unsaveItem` (bookmarks now require login and follow the user across devices).
3. Response fields match what the UI already reads (`type`, `title`, `category`, `location`, `date`, `image`,
   `status`, `ownerId`, `ownerName`, `contactEmail`). Two differences: `type`/`status` are still lowercase strings,
   and the browse endpoint returns a page object - use `response.content` for the list.

## Project layout

```
src/main/java/com/foundry/
  FoundryApplication.java
  config/       SecurityConfig (filter chain, CORS, BCrypt), OpenApiConfig, DataSeeder
  security/     JwtService, JwtAuthFilter, AuthUser
  model/        User, Item, Message, SavedItem, ItemType, ItemStatus   (JPA entities)
  repository/   Spring Data interfaces
  dto/          request/response records (what goes over the wire)
  service/      business rules + ownership checks
  controller/   REST endpoints
  exception/    ApiException + GlobalExceptionHandler
```

## Notes for production

- Set a strong `JWT_SECRET` and a real `CORS_ORIGINS`; put the API behind HTTPS.
- Switch `ddl-auto` to `validate` and manage the schema with Flyway or Liquibase.
- Photos are stored as base64 text in PostgreSQL to match the current frontend. At scale, upload to object
  storage (S3 etc.) and store only the URL.
- Notice responses include the poster's email/phone (the printable flyer needs it). If you'd rather keep contact
  details private, drop `contactEmail`/`contactPhone` from `ItemResponse` and rely on the in-app message form.
- Add rate limiting on `/api/auth/*` and `POST /api/items/{id}/messages` (public) to curb abuse.
