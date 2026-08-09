# Login/Signup Screen Implementation Plan

This plan details the steps to create a modern, functional Login and Signup screen using Jetpack Compose, Material 3, and recommended architecture patterns (ViewModel, Navigation).

## User Review Required

> [!IMPORTANT]
> This implementation will add new dependencies to the project for Navigation and ViewModel support.

## Proposed Changes

### Dependencies & Setup

#### [MODIFY] [libs.versions.toml](file:///Users/vivek/AndroidStudioProjects/PublicStatus/gradle/libs.versions.toml)
- Add versions and library definitions for `androidx.navigation:navigation-compose` and `androidx.lifecycle:lifecycle-viewmodel-compose`.

#### [MODIFY] [app/build.gradle.kts](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/build.gradle.kts)
- Add the new dependencies to the `app` module.

---

### UI & Logic

#### [NEW] [AuthViewModel.kt](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/src/main/java/com/example/publicstatus/ui/auth/AuthViewModel.kt)
- Manage state for login/signup fields (email, password, etc.).
- Handle form validation.
- Provide a toggle between Login and Signup modes.

#### [NEW] [AuthScreen.kt](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/src/main/java/com/example/publicstatus/ui/auth/AuthScreen.kt)
- Build the UI using Compose Material 3 components.
- Include fields for Email, Password, and (in Signup mode) Confirm Password.
- Add "Submit" button and a way to switch between Login/Signup.

#### [MODIFY] [MainActivity.kt](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/src/main/java/com/example/publicstatus/MainActivity.kt)
- Replace the placeholder "Greeting" with the new `AuthScreen`.

## Verification Plan

### Automated Tests
- I will verify the build by running `./gradlew assembleDebug`.

### Manual Verification
- Deploy the app to a device/emulator and verify:
    - Switching between Login and Signup modes works.
    - Input fields are interactive.
    - Password visibility toggle works.
