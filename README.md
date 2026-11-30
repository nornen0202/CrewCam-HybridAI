# CrewCam

**Two phones. One moment. Two useful shots.** CrewCam checks each phone's camera view before the moment happens, so people filming together don't come home with the same shot.

![The one-phone rehearsal after a verified check: view A keeps the runner and the supporter, view B is close on the runner](docs/images/rehearsal-verified.jpg)

_The one-phone rehearsal in 1.0.1. Two virtual views of a generated race scene, after CrewCam suggested a closer view for B and checked new frames._

**Why it matters:** people who film the same finish line, graduation or performance often all zoom in on the same person. With CrewCam, one camera can stay close while another keeps the scene around them. Each operator keeps their own original recording.

## How it uses hybrid inference

A crew is whatever phones your friends brought. Some have Gemini Nano and some don't.

- **On the phone by default.** Each phone checks its own frame through Firebase AI Logic in `ONLY_ON_DEVICE` mode, so that frame is never sent to the cloud.
- **In the cloud with consent.** An operator can choose **Allow cloud fallback** for their own phone. It then uses `PREFER_ON_DEVICE`, and the SDK uses a Gemini cloud model when no local model is available. If a local answer is invalid, the app can also retry in the cloud.
- **The source is always visible.** CrewCam reads `inferenceSource` from each response and shows whether the answer came from the phone or the cloud.
- **The rules are predictable.** Gemini locates the subject. Kotlin code turns its size into wide, medium or close and assigns different views. It asks for new frames before it confirms them.

Firebase App Check protects the calls. Release builds use Play Integrity.

## Try it

**One phone:** open **Try the rehearsal**. It plays a bundled, generated race scene in two virtual views. On a phone without Gemini Nano, tap **Analysis: On this phone** and choose **Allow cloud fallback** before you start.

**Two phones:** pair them in **Crew setup**, name one subject and tap **Check team framing**. Follow the suggestions, mark both shots ready and tap **Verify fresh views**. Each phone then records its own silent MP4.

[Installation and judging guide](docs/JUDGE_GUIDE.md) · [Rehearsal details](docs/REHEARSAL.md) · [한국어 문서](docs/ko/README.md)

## What we tested

On a Galaxy Tab S7+ with no local model, we ran the signed 1.0.1 build three times with cloud fallback allowed. Applying the suggested framing passed in both trials. Keeping both views unchanged asked for another check in the one control trial. These runs used one device with two virtual views, not two cameras. [Test records](docs/validation/README.md)

## Build and configure

Use JDK 17 or 21, Android SDK platform 35 with build tools 35.0.0, and the included Gradle 8.9 wrapper. Set `JAVA_HOME` and `ANDROID_HOME`.

To run inference, register `com.galaxycrew.crewcam.hybrid` in a Firebase project. Enable Firebase AI Logic with the Gemini Developer API and App Check, then save the Android configuration as `app/google-services.json`. Git ignores that file. Without it, the source still builds and the unit tests run. [Firebase Android setup](https://firebase.google.com/docs/ai-logic/hybrid/android/get-started)

```sh
bash scripts/build-local.sh :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

On Windows you can use `scripts/build-windows.ps1 -Sdk <sdk-path> -Java <jdk-path>`. The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. Debug builds need a [debug token](https://firebase.google.com/docs/app-check/android/debug-provider) registered in App Check. Release builds use [Play Integrity](https://firebase.google.com/docs/app-check/android/play-integrity-provider). Keep tokens and signing keys out of Git.

## Where to look in the code

- [HybridInference.kt](app/src/main/java/com/galaxycrew/crewcam/HybridInference.kt): Firebase AI Logic calls, route selection, typed output and response source
- [FrameGrounding.kt](app/src/main/java/com/galaxycrew/crewcam/FrameGrounding.kt): subject location to framing size
- [CoverageAllocator.kt](app/src/main/java/com/galaxycrew/crewcam/CoverageAllocator.kt): view assignment
- [TeamRound.kt](app/src/main/java/com/galaxycrew/crewcam/TeamRound.kt): acceptance and fresh-frame checks

Development of this Firebase entry began on November 17, 2026. It reuses framing thresholds, angle allocation and Nearby pairing from an earlier CrewCam prototype. [Reused and new work](docs/PROVENANCE.md) · [Viewfinder design](docs/design/CrewCam-A-Open-Viewfinder.png) · [Direction sheet design](docs/design/CrewCam-B-Direction-Sheet.png) · [Apache-2.0 license](LICENSE)
