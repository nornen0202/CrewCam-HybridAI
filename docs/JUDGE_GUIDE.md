# Try CrewCam on Android

Open the test-build link in the Devpost judging form. Join the **CrewCam Hackathon Judges** group with a Google account you can access on Android. Open the Firebase release email on that device and use **Download the latest build**. The package name is `com.galaxycrew.crewcam.hybrid`.

The owner's signed **1.0-hybrid (8)** review APK has SHA-256 `3b3fd1bd930fd23713b3460bc31141370fcb485d2f51c9823f12370a2d0ec512`. The Firebase invitation still offers **0.5-hybrid (7)** pending approval of the new release. First Finish and the two camera layouts described here are in build 8.

## See the two shots on one device

In **1.0-hybrid (8)** open **Settings → First Finish framing study**, or use **Try the rehearsal → First Finish framing study** from the permission screen. Press **Play both views**. Watch the runner raise her fist in one view while the supporter claps in the other. Both are authored crops of the same generated film, played at the same clock time. This study needs no camera permission, second device or model download.

If **Check starting views** in the AI rehearsal reports that the local model is unavailable, return to **Settings → First Finish framing study → Play both views**. On our Galaxy Tab S7+ this played the entire scene and let us replay it.

Use an Android phone that supports the on-device GenAI SDK. On-device availability depends on its installed model. **On this phone** is the default. For a staged subject, an operator can tap the route control and choose **Allow cloud fallback**. Check the source under the result to see where analysis ran. [Supported devices](https://developers.google.com/ml-kit/genai)

## Film with two phones

1. Allow camera access on both phones. Open crew setup from the camera identity control. On A choose **Lead a crew → 2 phones → Open crew**. On B choose **Join a crew → 2 phones → Find crew**. Allow Nearby permissions and confirm the matching digits.
2. Aim both cameras at the same subject. Name it on A and tap **Check team framing**. On B tap **I see the subject · Check frame** and confirm the subject. Each phone checks its own view. If the app asks for a wider view or reports that it could not locate the subject, adjust the framing and start another check.
3. If the app assigns shots, tap **Accept framing** on each phone, adjust as directed and tap **My shot is ready**. On A tap **Verify fresh views** and confirm the follow-up on B. The app reports whether the fresh views meet the assigned framing.
4. Use **Record original** and **Stop recording** on each phone. Open **Settings → Play last original** to view the silent MP4 saved by that phone. Each recording uses its camera’s own clock.

If the pair disconnects, open **Crew setup** again and start a new round after pairing. A member can enable **Crew photo on** to share a reduced image of its current check with the lead. Nearby photo sharing and cloud fallback have separate controls.

## Try one phone

For a solo live shot, allow the camera, name a subject and tap **Check my frame**. To set a reference, **Select in photo** freezes the view. Tap a candidate or drag around a detail, then choose **Use selection**. The next check looks for the reference in a new full frame.

**Try the rehearsal** is available from the initial permission screen or **Settings**. It uses two virtual crops of a local movie on one phone to practise applying and rechecking a framing suggestion.

[First Finish recordings and the separate race-bib checks on 0.5](../README.md#what-we-tested-on-05) · [Source build instructions](../README.md#build-and-configure)
