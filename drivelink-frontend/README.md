# drivelink-frontend

React + TypeScript + Vite frontend for DriveLink.

## Stack

- React, TypeScript, Vite
- Tailwind CSS, shadcn/ui
- React Query
- React Router
- Vitest, React Testing Library, MSW
- Playwright

## Develop

```bash
npm install
npm run dev
```

Runs on http://localhost:5173 and proxies `/api` to the backend on http://localhost:8080 (see `vite.config.ts`).

## Test

```bash
npm test            # Vitest + React Testing Library, mocked via MSW
npm run test:e2e    # Playwright
```

## Build

```bash
npm run build
```
