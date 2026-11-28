# Fold8 on-device framing in version 0.4

The configured, signed APK is `0.4-hybrid (4)` for `com.galaxycrew.crewcam.hybrid`, 12,363,830 bytes, SHA-256 `137e2da3511b3601293a3d3f0624baa66f498e33106cacb2528d42c89af5ce47`. The Fold8 was updated in place from the same-signer 0.3 build. This retained its earlier anonymous generated-sample receipts.

## What caused the 0.3 retries

The live 0.3 app obtained an ON_DEVICE result on the Fold8, rejected it and retried the staged rover in the cloud with permission. That run omitted the rejected live text, so the precise rover response is unknown. The generated orange-ball fixture supplies a repeatable comparison on the same phone. Two 0.3 button presses each ran an initial request and a local corrective retry. After the update, `Sample checks → Check model` replayed the existing generated-only replies through the validator and reported `MALFORMED_JSON × 4`. There were zero usable readings from those two old button presses. The diagnostic reports a count per rejection category and omits original reply text.

There were two distinct implementation issues. Version 0.3 used `generateContent` and a prompt to request a structured shape on the phone. Its example combined `target_visible=true`, `extent_clear=true` and a zero-area box that the app correctly rejects. A reply with a zero-area box would fail a geometry check. The stored generated-sample replies failed earlier at JSON parsing. Version 0.4 removes the contradictory example and requests structured framing with `generateObject` and a generated Kotlin schema. It still checks visibility, coordinate order, range, edge clearance and the operator's selected detail before assigning a frame. [Firebase Android structured-output guide](https://firebase.google.com/docs/ai-logic/hybrid/android/generate-structured-output)

## Deterministic Fold8 comparison

The Galaxy Z Fold8 (SM-F971N, Android 17) reported `stable · AVAILABLE · nano-v4-fast`. On three independent presses of **On-device sample**, the signed 0.4 app reported `WIDE · ON DEVICE`, `structured`, with positive visibility and clarity on all three. Request times displayed on the phone were 6.4, 1.5 and 1.5 seconds. No cloud route was enabled. Each response returned `[344,344,655,655]` in top, left, bottom, right order on a 0–1000 grid. The 640×480 fixture draws a circle of radius 72 at its center. Its true box is approximately `[350,388,650,613]`. Each measured box covers the visible ball and gives the correct WIDE category, with roughly 28 pixels of extra horizontal margin on each side (box IoU about 0.70).

The numbered still-photo picker remains a separate on-device request. Unit tests and generated samples alone do not establish whether it selects the intended object on every phone.

## Physical camera on the Fold8

In an independent solo check, the Fold8 camera viewed the staged rover on the Galaxy Tab. The phone displayed **On this phone**, **Your view is wide**, and `Small blue wheeled rover on table · ON_DEVICE · nano-v4-fast · 1847 ms`. Run `c8b79095-47ca-41cf-a4d3-6b943c835302`, round `8a092809-0654-4375-ae38-9b7489669d53`, sensor `337420890554699`. A solo phone labels its own camera A. This result establishes a working strictly local physical-camera route for this scene and build.

## S25 Ultra compatibility

The same 0.4 APK on SM-S938N reported stable unavailable, preview_fast available (`nano-v4-fast`), and preview downloadable. Two strictly local orange-ball checks and one physical rover check failed with `MALFORMED_JSON`. The numbered photo selector still produced a green candidate around the light-blue ball in the bundled rehearsal and committed it after a tap. Fold8's `stable` and S25 Ultra's `preview_fast` are distinct installed categories.

Version `0.4.1-hybrid (5)`, signed APK SHA-256 `8c81aaaebafb8c8b158fd719fe9a3e4da01c9454735de518baeb1625e79ebdd5`, supplies a valid worked example to the legacy text fallback. The strictly local generated fixture on the S25 Ultra still displayed `MALFORMED_JSON` and `ON_DEVICE · text fallback (FirebaseAIOnDeviceUnknownException)`. The SDK's typed request had failed, and the subsequent text response did not pass parsing. This trial leaves open which runtime input or reply feature caused the failure. Debug and release built, 32 JVM tests passed, and lint reported zero errors and ten warnings. Build staging matched 57/57 files.

## Graduation on the tablet

The November 19 graduation master was rejected for close-ups after viewing native face crops through the full turn and applause. The original 5 s tablet file shows distorted facial features during movement. The new local motion take and the separate Google Flow original use the same clean still as the reference. Flow generated one 1280×720 H.264 clip at 24 fps for five seconds, with AAC audio. The downloaded Flow original has SHA-256 `5a66a99ecdc32f0fc57550c9290d6c79d9d9ae463c3fea9036e781d883b820bc`. All 120 frames decoded and the file hash on the Galaxy Tab matched.

Both signed 0.4.1 phones filmed the separate new local motion take (`710c4e1ab6fc7cdffc5e50cce6d8b35016e8fae2bb418427b9705c13b5e3e331`) in run `c2bedbb8-cfdc-418b-ac32-1e6a902fcebb`. Nearby STAR carried device metadata, USB was used for production control, and both phones were strictly local. The Fold8 located the graduate and red diploma in 6,668 ms. The S25 Ultra returned `MALFORMED_JSON`, so the operator framed and recorded this take manually. The two originals decoded to 1,586 and 1,588 frames. The wide camera retained all three faces, the diploma and the applause. The Fold8 crop emphasized the graduate and hands, with the lower edge of the diploma partly cut.

Both phones then recorded the downloaded Flow source in a new run `2e057298-3f81-4bc1-83d5-90c7d41bbf8a`. In round `2966f7cc-7980-4452-905c-0a5004f6d891`, B sensor `338758440734908` produced an ON_DEVICE observation in 1,927 ms. A's local request returned `MALFORMED_JSON`. The operator recorded manually, with both cameras upright. Both originals retain the full red cover and the graduate's face. The A view contains the family's applause. There is glare on the far left of B. A (1,595 frames) SHA-256 `5e692e44411225c3ada2609ee68ee8bf8505fe2bcfc16250ada46aba344775ae` and B (1,594 frames) SHA-256 `5b74f688375ad0b7ef39c3f3db288bae1efe670c04bd0f25c130d545fb04b698` matched their respective handset files. Each original decoded to the end on the PC.
