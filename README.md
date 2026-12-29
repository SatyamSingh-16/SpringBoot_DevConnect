# Campus Equipment Lending (Lab 02 & Lab 03)

Spring Boot REST API for managing campus lending desks (`LendingDeskProfile`) and equipment units (`EquipmentItem`), extended in Lab 03 with Jakarta Bean Validation, database pagination, custom domain exceptions, and centralized `@RestControllerAdvice` error handling.

- **Base Package:** `edu.sst.campusequipmentlending`
- **Entry Point:** `CampusEquipmentLendingApplication`

## Setup & Database Instructions

1. Create PostgreSQL database `campusequipmentlending`:
```sql
CREATE DATABASE campusequipmentlending;
```
2. Configure connection settings via environment variables (no passwords committed):
   - `DB_URL` (default: `jdbc:postgresql://localhost:5432/campusequipmentlending`)
   - `DB_USERNAME` (default: `devconnect_c`)
   - `DB_PASSWORD` (default: empty)
   Or copy [`src/main/resources/application-local.properties.example`](src/main/resources/application-local.properties.example) to `src/main/resources/application-local.properties`.

3. Run the application and tests:
```bash
DB_PASSWORD=your_password ./mvnw spring-boot:run
DB_PASSWORD=your_password ./mvnw test
```

## Endpoints

### Lending Desk Profiles (`/api/profiles`)
- `POST /api/profiles` — Create profile (`201`, `400`, `409`)
- `GET /api/profiles?page=0&size=10` — Paginated list sorted by `id` ascending (`200`, `400`)
- `GET /api/profiles/{id}` — Retrieve by positive ID (`200`, `400`, `404`)
- `PUT /api/profiles/{id}` — Full replacement (`200`, `400`, `404`, `409`)
- `PATCH /api/profiles/{id}` — Partial update (`200`, `400`, `404`, `409`)
- `GET /api/profiles/search?tag=...&page=0&size=10` — Paginated distinct case-insensitive tag search (`200`, `400`)

### Equipment Items (`/api/listings`)
- `POST /api/listings` — Create listing (`201`, `400`, `404`)
- `GET /api/listings?page=0&size=10` — Paginated list sorted by `id` ascending (`200`, `400`)
- `GET /api/listings/{id}` — Retrieve by positive ID (`200`, `400`, `404`)
- `PUT /api/listings/{id}` — Full replacement (`200`, `400`, `404`)
- `PATCH /api/listings/{id}` — Partial update (`200`, `400`, `404`)
- `GET /api/listings/search?tag=...&page=0&size=10` — Paginated distinct case-insensitive tag search (`200`, `400`)
- `GET /api/listings/by-owner/{ownerId}?page=0&size=10` — Paginated listings for owner (`200`, `400`, `404`)

## Validation, Pagination & Error Handling

- **Validation (`@Valid` & `@Validated`)**:
  - `deskName` / `assetName`: required, nonblank, 2–100 chars after trimming.
  - `email`: required, valid email format, at most 254 chars.
  - `equipmentSummary` / `description`: required, nonblank, 5–1000 chars after trimming.
  - `supportedCategories` / `categories`: required array, 0–10 tags, each nonblank and 1–40 chars after trimming.
  - `ownerId`, `id`, and path IDs: positive integers (`> 0`).
  - `page` (`>= 0`, default `0`), `size` (`1..100`, default `10`), `tag` (required, nonblank, 1–40 chars after trimming).
  - `PATCH`: omitted fields stay unchanged (`{}` is a valid no-op), `[]` clears tags, and explicit `null` for required fields is rejected with HTTP 400.
- **Pagination DTOs** (`LendingDeskProfilePageResponse`, `EquipmentItemPageResponse`):
  - Fields: `content`, `page`, `size`, `totalElements`, `totalPages` (`0` when empty), `first`, `last` (both `true` when `totalElements == 0`).
- **Centralized Error Handling (`GlobalExceptionHandler`)**:
  - Returns `ErrorResponse` (`status`, `message`, `path`, `errors`) for `400`, `404`, `405`, `409`, `415`, and `500` (`Internal server error` with empty `errors`).

## Verification & Postman Collection

- Verified via [`CampusEquipmentLendingLab03Tests.java`](src/test/java/edu/sst/campusequipmentlending/CampusEquipmentLendingLab03Tests.java) (validation, PATCH semantics, all 5 paginated routes, out-of-range/empty pages, 400/404/405/409/415, and simulated 500 `catchAll`) and live server requests against PostgreSQL.
- Postman collection: [`postman/CampusEquipmentLending_Lab03.postman_collection.json`](postman/CampusEquipmentLending_Lab03.postman_collection.json).
