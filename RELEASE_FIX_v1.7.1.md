# Personal Life OS v1.7.1 — Critical hotfix

- Removed fabricated financial totals and sample data from new databases; existing database records are intentionally retained.
- Real Solar Hijri dates, monthly financial filtering, and task calendar dates.
- Vault uses Android device credentials and Android Keystore AES-GCM; legacy vault title/content encrypted on the Room 9 → 10 migration. Device credentials required to open the vault.
- Removed destructive migration fallback. Existing transactions are not discarded to remove duplicate idempotency keys.
- Goals, category budgets, recurring expenses and SMS processing switch are now persisted locally.
- SMS processing defaults to off until explicitly enabled; multipart messages are combined.
- Removed weak default backup password; encrypted backup format is versioned. JSON export is still partial, not a full restore solution.
- Release requires the original signing key; CI debug APKs are not update-compatible release artifacts.

**Important:** Save a backup before updating. For Android upgrades use the exact certificate/key that signed the installed APK. Existing sample records or previously misdated transactions cannot be safely distinguished from real records by this update and are NOT automatically deleted or rewritten. Vault notes are device-key encrypted; uninstalling the app or losing the device key makes them unrecoverable.


## Release prerequisites (repository Actions secrets)

Add the original APK signing keystore and its credentials in the repository's Actions secrets (do not commit keys or passwords):

- RELEASE_KEYSTORE_BASE64
- RELEASE_KEYSTORE_PASSWORD
- RELEASE_KEY_ALIAS
- RELEASE_KEY_PASSWORD
- RELEASE_CERT_SHA256 (certificate fingerprint of the installed previous APK, verified independently)

CI checks the fingerprint before publishing. Without these values the release job deliberately stops, but the CI debug APK can still be built for verification.
