# StandUp Track Professional Web

Run with VS Code Live Server and keep the Ktor backend running on `http://127.0.0.1:8080`.

Start from `index.html`.

Each page has its own HTML, CSS, and JS file. The browser talks to the same backend API only; it does not connect directly to PostgreSQL.

Note: report replies and added-by labels are displayed when the backend returns those fields/endpoints. If the reply endpoint is missing, replies are saved locally in the browser as a temporary fallback.
