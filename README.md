# Campus Equipment Lending

Spring Boot REST API for managing campus lending desks (`LendingDeskProfile`) and equipment units (`EquipmentItem`), built across Lab 02 and Lab 03.

- Base package: `edu.sst.campusequipmentlending`
- Main class: `CampusEquipmentLendingApplication`

## Local Setup

1. Create the PostgreSQL database:
```sql
CREATE DATABASE campusequipmentlending;
```

2. Set DB connection env vars (passwords are not stored in `application.properties`):
- `DB_URL` (default: `jdbc:postgresql://localhost:5432/campusequipmentlending`)
- `DB_USERNAME` (default: `devconnect_c`)
- `DB_PASSWORD`

You can also copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` and run with the `local` profile.

3. Run the app and tests:
```bash
DB_PASSWORD=your_password ./mvnw spring-boot:run
DB_PASSWORD=your_password ./mvnw test
```

## Endpoints

### Lending Desk Profiles (`/api/profiles`)
- `POST /api/profiles` - create a desk profile (201, 400, 409)
- `GET /api/profiles?page=0&size=10` - paginated list of profiles sorted by ID ascending (200, 400)
- `GET /api/profiles/{id}` - get profile by ID (200, 400, 404)
- `PUT /api/profiles/{id}` - full update (200, 400, 404, 409)
- `PATCH /api/profiles/{id}` - partial update (200, 400, 404, 409)
- `GET /api/profiles/search?tag=...&page=0&size=10` - paginated case-insensitive tag search (200, 400)

### Equipment Items (`/api/listings`)
- `POST /api/listings` - create an item under an existing `ownerId` (201, 400, 404)
- `GET /api/listings?page=0&size=10` - paginated list of items sorted by ID ascending (200, 400)
- `GET /api/listings/{id}` - get item by ID (200, 400, 404)
- `PUT /api/listings/{id}` - full update (200, 400, 404)
- `PATCH /api/listings/{id}` - partial update (200, 400, 404)
- `GET /api/listings/search?tag=...&page=0&size=10` - paginated case-insensitive tag search (200, 400)
- `GET /api/listings/by-owner/{ownerId}?page=0&size=10` - paginated items for an owner (200, 400, 404)

## Notes on DTOs, Validation, and Errors

- `deskName` / `assetName`: required, nonblank, 2 to 100 chars after trimming.
- `email`: required, valid email, max 254 chars, unique across profiles.
- `equipmentSummary` / `description`: required, nonblank, 5 to 1000 chars after trimming.
- `supportedCategories` / `categories`: required array on create/replace, 0 to 10 tags, each nonblank and 1 to 40 chars after trimming.
- `PATCH`: omitted fields stay as they are (`{}` works as a no-op), `[]` clears tags, and passing `null` explicitly for required fields returns 400.
- Collection routes return `LendingDeskProfilePageResponse` / `EquipmentItemPageResponse` with `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last` (both `first` and `last` are `true` when there are 0 matches).
- `GlobalExceptionHandler` returns `ErrorResponse` (`status`, `message`, `path`, `errors`) for 400, 404, 405, 409, 415, and 500.

## Testing

- Automated tests in `src/test/java/edu/sst/campusequipmentlending/CampusEquipmentLendingLab03Tests.java` cover validation, PATCH behavior, all 5 paginated routes, empty/out-of-range pages, duplicate email, missing IDs, 405/415, and the 500 fallback handler.
- Postman collection: `postman/CampusEquipmentLending_Lab03.postman_collection.json`.
