# Astronaut Daily Schedule Organizer

Console-based Java application + simple static web frontend (served by an embedded HTTP API).
Implements required design patterns: Singleton (ScheduleManager), Factory (TaskFactory), Observer (TaskObserver).
Persists tasks to `data/tasks.json`.

## Build & Run (requires Java 17+, Maven)

### Build
```
mvn package
```
This will create a runnable shaded JAR in `target/astronaut-scheduler-1.0.0.jar`.

### Run (console + API)
```
java -jar target/astronaut-scheduler-1.0.0.jar
```
The application runs a console menu and also starts a lightweight HTTP server on port **8000**.
Open `frontend/index.html` in a browser (or point the browser to `http://localhost:8000/static/index.html`).

### Project structure
- `src/main/java` - Java source
- `src/test/java` - Unit tests (JUnit 5)
- `frontend/` - Static frontend (index.html, script.js, style.css)
- `data/tasks.json` - persisted tasks (created at runtime)
- `README.md`, `pom.xml`

### API Endpoints (simple)
- `GET /api/tasks` - list tasks
- `POST /api/tasks` - add task (JSON)
- `PUT /api/tasks/{id}` - edit task (JSON)
- `DELETE /api/tasks/{id}` - remove task
- `POST /api/tasks/{id}/complete` - mark completed

Time format: `HH:mm` (24-hour). Priority: `HIGH`, `MEDIUM`, `LOW`.

## Design Notes
- SOLID principles applied; small classes, dependency inversion via interfaces for observers.
- Logging via SLF4J + Logback (`logback.xml` included).
- Tasks are validated for overlap; observers are notified on conflicts/updates.

## Tests
Run unit tests with:
```
mvn test
```