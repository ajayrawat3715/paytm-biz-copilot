# Paytm Growth Partner

Build the AI business partner for every Paytm merchant.

Build scalable AI-led solutions that help Paytm merchants grow their business, manage operations, and serve customers better. Think beyond payments, identify opportunities where AI can become a trusted business copilot for millions of merchants.

Example - How might we build an AI copilot that helps a Paytm merchant increase sales by understanding their business, identifying growth opportunities, and recommending or executing the right actions?

This project was built with [Lovable](https://lovable.dev).

## Build with Lovable

Continue developing this project in the [Lovable editor](https://lovable.dev/projects/40dbe2f7-931f-45f4-826d-2e4be46bad8a).

- **Ship faster**: describe what you want to build and Lovable handles the code.
- **Stay in sync**: every change made in Lovable is committed straight to this repository.
- **Full ownership**: this code is yours. Push to `main` on GitHub and your changes sync back into Lovable, ready for your next prompt.

## Development

Prefer working locally? You need Node.js and npm — [install with nvm](https://github.com/nvm-sh/nvm#installing-and-updating).

```sh
git clone <this-repository-url>
cd <repository-name>
npm i
npm run dev
```

## Spring Boot Backend

A Spring Boot 4 (Java 21+, Maven, Spring Data JPA, H2) backend lives in `backend/`.

### Run the Backend
```sh
cd backend
mvn spring-boot:run
```
The API listens on `http://localhost:8080` by default (set `VITE_API_BASE_URL=http://localhost:8080` in `.env` or use `localhost` dev mode to connect the frontend automatically).

### Run Backend Tests
```sh
cd backend
mvn test
```

### Key REST Endpoints
- `GET /api/health` — Health check
- `GET /api/dashboard` — Full hydrated merchant dashboard, customers, inventory, udhaar ledger, campaigns, and computed totals
- `POST /api/state/reset` — Reset demo data to initial seed state
- `GET /api/udhar` / `POST /api/udhar` — List or create udhaar credit entries
- `POST /api/udhar/{id}/repayments` — Record partial/full repayments (`cash`, `paytm_qr`, `upi`)
- `POST /api/voice-transactions` — Apply voice-logged credit or payment transactions
- `GET /api/customers` / `POST /api/customers/{id}/remind` / `POST /api/customers/remind-overdue` — Customer list and reminders
- `GET /api/inventory` / `POST /api/inventory/{id}/restock` — Inventory catalog and restocking
- `GET /api/campaigns` / `POST /api/campaigns/{id}/launch` / `POST /api/autopilot/approve` — Growth campaigns and Bharat Autopilot
- `POST /api/copilot/chat` — Bilingual English/Hindi copilot chat (uses `GEMINI_API_KEY` if configured, with live DB-grounded fallback)
