# StandUp Track — Backend

Ktor 3 REST API for StandUp Track. See the [root README](../README.md) for the full overview.

```bash
./gradlew run          # start on :8080 (needs PostgreSQL, see below)
./gradlew test         # tests use in-memory H2, no database needed
./gradlew buildFatJar  # build/libs/standuptrackbackend-all.jar
```

Configuration lives in `src/main/resources/application.conf`. Every value can be overridden with an
environment variable; see [`.env.example`](.env.example). Always set `JWT_SECRET` and the `DB_*` values
outside local development.
