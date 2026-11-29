# Proton Drive for Android

Copyright (c) 2023 Proton AG

## License

The code and data files in this distribution are licensed under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. See <https://www.gnu.org/licenses/> for a copy of this license.

See [LICENSE](LICENSE) file

## Modifications

Modified 2026-12-17 for the unofficial Drive Video Test build. This branch adds seekable video streaming to the Android preview, a buffering indicator, and playback retention across rotation.

This build uses the modified Android SDK in [proton-sdk](https://github.com/clvs7-gh/proton-sdk/tree/6131154f209157451ded772b88caf523768912be) as `me.proton.drive:sdk:0.34.0-video-test-rust`.

For the arm64 video build, check out the linked SDK commit alongside this repository in `../proton-sdk`. Build the modified native Drive library and stage it with the matching Rust crypto library in `../proton-sdk/client/cs/bin/arm64-v8a/` before running Gradle.

```sh
ABIS=arm64-v8a VERSION=0.34.0-video-test-rust ./gradlew -PdriveSdkAbis=arm64-v8a -Pme.proton.drive.sdk.path=../proton-sdk/incubating/client/kt assembleProdDebug
```

## Setup

The most straightforward way to build and run this application is to:

- Install Android Studio: https://developer.android.com/studio/install
- Clone the repository. You have two options:
	- Use the `Project from version control` in Android Studio, or
	- Use the `git clone` command and import it into Android Studio
- Build and run the app directly in Android Studio

Alternatively, if you want to build the app directly from the command line (or using a different IDE, etc.), you will first need to install the command line tools from: https://developer.android.com/studio#cmdline-tools. Then you will need to install the SDK using the `sdkmanager` tool. After cloning the repository with `git clone` you will need to edit the `local.properties` file so that it points to the location of the SDK. Depending on which operating systems you use, the location of the SDK is usually:

- Windows: `C:\Users\<username>\AppData\Local\Android\sdk`
- MacOS: `/Users/<username>/Library/Android/Sdk/`
- Linux: `/home/<username>/Android/Sdk/`

Then, go to the app’s root directory in the command line tool and run:

- `./gradlew assembleProdDebug`
- `adb install ./app/build/outputs/apk/prod/debug/ProtonDrive-1.X.X-prod-debug.apk`

## Contributions

No contributions are accepted for now.

Copyright (c) 2023 Proton AG

