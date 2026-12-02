# EV charging scheduler

Web app for EV owners for scheduling optimal (energy mix based) charging times.

**Live deployment:** https://ev.kacpersatora.tech  
Self-hosted with Docker Compose (`docker-compose.prod.yml`) on a Linux server behind Cloudflare, connected to Neon PostgreSQL.

- **Frontend** (`frontend/`): TypeScript, React, Vite, Tailwind CSS, Recharts, Vitest
- **Backend** (`backend/`): Java 21, Spring Boot, Spring Data JPA, JUnit 5, Mockito
- **Database**: PostgreSQL (Neon in production, Docker locally)

## Running Locally

Docker is required to run the app locally. Clone the repository and run:

```bash
docker compose up --build
```

Open **http://localhost:3000** once the containers start. Five example chargers are added automatically if the database is empty.

To stop:
```bash
docker compose down
```

## Design Decisions

- **UTC time everywhere**: The UK Carbon Intensity API uses UTC, so the database, backend, and UI all stick to UTC to avoid timezone issues around midnight.
- **Incomplete API data**: The external forecast only covers ~2 days ahead, so the 3rd day usually has missing slots. Averages are calculated from whatever slots are available, and the charging window check skips ranges with missing 30-minute slots.
- **Booking conflicts**: Overlapping bookings for the same charger are checked in SQL (`startTime < newEnd AND endTime > newStart`) and return `409 Conflict`, while other chargers can still be booked at the same time.
- **Nginx `/api` proxy**: Nginx serves the frontend and forwards `/api/*` to the backend inside Docker, keeping the backend private on a single port without CORS config.

## Testing

Tests focus on core business rules (energy mix averages, windows crossing midnight, past-date and overlap validation) and main UI behavior (booking form submission and 7-day calendar display) instead of framework boilerplate:
- Backend: `cd backend && ./mvnw test`
- Frontend: `cd frontend && npm test`

## Extras

- Light and dark mode
- Responsive layout
- `.ics` calendar download for bookings
- Daily fuel mix bar chart
- Button to copy the best charging window directly into the booking form
