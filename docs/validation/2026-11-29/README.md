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
