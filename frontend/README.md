# TaskFlow frontend

A React app for the TaskFlow backend.

## Start the app

1. Start the Spring Boot backend on port `8080`.
2. In this folder, run `npm install`.
3. Run `npm run dev` and open the local URL printed by Vite.

The frontend uses `http://localhost:8080/api` by default. To change that, copy `.env.example` to `.env` and update `VITE_API_BASE_URL`.

Run `npm run build` to check/build the app and `npm test` to run the component tests.

## Code overview

- `src/api.ts` has the Axios setup and backend requests.
- `src/AuthContext.tsx` keeps track of the signed-in user.
- `src/pages` contains the sign-in, project, and task pages.
- Pages load their data with `useEffect` and `useState`. After a change, the page loads the affected data again. There is no query cache.

The backend supports task assignments, but the current task UI intentionally hides assignee controls.
