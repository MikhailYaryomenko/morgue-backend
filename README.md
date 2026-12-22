# Morgue backend

Use Java 17. Run `./gradlew test` (Windows `gradlew.bat test`). Tests create a temporary RSA key and an isolated in-memory database.

## Local startup

Generate a PKCS#8 private key once outside the checkout. Keep it private and reuse it across restarts. In PowerShell with OpenSSL installed, run the following from the project root.

```powershell
$key = Join-Path $HOME "morgue-signing.pem"
if (!(Test-Path $key)) { openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out $key }
$env:MORGUE_JWT_KEY = ([uri]$key).AbsoluteUri
$env:MORGUE_ADMIN_USERNAME = "admin"
$env:MORGUE_ADMIN_PASSWORD = (Get-Credential -UserName admin -Message "Choose the first admin password").GetNetworkCredential().Password
.\gradlew.bat bootRun
```

Set MORGUE_JWT_KEY to a file URI, such as `file:///C:/Users/me/morgue-signing.pem`. Supply a strong password up to 72 UTF-8 bytes. The bootstrap settings create one BCrypt-backed administrator only when the users table is empty. The default H2 database is in memory, so each new process starts empty. With persistent storage, remove the bootstrap credentials after first startup. There is no public registration.

## API

Send a JSON POST to `http://localhost:8080/api/auth/login` with fields `username` and `password`. Use the returned `accessToken` in the `Authorization: Bearer <accessToken>` header on requests to `/api/deceased` and its subpaths. Both ADMIN and EMPLOYEE have access to all existing record operations.

Tokens expire after 15 minutes. Sign in again to renew. Account changes do not revoke issued tokens immediately. Use HTTPS outside local development, restrict key access, and configure persistent storage and login rate limits before deployment.
