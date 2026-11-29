# StandUp Track

A daily stand-up tracker for small teams. Members submit what they did, what's next, and their hours;
team leads and owners review reports, leave feedback, and follow team activity. One Ktor API serves an
Android app and a web dashboard.

| Web | Android |
|---|---|
| ![Reports](docs/screenshots/su-web-reports.jpg) | ![Owner dashboard](docs/screenshots/m-su-dashboard.jpg) |

*All names and data in the screenshots are demo seed data.*

## Problem

Stand-ups held in chat threads get lost: nobody can see who reported today, what is blocked, or how a
team is trending over weeks. StandUp Track keeps every report in one place, with roles that decide who
can see and manage what.

## Features

- **Accounts and organizations:** register an organization, log in with JWT, reset a password with an OTP.
- **Roles:** `OWNER`, `TEAM_LEAD`, `TEAM_MEMBER`. Owners manage users, roles, and team leads; leads see their team.
- **Daily reports:** did / next / hours, work location and type; edit and delete; filter by date and user.
- **Feedback:** comment threads on each report.
- **Activity and analytics:** activity feed, today's completion, team performance, trends.
- **Support:** in-app message to the organization owner.
- **Localization:** English and Arabic (RTL) on Android; API error messages in both languages.
- **Dark mode** on Android.

## Architecture

```
android/  (Kotlin)  ─┐
                     ├─ REST/JSON + JWT ─▶  backend/ (Ktor 3) ─▶ PostgreSQL
web/      (JS)      ─┘
```

- **backend/** is organized by feature (`auth`, `user`, `report`, `activity`, `analytics`, `profile`,
  `support`, `notification`), each split into routes → service → repository. Tables are created on startup
  with Exposed.
- **android/** follows MVVM: Fragments + ViewModels, a repository layer over Retrofit, and Hilt for DI.
- **web/** is a dependency-free multi-page site: one HTML, CSS, and JS file per page, sharing `js/api.js`.

## Tech stack

| Part | Stack |
|---|---|
| Backend | Kotlin, Ktor 3 (Netty, Auth JWT, CORS, StatusPages, CallLogging), Exposed, HikariCP, PostgreSQL, BCrypt, Jackson |
| Android | Kotlin, MVVM, Hilt, Retrofit + OkHttp, Coroutines, LiveData, Navigation Component, DataStore |
| Web | HTML, CSS, vanilla JavaScript (Fetch API) |
| Tests | ktor-server-test-host with in-memory H2 |

## Run locally

Requirements: JDK 21, PostgreSQL, Android Studio (for the app).

### 1. Backend

```bash
createdb standuptrack
cd backend
cp .env.example .env      # edit values, then export them:
set -a; source .env; set +a
./gradlew run             # http://localhost:8080  (GET /health)
```

`./gradlew test` runs without PostgreSQL.

### 2. Web

Serve the `web/` folder with any static server and open `index.html`:

```bash
cd web && python3 -m http.server 5500
```

The API base defaults to `http://127.0.0.1:8080/api`.

### 3. Android

```bash
cd android
cp local.properties.example local.properties   # set BASE_URL, e.g. http://10.0.2.2:8080/api/ for the emulator
./gradlew assembleDebug
```

## More screenshots

| | |
|---|---|
| ![Login](docs/screenshots/su-web-login.jpg) | ![Submit report](docs/screenshots/su-web-submit-report.jpg) |
| ![Users](docs/screenshots/su-web-users.jpg) | ![Android reports](docs/screenshots/m-su-reports.jpg) |

## Known limitations

- Email delivery is a stub: `EmailService` writes messages (including reset tokens) to the log instead of
  sending them. Don't deploy it as is.
- Push notifications are wired in the Android code but need your own Firebase project (`google-services.json`).

## Author

Rama Alsheikha
