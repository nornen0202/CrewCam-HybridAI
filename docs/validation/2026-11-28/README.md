# Version 0.3 candidate checks

The signed Android candidate is `0.3-hybrid (3)`, package `com.galaxycrew.crewcam.hybrid`. The tested APK is 12,347,328 bytes. Its SHA-256 is `3c6a3cff106741d54b9d50fbcffb87f7f0c89ef9cb62235ec66dfbfef2a2401b`. It has the same signing certificate as the November 19 judging build. Distribution through the judging invitation was last verified for [version 0.1](../2026-11-19/README.md).

## Numbered subject selection

On a USB-controlled Galaxy S25 Ultra (SM-S938N, Android 17), the ordinary rehearsal picker displayed a numbered box around the light-blue ball in the bundled generated scene. Tapping the box and confirming set the selection method to `candidate`. On reopening, the operator drew a different box and canceled. The original candidate remained selected. This run used one phone and a file as its source.

The live camera and rehearsal both pass the frozen bitmap and subject name to the same picker. Firebase AI Logic requests up to five object boxes with `ONLY_ON_DEVICE`. The picker accepts a response only if the SDK reports `ON_DEVICE` and the boxes pass validation. A tap or drag is available while the model is working. Subsequent framing checks use their own requests on later frames. [Inference code](../../../app/src/main/java/com/galaxycrew/crewcam/HybridInference.kt) · [Candidate format](../../../app/src/main/java/com/galaxycrew/crewcam/PhotoCandidateContract.kt)

## Real camera and Nearby

The Galaxy Z Fold8 (SM-F971N, Android 17) received the same signed APK in a fresh installation. The S25 Ultra received an in-place update. Both phones confirmed matching Nearby pairing codes. S25 Ultra joined as lead A and Fold8 as B, under USB production control. The Galaxy Tab (SM-T975N, Android 13) displayed the staged six-second rover video through Samsung Video.

In a **separate solo run** on the Fold8, the app reported `stable · AVAILABLE · nano-v4-fast`. The strict-local sample and live rover check did not produce usable observations. The bundled picker offered manual selection. With the operator's permission for the generated rover scene, the subsequent local-first live check retried a malformed local answer in the cloud. The SDK returned WIDE from `gemini-3.5-flash-lite` in 4,614 ms for that cloud request. Run `1ec6b13b-82df-42d4-96a8-155f0ea560f0`, round `eb70d90a-0de8-4069-876e-279d75d9c386`, local camera sensor timestamp `334540121434283`. This reading belongs to the Fold8's solo camera A.

## Build checks

The project build scripts ran `:app:assembleRelease`, `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug`. All 28 JVM tests passed, including five tests of the candidate format and prompt. Lint reported zero errors and ten warnings. `:app:dependencyInsight --dependency object-detection --configuration releaseRuntimeClasspath` found no matching dependency. The configured APK includes the rehearsal video identified in the [reproduction guide](../../REHEARSAL.md).
