# Demo Coding Agent UI (with React Router)

React + Vite + Tailwind CSS v4 + React Router frontend for `CodingAgentController` (`/api/v1/agent/code`).

## Features
- Client-side routing (`/` and `/tasks/:taskId`) synced with browser history and deep links.
- Dev server proxy to `http://localhost:8080` for `/api` routes.

## Quick Start
1. Start your Spring Boot backend on `http://localhost:8080`.
2. Install dependencies and start the Vite dev server:
   ```bash
   npm install
   npm run dev
   ```
3. Open `http://localhost:5173` (or `http://localhost:8080` after running `mvn clean package`).
