# Try CrewCam

**Open the test-build link in the Devpost judging form and look for `CrewCam Hybrid 0.5-hybrid (7)`.** Join the CrewCam Hackathon Judges group with a Google account you can access on Android. Open the Firebase email for version 0.5 on that device and select **Download the latest build**. The signed APK's SHA-256 is `405a45b6b96907d6c610b78e6971971ac99cc6d7ca40431e140ab7d26e463300`. The November 19 fresh-install checks below apply to the earlier 0.1 release. [Build record for 0.5](validation/2026-11-29/final-candidate.md)

On **0.5**, start with **Try the rehearsal** on the initial camera-permission screen, or **Settings → Try the rehearsal** once the camera is enabled. A single supported phone can follow the framing and recheck workflow on a local movie. **Settings → Sample checks** runs the generated orange-ball comparison. For a real two-phone take, use **Crew setup** on both devices. Choose **Lead a crew** and **Join a crew**, select two phones, then pair. Keep the subject and side controls in view while the primary button advances through the round. The round record button saves a silent original on that phone. Open **Settings → Play last original** to view it.

## First distributed build

Start with a phone supported by the Android Firebase AI Logic on-device SDK. Install the signed CrewCam build from the testing link supplied to judges. The release uses Play Integrity and was verified on a fresh S25 Ultra installation. The APK SHA-256 is `894103dee59343f92f7942e97e60829692ffab8903e544d30726b1a9ceb24579`. Source builders using the debug provider must privately register their own installation token. [Hardware and actual measurements](validation/2026-11-19/README.md) · [Supported devices](https://developers.google.com/ml-kit/genai) · [Firebase App Check](https://firebase.google.com/docs/app-check/android/play-integrity-provider)

The first judging download was version 0.1. Photo selection, checked-photo cards and local-video rehearsal arrived in 0.2. Starting in 0.3, **Select in photo** requests numbered boxes through Firebase AI Logic on the phone. You can also tap or drag a reference immediately. The picker stays on device even when you allow cloud fallback for a subsequent framing check.

## A one-minute sample

Open **Sample checks**. The test input is a drawing made on your phone. Choose **On-device sample** to request a strictly local response. Under **Model setup and other checks**, **Check preview model availability** shows the categories that Firebase can see. **Prepare local model** starts a download if AICore reports a downloadable model. The preview requires the official enrollment process and Wi-Fi on supported devices. A successful result identifies the source as **ON DEVICE**. [AICore preview](https://developers.google.com/ml-kit/genai/aicore-dev-preview)

Select **Local-first sample**. Read the source beneath the picture. **Cloud sample** requests cloud explicitly. **Stable-model fallback sample** selects the stable on-device model category with the same single image. If stable is unavailable on your phone, the SDK can automatically use the cloud. The response identifies the actual source. Three additional cloud fixtures check a medium-size ball, a close ball and an empty table. They have known intended results.

## Film a live subject

Close Sample checks, allow camera access and point the rear camera at a non-personal prop. Type a precise subject, then tap **Check my frame**. For a public or staged subject, tap **On this phone → Allow cloud fallback** if cloud use is appropriate. A result shows the framing, the SDK's actual source and the request time. **Record original → Stop recording → Play last original** opens the separately saved silent video.

## Pair the cameras

On version 0.2 use **Select in photo** to freeze a real camera frame, tap a candidate or drag around the subject, then confirm. The app uses the selected appearance when it checks a subsequent full frame. The lead can compare the latest check views if a member enables **Crew photo on**. The default sends only observational metadata. This setting is independent of cloud analysis. For a local-file run on one phone, use **Try the rehearsal**. [Rehearsal instructions](REHEARSAL.md)

1. On camera A choose **Crew setup → Lead a crew → 2 phones**. On camera B choose **Crew setup → Join a crew → 2 phones**. Allow Nearby permissions and confirm the same pairing digits.
2. Aim both cameras at the same prop. Enter its description on A. Start **Check team framing** and have B confirm what it sees. Each phone makes its own inference request and chooses its own cloud policy.
3. Read the suggestions. Accept on each phone. Adjust only as requested, then mark **My shot is ready** on each phone. On A tap **Verify fresh views** and confirm the follow-up on B.
4. Record the moment on both phones, stop each original, then play each file. The app checks the framing before recording. It does not synchronize shutters. Previous single-phone results and generated checks are indexed separately in the validation report.

If a connection drops, pair again and start a new check. If the subject is uncertain, reframe so its extent is visible and retry. For an unavailable local model, check the preview categories and AICore first. A strict local request keeps the frame on the phone.
