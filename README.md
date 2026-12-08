# Orinea Tovhakale Portfolio API

Spring Boot backend for the portfolio.

## Requirements

- JDK 21 or newer
- Maven 3.6.3 or newer

## Run locally

```sh
mvn spring-boot:run
```

The application starts on `http://localhost:8080`. Its health endpoint is
available at `http://localhost:8080/actuator/health`.

The public profile API is available at `http://localhost:8080/api/profile` and
returns the portfolio owner's name, title, tagline, and biography as JSON.

The public projects API is available at `http://localhost:8080/api/projects`
and returns the portfolio projects as a JSON array.

The public About API is available at `http://localhost:8080/api/about` and
returns education, experience, and technology details.

Visitors can submit a message with `POST http://localhost:8080/api/contact`.
The JSON body must include a name, valid email address, and a message between
10 and 5,000 characters. Submissions are stored in MySQL.

To run the application, create a MySQL database named `portfolio` and a user
with permission to access it. Copy `.env.example` to `.env` and set your local
database credentials there. Spring Boot loads `.env` automatically;
`.env` is ignored by Git and must never be committed. The tests use an
in-memory H2 database.

Contact submissions send a notification to `CONTACT_NOTIFICATION_RECIPIENT`
and a confirmation to the visitor using Gmail SMTP locally. Enable 2-Step
Verification on the Gmail account in `MAIL_USERNAME`, create a Google App
Password, and set it as `MAIL_PASSWORD` in `.env` (remove spaces from the
generated password). Do not use your regular Gmail password or commit these
credentials.

## Frontend

The Angular application is in `frontend/`. Start the Spring Boot API, then run
the frontend in a separate terminal:

```sh
cd frontend
npm install
npm start
```

Angular serves the portfolio at `http://localhost:4200` and proxies `/api`
requests to the backend. Set `FRONTEND_ORIGIN` if the deployed frontend uses a
different origin. See `frontend/README.md` for build and test commands.

## Deploy a free demo

The repository includes a Render Blueprint and a Vercel rewrite configuration:

1. In Vercel, import the repository, set the Root Directory to `frontend`, and
   deploy the Angular app. The included `vercel.json` forwards `/api/*` to
   `https://orinea-portfolio-api.onrender.com`. The API-dependent parts will
   start working after the backend is deployed.
2. In Render, create or sync a Blueprint from the `production` branch of this
   repository and select
   `render.yaml`. The Blueprint creates a free web service and PostgreSQL
   database and links its internal PostgreSQL connection string as
   `DATABASE_URL`. Enter the Vercel site origin as `FRONTEND_ORIGIN`. If you
   created the web service manually, add `DATABASE_URL` using the internal
   connection string from the database's Render Connect page.
3. Configure `RESEND_API_KEY`, `CONTACT_SENDER_EMAIL`, and
   `CONTACT_NOTIFICATION_RECIPIENT` in Render. The sender address must belong
   to a domain verified with Resend. Do not use Gmail SMTP on Render's free
   service; outbound SMTP is blocked.
4. If Render assigns a different service URL, update the API rewrite in
   `frontend/vercel.json` and redeploy Vercel. The API health check is
   `/actuator/health` on Render.

Free Render web services sleep after 15 idle minutes, and free PostgreSQL
databases expire after 30 days without backups. This setup is for a demo, not
durable production data; upgrade the database before storing real contact
submissions long-term.

The Render profile uses PostgreSQL and its own Flyway migration. The default
local profile continues to use MySQL and Gmail SMTP. The Render profile sends
email using Resend's HTTPS API because free Render services block SMTP. Keep
credentials in the Render dashboard; never add them to this repository.

## Run tests

```sh
mvn test
```
