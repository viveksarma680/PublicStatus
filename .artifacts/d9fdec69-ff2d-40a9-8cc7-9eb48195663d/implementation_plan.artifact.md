# Change Splash Screen Background to White

The goal is to change the background color of the splash screen from the current dark gray to white. We will use the standard `androidx.core:core-splashscreen` library to ensure consistent behavior across different Android versions.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///Users/vivek/AndroidStudioProjects/PublicStatus/gradle/libs.versions.toml)
Add `androidx.core:core-splashscreen` to the versions and libraries sections.

#### [MODIFY] [build.gradle.kts](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/build.gradle.kts)
Add the splash screen dependency to the `dependencies` block.

### Resources

#### [MODIFY] [themes.xml](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/src/main/res/values/themes.xml)
- Define a new theme `Theme.App.Starting` inheriting from `Theme.SplashScreen`.
- Set `windowSplashScreenBackground` to white.
- Set `windowSplashScreenAnimatedIcon` to the app launcher icon.
- Set `postSplashScreenTheme` to `Theme.PublicStatus`.

### Manifest

#### [MODIFY] [AndroidManifest.xml](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/src/main/xml/AndroidManifest.xml)
Update the `MainActivity` theme to `Theme.App.Starting`.

### Code

#### [MODIFY] [MainActivity.kt](file:///Users/vivek/AndroidStudioProjects/PublicStatus/app/src/main/java/com/example/publicstatus/MainActivity.kt)
Call `installSplashScreen()` before `super.onCreate()`.

## Verification Plan

### Automated Tests
- Build the app to ensure no compilation errors.

### Manual Verification
- Deploy the app to a device or emulator and verify that the splash screen now has a white background.
