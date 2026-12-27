# Morgue backend

A Spring Boot REST API for creating, listing, and updating deceased records.

## Run locally

Install JDK 17. From the project root, run the Gradle wrapper for your platform.

| Action | Windows PowerShell | Linux or macOS |
| --- | --- | --- |
| Start the API | `.\gradlew.bat bootRun` | `./gradlew bootRun` |
| Run tests | `.\gradlew.bat test` | `./gradlew test` |

The default H2 database runs in memory. Records are lost when the application stops.
The API currently has no authentication. Keep it on a trusted development machine and use fictional records.

## Try the API

With the application running, open [the first page of records](http://localhost:8080/api/deceased?page=0&size=10) in a browser.

| Method | Path | Action |
| --- | --- | --- |
| GET | `/api/deceased` | List records with `page` (starting at 0) and `size` |
| POST | `/api/deceased` | Create a record from JSON such as `{"deceasedId":"DEMO-001"}` |
| GET | `/api/deceased/{id}` | Retrieve a record by UUID |
| PATCH | `/api/deceased/{id}` | Update `deceasedId`, `deletionRequested`, or both |

Use the UUID returned in the response's `id` field for `{id}`. The `deceasedId` field is a separate identifier.

For example, send `{"deletionRequested":true}` as JSON in a PATCH request to flag a record for deletion. This leaves `deceasedId` unchanged.
