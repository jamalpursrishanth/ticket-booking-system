# Local verification

Java 17, Spring Boot 3.3.5 and H2. Maven verify packaged the executable JAR. Seven tests passed with zero failures, errors or skips. Maven used cached dependencies and a process-local resolver lock.

- 50 reservations for 20 tickets, with exactly 20 accepted and 30 declined
- Eight simultaneous cancellations restore stock once
- Separate account ownership with case-sensitive email
- Confirmation rejected for a cancelled event
- Public listing, pagination validation and protected endpoints
- Registration, duplicate handling, login, customer permissions and invalid booking
- Allowed and disallowed cross-origin preflight requests

Node 24.11.1. Offline npm ci completed from cache. All four Node tests passed with mocked HTTP responses. Vite 5.4.21 built 42 modules with a sample HTTPS origin. The simulated Vercel build failed as intended when the API address was omitted.

No live PostgreSQL, Docker, GitHub Actions, Vercel or end-to-end browser verification was performed. See DEPLOY.md for rollout checks.
