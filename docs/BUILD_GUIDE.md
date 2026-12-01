# Build guide

Required: JDK 17, Android SDK with API 35, and the checked-in Gradle Wrapper.

```sh
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export ANDROID_HOME=/home/hiennguyen/Android/Sdk
./gradlew :app:assembleDebug
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:lintDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

The project has no checked-in signing key or release credentials. For private distribution, configure a local signing configuration outside Git and build the release variant only after verifying that configuration. Never commit passwords or keystores.

Install a debug APK on an authorized device with `adb install -r app/build/outputs/apk/debug/app-debug.apk`. SMS and Zalo behavior requires a physical device, SIM and explicit test recipient authorization.
