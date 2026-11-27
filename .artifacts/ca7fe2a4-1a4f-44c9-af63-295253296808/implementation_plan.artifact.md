# Fix "Android BaseExtension not found" Error

The error `Android BaseExtension not found` typically occurs when the Hilt plugin is applied before the Android Gradle Plugin is fully initialized or when there's a version mismatch between Hilt and the Android Gradle Plugin (AGP).

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/adele/AndroidStudioProjects/Grupo1001/gradle/libs.versions.toml)
- Update Hilt version to `2.60.1` to ensure compatibility with the very new AGP version `9.4.1`.
- Update KSP version to a version compatible with Kotlin `2.0.21` (e.g., `2.0.21-1.0.25`) if the current one is causing issues, though we'll focus on Hilt first.
  - Actually, `version_lookup` says `2.3.12` is stable, so I will keep it unless it causes issues.
  - Wait, I will update Hilt to `2.60.1`.

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/adele/AndroidStudioProjects/Grupo1001/app/build.gradle.kts)
- Reorder the `plugins` block to follow the standard Android development practices:
  1. `com.android.application`
  2. `org.jetbrains.kotlin.android`
  3. `org.jetbrains.kotlin.plugin.compose`
  4. `com.google.devtools.ksp`
  5. `com.google.dagger.hilt.android`
  6. `com.google.gms.google-services`

## Verification Plan

### Automated Tests
- Run `./gradlew assembleDebug` to verify that the project builds successfully without the "BaseExtension not found" error.
