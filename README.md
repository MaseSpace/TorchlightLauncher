# Torchlight Launcher

Source backup for the Torchlight Launcher Android project.

## Requirements

- Android Studio or Android SDK with API 36
- JDK 17

## Build

From the project root:

```bash
./gradlew :app:assembleDebug
```

The private release-signing keystore and `keystore.properties` are deliberately
excluded. When those files are absent, the existing Gradle configuration falls
back to debug signing for local release and benchmark builds.

Generated APKs, app bundles, Gradle caches, Android Studio machine settings,
and local QA captures are excluded by `.gitignore`.

## Important private backup

Keep the original release keystore and its password file in a separate secure,
private backup. Do not commit them to a public repository. Losing that keystore
can prevent future updates to an existing signed app release.
