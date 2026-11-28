# Version 0.3 candidate checks

The signed Android candidate is `0.3-hybrid (3)`, package `com.galaxycrew.crewcam.hybrid`. The tested APK is 12,347,328 bytes. Its SHA-256 is `3c6a3cff106741d54b9d50fbcffb87f7f0c89ef9cb62235ec66dfbfef2a2401b`. It has the same signing certificate as the November 19 judging build. Distribution through the judging invitation was last verified for [version 0.1](../2026-11-19/README.md).

## Numbered subject selection

On a USB-controlled Galaxy S25 Ultra (SM-S938N, Android 17), the ordinary rehearsal picker displayed a numbered box around the light-blue ball in the bundled generated scene. Tapping the box and confirming set the selection method to `candidate`. On reopening, the operator drew a different box and canceled. The original candidate remained selected. This run used one phone and a file as its source.

The live camera and rehearsal both pass the frozen bitmap and subject name to the same picker. Firebase AI Logic requests up to five object boxes with `ONLY_ON_DEVICE`. The picker accepts a response only if the SDK reports `ON_DEVICE` and the boxes pass validation. A tap or drag is available while the model is working. Subsequent framing checks use their own requests on later frames. [Inference code](../../../app/src/main/java/com/galaxycrew/crewcam/HybridInference.kt) · [Candidate format](../../../app/src/main/java/com/galaxycrew/crewcam/PhotoCandidateContract.kt)

## Real camera and Nearby

The Galaxy Z Fold8 (SM-F971N, Android 17) received the same signed APK in a fresh installation. The S25 Ultra received an in-place update. Both phones confirmed matching Nearby pairing codes. S25 Ultra joined as lead A and Fold8 as B, under USB production control. The Galaxy Tab (SM-T975N, Android 13) displayed the staged six-second rover video through Samsung Video.

In a **separate solo run** on the Fold8, the app reported `stable · AVAILABLE · nano-v4-fast`. The strict-local sample and live rover check did not produce usable observations. The bundled picker offered manual selection. With the operator's permission for the generated rover scene, the subsequent local-first live check retried a malformed local answer in the cloud. The SDK returned WIDE from `gemini-3.5-flash-lite` in 4,614 ms for that cloud request. Run `1ec6b13b-82df-42d4-96a8-155f0ea560f0`, round `eb70d90a-0de8-4069-876e-279d75d9c386`, local camera sensor timestamp `334540121434283`. This reading belongs to the Fold8's solo camera A.

## Two-camera results on signed 0.3

Both phones filmed the generated rover on a Galaxy Tab. The lead and member exchanged observations through Nearby STAR. The operator used the PC over USB for the normal app controls. Both cameras kept crew-photo sharing off. Cloud permission applied only to the Fold8 checking the staged rover. Each camera used its own sensor clock.

| Run | B action after accepting the cue | Result on fresh frames |
| --- | --- | --- |
| `04f8d16e-542c-4e8f-97c7-d0a47a5c0aa9` | Seven zoom-in presses | A held WIDE and B reached MEDIUM. Both phones confirmed the pair and saved camera originals. |
| `79450daa-852f-4959-91f6-382abf7920a9` | Seven zoom-in presses after the mounts were adjusted | B's subject was near the edge. Both screens requested another adjustment. |
| `e9bd38e6-22fb-445b-8635-4fcf69c8bac4` | Six zoom-in presses with those mounts | B's subject was still near the edge. |
| `5f4ffae7-9384-429f-bcd6-fd3d89d37a5e` | Six zoom-in presses, with the tablet image placed 20 pixels lower throughout this run | A held WIDE and B reached MEDIUM. Both verified the new views and recorded the played scene. |
| `0d8621c6-71b8-440b-ba95-307f5da907ac` | Same shifted stage, both roles accepted, B held WIDE without applying the zoom | Both phones rejected the fresh views because the requested second angle was missing. |

In the first run the initial observations were both WIDE. The lead's initial round `86c1cda6-e1f6-449a-a884-54439f20c925` used A sensor `856372298599081` (ON_DEVICE) and B sensor `335053907809283` (IN_CLOUD after a local format retry). The accepted cue led to fresh round `2ecc6d35-4397-42c5-81be-929d073bb78a`, A sensor `856522801096790` (ON_DEVICE), B sensor `335201073747835` (IN_CLOUD). Both saved originals decoded through 1,616 frames. Their SHA-256 digests were `487f5409d0ecfa1d4b87503bb05f742b0f168a5e3f1566b9335a758cc5bda233` (A) and `55d1e86aa3d86a39f6f04c7f9546bd823357dc176b42c1b10f6abda03aa62158` (B). The first recording exposed part of the desk on A. The rover left B's frame during travel. The fresh verdict describes the moment of the check. Continuous tracking during capture was not measured.

For the fourth run, the tablet played a derivative with the entire source shifted down 20 pixels at the original scale and identical timestamps across all 144 frames. Its SHA-256 was `378939b458fb40fd6c502eb07ace40d00f36bd095ecc1bf435be01b3049aa199`. The preview showed roughly 15% clearance above the rover on B after zooming. This same placement was used for initial round `b4f66092-81a3-4ff2-84f5-4745b33d8bd6`, fresh round `06555da5-75e3-4888-9515-2c88e32f7eab` and recording. A's two sensor timestamps were `857469863970540` and `857522474872415` (ON_DEVICE). B's were `336147672328449` and `336200328909293` (IN_CLOUD). The tablet began playing after both camera recordings had started. The phone checksums matched the PC copies, and independent host decoding reached the end of both untouched originals.

| Camera | Original frames | SHA-256 |
| --- | ---: | --- |
| S25 Ultra | 1,212 | `d4c590f9ff154f26c4adfd0aa3577bda8b04a3a08c81691ed2314ac3b319e115` |
| Z Fold8 | 1,213 | `e14abb77912bb509df926644997751b39c6955babdb58d39bf824cbe40107112` |

At playback the S25 Ultra original contains the team and the full crossing. It needs a 180-degree rotation for upright viewing. The Fold8 original shows the rover and the tape at the start of the crossing, then the rover exits on the right. The display pixel pattern is visible in the close shot. The signed app checked the opening composition once before filming.

For the unchanged-framing control, both operators accepted the identical wide/medium assignment. They marked ready with B still wide. Initial round `26d3d507-fc4c-427b-9f46-1f80e46bc4d1` used sensors A `857821780592831` and B `336499722378866`. Fresh round `60e9e286-701a-4a5d-80fd-149d00efcc86` used A `857883287701581` and B `336561760168033`. Both views remained WIDE and both phones displayed `The fresh views still miss a requested framing. Check the scene again.` Together these two runs test whether accepting an instruction is enough to pass the check. An unassisted-versus-verbal comparison of finished footage is still unmeasured.

### Why the Fold8 retried in the cloud

The signed build displayed `stable · AVAILABLE · nano-v4-fast`. It obtained a local response and rejected it during validation. Live checks deliberately omit the raw model text from the journal, so the rejection cannot establish which field the Fold8 returned in that earlier run. Two implementation findings apply to 0.3. The prompt gave an example with both visibility flags set to true and a zero-area box, which the parser itself rejects. The app also used `generateContent` and a prompt to request a JSON shape locally. Firebase documents `generateObject` with a generated Kotlin schema for on-device structured output. In the paired run the operator permitted an application-level retry of the same Fold8 frame. The S25 Ultra and the numbered photo picker remained local. [Firebase structured output on Android](https://firebase.google.com/docs/ai-logic/hybrid/android/generate-structured-output)

## Build checks

The project build scripts ran `:app:assembleRelease`, `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug`. All 28 JVM tests passed, including five tests of the candidate format and prompt. Lint reported zero errors and ten warnings. `:app:dependencyInsight --dependency object-detection --configuration releaseRuntimeClasspath` found no matching dependency. The configured APK includes the rehearsal video identified in the [reproduction guide](../../REHEARSAL.md).
