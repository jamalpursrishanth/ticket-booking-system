# Release guide

## Verify before merging

Use Java 17 and Maven at the repository root. Run `mvn clean verify`.
Under frontend, use Node 22 or 24 and run `npm ci`, `npm test` and `npm run build`.
The Java tests use an isolated H2 database. Repeat the booking flow against staging PostgreSQL before releasing.

Copy this source tree, including .github, onto a new branch of the intended repository. Review the diff against the current branch before opening a pull request. Require both Verify jobs before merging. The CI frontend address is a placeholder to test bundling only. Keep .env, credentials, generated builds, archives and .git out of uploads. Rotate any real credentials from the original archive before going live.

## API and database

Use a persistent Docker service for the Java API with a PostgreSQL database. Build the root Dockerfile, keep at least one instance running for hold expiry, and expose the assigned PORT (default 8080) through HTTPS. Set these runtime environment variables privately.

- DB_URL uses a JDBC URL such as jdbc:postgresql://HOST:5432/ticketing?sslmode=require. Use the TLS settings supplied by your database host.
- DB_USER and DB_PASSWORD belong to that database.
- Generate JWT_SECRET once with `openssl rand -base64 48`. Store it securely and use the same value across replicas. Changing it invalidates active sessions.
- Set CORS_ALLOWED_ORIGINS to the exact frontend origins, comma-separated without trailing slashes. Include the preview origin on staging.

Back up an existing database before startup. Hibernate currently updates the schema automatically. Review changes against a staging copy first. Check GET /actuator/health for UP before connecting the frontend. New accounts are customers. Use a trusted database administrator to assign an initial ADMIN account if needed.

## Vercel

Import the GitHub repository and set Root Directory to frontend. Use the Vite preset. Keep the included vercel.json settings. Set VITE_API_URL to the public HTTPS API origin only, without /api or /api/v1, separately for Preview and Production. Never put database credentials or JWT_SECRET in Vercel frontend variables. Rebuild after changing the origin.

Verify a preview against staging. Refresh /login and a real /events/ID route directly, register a test user, reserve, confirm and cancel. Verify the restored count in a second session. Check that customer accounts cannot create events. Inspect browser network requests for CORS failures. Promote only after both CI jobs and preview checks pass. Retain the previous deployment and compatible API version for rollback. Reverting a deployment does not revert database changes.
