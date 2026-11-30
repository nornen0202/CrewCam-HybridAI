# CrewCam

Two people filming the same finish can both zoom in on the runner and miss the applause. CrewCam checks each phone’s view before recording, suggests who can hold or change their framing, and checks fresh frames after both operators are ready. Each phone saves its own original.

## Try the camera on Android

The open viewfinder keeps the camera image, zoom and record control visible. Open **Direction sheet** for the subject, framing instructions and crew actions. The sheet docks beside the camera in landscape and below it in portrait. Collapse it to return to the open viewfinder. [Viewfinder design](docs/design/CrewCam-A-Open-Viewfinder.png) · [Direction-sheet design](docs/design/CrewCam-B-Direction-Sheet.png) · [Editable Figma](https://www.figma.com/design/uyO3qSe1tKZZNoQTAKofuT)

**First Finish framing study** works on one Android device without camera permission. Open it from **Settings** or **Try the rehearsal**, then choose **Play both views**. The runner and the supporter play in distinct crops of a single generated film. Both views follow the same source clock. This is an authored framing example. The live crew workflow below checks a shared subject on each phone with Firebase AI Logic. [Installation and judging instructions](docs/JUDGE_GUIDE.md)

The signed **1.0-hybrid (8)** was installed on a Galaxy Tab S7+ (SM-T975N). With camera permission off, pressing **Play both views** started both moving images and the shared timer. The installed APK matched SHA-256 `3b3fd1bd930fd23713b3460bc31141370fcb485d2f51c9823f12370a2d0ec512`.

For a two-phone take, choose **Crew setup** on both phones. Open a crew on camera A and join on camera B, then confirm the matching Nearby digits. The lead names the subject and taps **Check team framing**. On camera B, confirm that the subject is in view and check the frame. Each phone checks its own camera image. When CrewCam assigns angles, each operator can accept, adjust and tap **My shot is ready**. The lead taps **Verify fresh views** and the member confirms its new view. **Record original** saves a separate silent MP4 on each phone.

**On this phone** is the default. An operator can choose **Allow cloud fallback** for their own device. That permits Google to process its reduced full frame, subject text and a matched point if a photo reference is selected. Nearby shares each camera’s framing, analysis source and check time with the lead. A member can separately enable **Crew photo on** to share a low-resolution JPEG of the current check. Photo sharing starts off. Turning it off, starting a new round or take, or disconnecting clears the current photo from the lead.

## What we tested on 0.5

Both phones ran the same signed build, SHA-256 `405a45b6b96907d6c610b78e6971971ac99cc6d7ca40431e140ab7d26e463300`. The cameras were a Galaxy S25 Ultra (SM-S938N) and a Galaxy Z Fold8 (SM-F971N). Nearby Connections carried paired observations during the framing tests. A Windows PC used USB/ADB to operate the normal phone controls during production.

### Earlier manual recordings

On November 30, the two rear cameras manually filmed the staged scene playing on a Galaxy Tab. Both originals included the runner and supporter, with more of the finish line visible on the Fold8. These observations led to the separate runner and reaction views in the First Finish framing study. Each phone saved an original on its own clock.

| Camera | Frames | Original SHA-256 |
| --- | --- | --- |
| Galaxy S25 Ultra (A) | 394 | `8cae635c2464a09b9184514455b6470795a86cd32d9391719263cd5189883c78` |
| Galaxy Z Fold8 (B) | 307 | `0c4903095acc4b2fa165953d789f37efbc600b5bed83edf29760b20c78551ab0` |

### Separate race-bib framing checks

On November 29, both phones returned `ON_DEVICE` in the first race-bib check. CrewCam reported two tight views and asked one operator to widen. The crew ran a separate check after camera A zoomed out. Camera B reported that it could not locate the bib. Both attempts stopped before role acceptance and fresh-frame verification. [Run identifiers and recording fingerprints](docs/validation/first-finish.json)

| Check | Run ID | Round ID |
| --- | --- | --- |
| Widen one view | `f62c7293-61f2-4c27-ac26-b2880e610b25` | `32cd2ac9-0667-469d-8a90-361257ccd8bc` |
| B reported it could not locate the bib | `ddd7e9c1-c67b-46ba-996e-7e2bd127f632` | `16f51eff-17fe-4dde-8f8b-4909b28feeaa` |

## Build and configure

Use JDK 17 or 21, Android SDK platform 35 with build tools 35.0.0, and the checked-in Gradle 8.9 wrapper. Set JAVA_HOME and ANDROID_HOME to your installed paths. The entry uses AGP 8.7.3 and CameraX 1.4.2. Kotlin 2.4.0 is needed for the metadata in ML Kit's transitive schema library.

Register `com.galaxycrew.crewcam.hybrid` in a Firebase project. Enable Firebase AI Logic with the Gemini Developer API and App Check. Save its Android client configuration as `app/google-services.json`, which Git ignores. A source-only checkout can build and exercise policy tests without that file. Configured inference requires a real Firebase app. [Firebase Android setup](https://firebase.google.com/docs/ai-logic/hybrid/android/get-started)

```sh
bash scripts/build-local.sh :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

Windows developers can stage the same inputs on a local SSD using `scripts/build-windows.ps1 -Sdk <sdk-path> -Java <jdk-path>`. The script prints the build output directory. The debug APK path under either build is `app/build/outputs/apk/debug/app-debug.apk`. Register the debug provider's per-install token privately in the project's App Check panel. Release builds use Play Integrity. Keep tokens and signing keys out of version control. [Debug provider](https://firebase.google.com/docs/app-check/android/debug-provider) · [Play Integrity](https://firebase.google.com/docs/app-check/android/play-integrity-provider)

## Verify the implementation

[HybridInference.kt](app/src/main/java/com/galaxycrew/crewcam/HybridInference.kt) calls Firebase AI Logic and records the actual response source. CameraX supplies a sensor timestamp for each frame. [TeamRound.kt](app/src/main/java/com/galaxycrew/crewcam/TeamRound.kt) checks the round, newer frame timestamps, accepted roles and observed framing. A new run invalidates outstanding assignments.

CrewCam withholds a framing cue when it cannot interpret a response. Repeated JSON fields cause a schema failure. A malformed local answer can trigger a corrective request on the same frame. Strictly local mode retries on the device. With the operator’s cloud permission, the app can retry in the cloud. The request journal records both attempts. The Firebase SDK can also select a route automatically.

The Firebase entry began November 17, 2026. It builds on an earlier CrewCam prototype’s framing rules, angle allocation and Nearby pairing. [Inherited work and new development](docs/PROVENANCE.md) · [Apache-2.0 license](LICENSE)
