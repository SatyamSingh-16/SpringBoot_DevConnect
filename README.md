# Campus Equipment Lending (Lab 02)

Spring Boot REST API for managing campus lending desks (`LendingDeskProfile`) and individual equipment units (`EquipmentItem`).

- **Base Package:** `edu.sst.campusequipmentlending`
- **Entry Point:** `CampusEquipmentLendingApplication`

## Setup & Database Instructions

1. Create a PostgreSQL database `campusequipmentlending`:
```sql
CREATE DATABASE campusequipmentlending;
```
2. Configure connection settings via environment variables (no credentials are committed):
   - `DB_URL` (default: `jdbc:postgresql://localhost:5432/campusequipmentlending`)
   - `DB_USERNAME` (default: `devconnect_c`)
   - `DB_PASSWORD` (default: empty)
   Or copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties`.

3. Run the application and tests:
```bash
DB_PASSWORD=your_password ./mvnw spring-boot:run
DB_PASSWORD=your_password ./mvnw test
```

## Endpoints

### Lending Desk Profiles (`/api/profiles`)
- `POST /api/profiles` — Create profile (`201`, `400`, `409` on duplicate email)
- `GET /api/profiles` — List all profiles (`200`)
- `GET /api/profiles/{id}` — Get profile by ID (`200`, `404`)
- `PUT /api/profiles/{id}` — Full replacement (`200`, `400`, `404`, `409`)
- `PATCH /api/profiles/{id}` — Partial update (`200`, `400`, `404`, `409`)
- `GET /api/profiles/search?tag=...` — Case-insensitive tag search (`200`, `400`)

### Equipment Items (`/api/listings`)
- `POST /api/listings` — Create listing under an existing `ownerId` (`201`, `400`, `404`)
- `GET /api/listings` — List all listings (`200`)
- `GET /api/listings/{id}` — Get listing by ID (`200`, `404`)
- `PUT /api/listings/{id}` — Full replacement (`200`, `400`, `404`)
- `PATCH /api/listings/{id}` — Partial update (`200`, `400`, `404`)
- `GET /api/listings/search?tag=...` — Case-insensitive tag search (`200`, `400`)
- `GET /api/listings/by-owner/{ownerId}` — List items owned by desk (`200`, `404` if owner missing)

## DTO Decisions & PATCH Rules

- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs are used for both modules so JPA entities stay inside the persistence and service layers.
- `id`, `createdAt`, and `updatedAt` are server-managed and preserved across updates.
- `EquipmentItemResponse` returns `ownerId` and `ownerDeskName` instead of a nested entity graph.
- **PATCH handling:**
  - Omitted fields remain unchanged (`{}` is a valid no-op).
  - Explicit `null` for required fields (`deskName`, `email`, `equipmentSummary`, `supportedCategories`, `assetName`, `description`, `categories`, `ownerId`) returns `400 Bad Request`.
  - Passing `[]` for `supportedCategories` or `categories` clears the tag list.

## Sample Requests

Create profile:
```json
{
  "deskName": "Media Lab Lending Desk",
  "email": "media-desk@example.test",
  "equipmentSummary": "Camera and audio equipment",
  "supportedCategories": ["media"]
}
```

Create listing:
```json
{
  "assetName": "Camera CAM-014",
  "description": "Mirrorless camera kit with battery and bag",
  "categories": ["camera"],
  "ownerId": 1
}
```

## Verification & Postman Collection

- Verified via `CampusEquipmentLendingLab02Tests` and live HTTP calls against PostgreSQL (including persistence across application restart).
- Postman collection: [`postman/CampusEquipmentLending_Lab02.postman_collection.json`](postman/CampusEquipmentLending_Lab02.postman_collection.json).
