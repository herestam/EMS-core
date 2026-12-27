# Book Management

A small Maven project using core Java APIs. It targets Java 21 and uses the JDK's
built-in `HttpServer`; it does not require a web framework.

## Requirements

- JDK 21 or newer
- Apache Maven 3.9 or newer

## Build and test

```sh
mvn clean test
```

## Run

```sh
mvn exec:java
```

The API starts at <http://localhost:8080/api>. Pass a port as the first argument
(`mvn exec:java -Dexec.args=9090`). Stop it with `Ctrl+C`.

## API

All responses use `application/json; charset=UTF-8`. Errors return
`{"error":"..."}` with the matching HTTP status code.

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| GET | `/api/health` | Check SQLite connection | `200 {"status":"ok","database":"connected"}` |
| GET | `/api/books` | List all books | `200` array of books |
| POST | `/api/books` | Create a book | `201` created book |
| GET | `/api/books/{id}` | Get one book | `200` book, `404` if missing |
| PUT | `/api/books/{id}` | Replace a book | `200` updated book, `404` if missing |
| DELETE | `/api/books/{id}` | Delete a book | `200 {"deleted":true}`, `404` if missing |
| GET | `/api/members` | List all members | `200` array of members |
| POST | `/api/members` | Create a member | `201` created member |
| GET | `/api/members/{id}` | Get one member | `200` member, `404` if missing |
| PUT | `/api/members/{id}` | Replace a member | `200` updated member, `404` if missing |
| DELETE | `/api/members/{id}` | Delete a member | `200 {"deleted":true}`, `404` if missing |

Book body (`POST`/`PUT`): `{"title":"Dune","author":"Frank Herbert","publisher":"Chilton","year":1965}`

Member body (`POST`/`PUT`): `{"name":"Ada Lovelace","email":"ada@example.com","phoneNumber":"555-0101"}`

Examples:

```sh
curl -X POST http://localhost:8080/api/books \
  -H 'Content-Type: application/json' \
  -d '{"title":"Dune","author":"Frank Herbert","publisher":"Chilton","year":1965}'

curl -X PUT http://localhost:8080/api/books/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Dune Messiah","author":"Frank Herbert","publisher":"Putnam","year":1969}'

curl -X DELETE http://localhost:8080/api/books/1
```

Status codes: `200` OK, `201` Created, `400` invalid JSON/fields/id, `404` unknown
path or missing resource, `405` unsupported method, `503` database unavailable.

### Adding a resource

1. Create a model, a `BaseRepository<T>` implementation, and a service.
2. Implement `CrudResource<T>` (map HTTP fields to your model and serialize to JSON).
3. Register one line in `Main`:
   `.register("/api/things", new CrudApi<>("/api/things", new ThingResource(thingService)))`

`ApiRouter` matches path prefixes; `CrudApi` handles GET/POST/PUT/DELETE and JSON.

## Database

SQLite is used for the `/api/health` check. Set `DB_URL` (environment variable or
system property) to choose the database file; default is `jdbc:sqlite:bookmanage.db`.
The JDBC driver is the only third-party compile dependency.

## Project layout

- `src/main/java/com/bookmanage/api` — router, generic CRUD adapter, JSON helper, resources
- `src/main/java/com/bookmanage/service` — book and member services
- `src/main/java/com/bookmanage/repository` — repositories and SQLite connection
- `src/main/java/com/bookmanage/model` — Book and Member models
- `src/test/java` — automated tests
- `pom.xml` — Java version, dependencies, and Maven plugins
