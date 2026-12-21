# Volunteer Shift Hub

Spring Boot Lab 02. Organizers maintain profiles and publish volunteer shifts with meeting details and cause tags.

## Run

Requires JDK 21 or newer and Maven 3.9 or newer.

```sh
mvn clean package
java -jar target/volunteershifthub-0.0.1-SNAPSHOT.jar
```

The API runs at `http://localhost:8080`. The default relational database is H2, stored under `data/volunex`. Records survive application restarts. Hibernate creates and updates the schema. Stop the application before opening the database from another process.

Optional environment variables are `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. The default URL is `jdbc:h2:file:./data/volunex;WRITE_DELAY=0`, with user `sa` and an empty password. Database files are ignored by Git.

## Requests

| Method | Path | Purpose |
| --- | --- | --- |
| POST | /api/profiles | Create a profile |
| GET | /api/profiles | List profiles |
| GET | /api/profiles/{id} | Retrieve a profile |
| PUT | /api/profiles/{id} | Replace a profile |
| PATCH | /api/profiles/{id} | Update supplied profile fields |
| GET | /api/profiles/search?tag=environment | Search profiles |
| POST | /api/listings | Create a shift |
| GET | /api/listings | List shifts |
| GET | /api/listings/{id} | Retrieve a shift |
| PUT | /api/listings/{id} | Replace a shift |
| PATCH | /api/listings/{id} | Update supplied shift fields |
| GET | /api/listings/search?tag=cleanup | Search shifts |
| GET | /api/listings/by-owner/{ownerId} | List an organizer's shifts |

Create a profile with this JSON body:

```json
{"name":"River Cleanup Collective","email":"river-team@example.test","mission":"Organizes riverside cleanups","tags":["environment"]}
```

Use its returned ID when creating a listing:

```json
{"title":"Riverside sorting shift","description":"Saturday 09:00 at the east entrance","tags":["cleanup"],"ownerId":1}
```

A profile patch can contain just `{"mission":"Weekly cleanup events"}`. A listing patch can contain just `{"title":"Morning sorting shift"}`.

## DTO and update decisions

Each resource has separate create, replace, patch, and response records in the DTO package. Responses contain the editable fields plus a generated `id`. Listings expose `ownerId`. Controllers return DTOs, and services map them to JPA entities.

Create and PUT require every editable field. PATCH preserves omitted fields and fields explicitly supplied as null. Empty text and empty tag sets are invalid. Tags are stored as sets and matched as complete strings without regard to case. Contact emails are trimmed, lowercased, and checked case-insensitively for uniqueness. The database also enforces uniqueness. Updates preserve generated IDs. Every listing owner is checked before saving, and owner lookups distinguish a missing organizer from an organizer with no listings.

Creates return 201. Reads and updates return 200. Invalid input returns 400, missing records and owners return 404, and duplicate emails return 409. Lists with no matches return an empty array.

## Verification

Import `postman/volunex.postman_collection.json` into Postman and run it in order against a fresh database. It sets `profileId` and `listingId` from create responses. Each request asserts its expected status. The collection also includes invalid input, missing records, unknown owners, empty searches, and duplicate email requests.

The automated request checklist builds sample records, exercises every endpoint, checks response fields and update preservation, and covers mixed-case and partial-tag searches, empty results, invalid payloads, duplicate emails, missing records, and existing and unknown owners. It restarts the application to verify persistence. It uses an isolated temporary database and port 18080.

```sh
mvn package
python scripts/verify.py
```

The verification script uses `JAVA_HOME` when set, otherwise Java from `PATH`.

Verified locally with JDK 24.0.1. The Maven build and all 55 HTTP checks passed, including persistence after restart.
