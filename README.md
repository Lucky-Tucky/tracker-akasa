# tracker-akasa

## Backend JWT signing key

The backend requires `JWT_SECRET` at startup. Set it to a Base64-encoded random value of at least 32 bytes; do not reuse the previously committed key or commit the new value.

## Run with development sample data

The `dev` profile seeds a demo user, a sample project, and three tasks. Seed data is not loaded unless this profile is explicitly enabled.

PowerShell:

```powershell
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:SPRING_PROFILES_ACTIVE = "dev"
cd backend
mvn spring-boot:run
```

macOS/Linux:

```sh
export JWT_SECRET="$(openssl rand -base64 32 | tr -d '\n')"
export SPRING_PROFILES_ACTIVE=dev
cd backend
mvn spring-boot:run
```

Sample login:

- **Email:** `demo@taskflow.local`
- **Password:** `TaskFlowDemo!23`

Use the same JWT secret for each instance that needs to verify the same tokens. Do not use the documented demo password outside local development.
