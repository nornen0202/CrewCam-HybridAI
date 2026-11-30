# Try CrewCam

**Open the test-build link in the Devpost judging form and look for `CrewCam Hybrid 0.5-hybrid (7)`.** Join the CrewCam Hackathon Judges group with a Google account you can access on Android. Open the Firebase email for version 0.5 on that device and select **Download the latest build**. The app is free. The signed APK's SHA-256 is `405a45b6b96907d6c610b78e6971971ac99cc6d7ca40431e140ab7d26e463300`. [Build record for 0.5](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/validation/2026-11-29/final-candidate.md)

## Which phone you need

The full on-device experience needs an Android phone supported by Gemini Nano through the Firebase AI Logic on-device SDK, such as a Galaxy S25 Ultra or Z Fold8. [Supported devices](https://developers.google.com/ml-kit/genai)

On a phone without a local model, these still work:

- **Settings → Sample checks → Cloud sample**, **Local-first sample** and **Stable-model fallback sample**. The local-first samples fall back to the cloud automatically, and the result shows the source as **IN CLOUD**.
- A live camera check after you choose **On this phone → Allow cloud fallback**.
- Selecting a subject by tapping or dragging in **Select in photo**.

These need the on-device model: **Try the rehearsal**, the **On-device sample**, and the numbered suggestions in **Select in photo**. A strictly local request never sends the frame to the cloud, so on an unsupported phone it ends without a result instead of falling back.

## A one-minute sample

Open **Settings → Sample checks**. The test input is a drawing of an orange ball made on your phone, so no camera is needed.

1. **On-device sample** requests a strictly local response. A successful result identifies the source as **ON DEVICE**.
2. **Local-first sample** prefers the phone and falls back to the cloud. Read the source beneath the picture.
3. **Cloud sample** requests the cloud explicitly.
4. **Stable-model fallback sample** selects the stable on-device model category. If it is unavailable on your phone, the SDK uses the cloud automatically and says so.

Three more cloud fixtures check a medium ball, a close ball and an empty table, with known intended results. Under **Model setup and other checks**, **Check preview model availability** lists the categories Firebase can see, and **Prepare local model** starts a download if AICore reports one. [AICore preview](https://developers.google.com/ml-kit/genai/aicore-dev-preview)

## Rehearse with one phone

Start with **Try the rehearsal** on the first camera-permission screen, or **Settings → Try the rehearsal** once the camera is enabled. One phone plays a bundled generated video as two virtual cameras, makes a separate on-device request for each, and runs the same role and recheck policy as a real crew. Compare **Keep current views** with **Apply suggested framing**, then **Check new frames**. [Rehearsal details](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/REHEARSAL.md)

## Film a live subject

Allow camera access and point the rear camera at a non-personal prop. Type a precise subject, or use **Select in photo** to freeze the view and tap a numbered box or drag around a detail, then **Use selection**. Tap **Check my frame**. The result shows the framing, the SDK's actual source and the check time. For a public or staged subject you can choose **On this phone → Allow cloud fallback**. **Record original → Stop recording**, then **Settings → Play last original** opens the saved silent video.

## Pair two phones

1. On camera A choose **Crew setup → Lead a crew → 2 phones**. On camera B choose **Crew setup → Join a crew → 2 phones**. Allow Nearby permissions and confirm the same pairing digits.
2. Aim both cameras at the same prop. Enter its description on A and start **Check team framing**. B confirms what it sees. Each phone makes its own inference request with its own cloud setting.
3. Read the suggestion on each phone and accept it. Adjust only as asked, then tap **My shot is ready** on each phone. On A tap **Verify fresh views** and confirm the follow-up on B.
4. Record on both phones, stop each original, then play each file. The app checks framing before recording. It does not synchronize shutters.

A member can turn **Crew photo on** to send the lead a small check photo. It is off by default, and it is separate from cloud analysis.

## If something goes wrong

If a connection drops, pair again and start a new check. If the subject is uncertain, reframe so the whole subject is visible and retry. If the local model is unavailable, check the preview categories under **Model setup and other checks**, or allow cloud fallback.

Earlier builds (0.1 to 0.4.2) and their measurements are listed in the [README](https://github.com/nornen0202/CrewCam-HybridAI#try-it-on-android).
