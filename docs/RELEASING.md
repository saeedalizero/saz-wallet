# Android release process

SAZ Wallet releases are built by GitHub Actions from the `main` branch and published as GitHub Releases. Download the signed `app-release.apk` from the Releases page for personal installation.

## Required repository secrets

Configure these under **Settings → Secrets and variables → Actions**:

- `SIGNING_KEYSTORE`: Base64-encoded contents of the private JKS keystore.
- `SIGNING_STORE_PASSWORD`: Keystore password.
- `SIGNING_KEY_ALIAS`: Alias of the signing key.
- `SIGNING_KEY_PASSWORD`: Private key password.

Keep the original `.jks` file and its credentials in a secure offline backup. Never commit the keystore, Base64 secret, or passwords to this repository. The same signing key must be retained for future app updates.

## Validation

The CI workflow runs Detekt, unit tests, Android Lint, and creates a demo APK artifact. The release workflow runs static analysis and unit tests again, builds a signed release APK, increments the patch version, tags the release, and publishes the APK.