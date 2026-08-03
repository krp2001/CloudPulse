# CloudPulse Frontend

React + TypeScript + Vite dashboard for the CloudPulse backend.

## Prerequisites

- Node.js 20.19+ (or 22.12+)
- The backend running on `http://localhost:8080` (`cd ../backend && ./mvnw spring-boot:run`)

## Run locally

```bash
cd frontend
npm install
npm run dev
```

The dev server runs at `http://localhost:5173` and proxies any `/api/*`
request to `http://localhost:8080` (see `vite.config.ts`), so no CORS
configuration is needed on the backend.

## Build

```bash
npm run build
```

## Project structure

```
src/
  api/          typed fetch client + one module per backend resource
  components/   presentational/data-fetching React components
  types/        TypeScript types mirroring backend model classes/DTOs
  App.tsx       page composition
```

## Current scope


The dashboard shows the service list (`GET /api/services`) with status summary cards, colored status badges, and loading/error/empty states. Full service management is implemented in the UI: register, edit, and delete services (delete is blocked with a clear message when a service has monitoring history). Alerts are wired up in `src/api/` but not yet surfaced in the UI.
