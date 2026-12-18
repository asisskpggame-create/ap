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

Both public APKs in release v1.7.0R-56 were independently verified with the Android APK signature verifier and share certificate SHA-256 `f6fa92e9503eaafda67eba688e4bc77d539aeb813aeb01188be503eb36a77890`. CI compares the actual new APK signature against this fixed fingerprint. It validates a signed candidate on the hotfix branch but publishes only on main/tag. Without the matching private signing key the release job deliberately stops, but the CI debug APK can still be built for verification. The original workflow generated an ephemeral debug keystore when none existed, so earlier releases may have different signing certificates; compatibility is only confirmed against the most recent prior public release.
