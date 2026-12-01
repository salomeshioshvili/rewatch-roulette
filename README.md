# Rewatch Roulette

A Spring Boot REST API that remembers the movies you loved and tells you which ones you've neglected. Log movies with a rating and a mood, then ask for a random favorite you haven't seen in over a year. It also includes a cinema seat-map web page.

A movie counts as **overdue** when its rating is 8 or higher and it was last watched more than a year ago.

## Tech

Java 21, Spring Boot, Spring Web, Validation, Maven. Data is stored in memory and resets on every restart.

## Run it

In IntelliJ, open `RewatchApplication.java` and click the green ▶.
Or from a terminal:

```bash
./mvnw spring-boot:run
```

Then open http://localhost:8081/ for the web page.

## Endpoints

| Method | Path | What it does |
|--------|------|--------------|
| GET | `/api/movies` | List all movies |
| POST | `/api/movies` | Add a movie (title, rating 1-10, mood, lastWatched) |
| GET | `/api/movies/{id}` | Get one movie (404 if missing) |
| PUT | `/api/movies/{id}/rewatched` | Set lastWatched to today |
| DELETE | `/api/movies/{id}` | Remove a movie |
| GET | `/api/rewatch/overdue` | Favorites not watched in over a year, with days since watched |
| GET | `/api/rewatch?mood=nostalgic` | Random overdue favorite, optionally filtered by mood (404 if none) |

## Try it with curl

```bash
curl http://localhost:8081/api/rewatch/overdue
curl "http://localhost:8081/api/rewatch?mood=nostalgic"
curl -X POST http://localhost:8081/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"Up","rating":9,"mood":"sad","lastWatched":"2023-01-10"}'
curl -X PUT http://localhost:8081/api/movies/1/rewatched
curl -X DELETE http://localhost:8081/api/movies/6
```

## Calling the API from Java

`RewatchApplication` contains a `CommandLineRunner` that uses Spring's `RestClient` to call `/api/rewatch/overdue` and `/api/rewatch?mood=nostalgic` on startup and print the results.

## Demo flow

1. Open the web page and look at the white seats (overdue favorites).
2. Pick a mood and press **Book tonight's movie**.
3. Click a seat and press **Mark as rewatched**. The seat turns grey.