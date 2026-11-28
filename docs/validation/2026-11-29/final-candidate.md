# Android 0.5 review candidate

The configured package `com.galaxycrew.crewcam.hybrid` is `0.5-hybrid (7)`. The signed candidate is 12,363,830 bytes with SHA-256 `405a45b6b96907d6c610b78e6971971ac99cc6d7ca40431e140ab7d26e463300`. It uses the same signing certificate as the earlier releases. The signing check also found the expected Firebase client resources and verified the bundled rehearsal movie. The older same-version engineering artifact has a different digest. Use the full digest above when comparing results.

The app source is commit `4048ef2`. The installed base APK matched that digest on both the S25 Ultra and Fold8. The 3120×1440 S25 landscape display and 1848×2448 Fold portrait display both showed an upright preview, the framing action, a labeled record control and zoom. On both phones the operators opened Settings, selected the local route, and opened the crew setup panel with visible role choices. They paired using Lead and Join. After these checks, Firebase App Distribution delivered this release to the existing CrewCam Hackathon Judges group. The normal tester email identified version 0.5, build 7.

During a check of the orange race bib, both phones returned `ON_DEVICE` in run `f62c7293-61f2-4c27-ac26-b2880e610b25`, round `32cd2ac9-0667-469d-8a90-361257ccd8bc`. The app asked one operator to widen because both views were tight. After a zoom-out on A, a separate initial check ended when B reported the subject missing, although the bib was still visible in the image. Run `ddd7e9c1-c67b-46ba-996e-7e2bd127f632`, round `16f51eff-17fe-4dde-8f8b-4909b28feeaa`. Neither of these two bib checks reached role acceptance or fresh verification.

An enrolled tester then opened the official release email in mobile Chrome on the S25 Ultra and downloaded version 0.5. At 17:13 UTC on November 28, the downloaded file had the same 12,363,830 bytes and SHA-256 as the signed APK. This check used the existing installation and verified the download itself.

A later calibration with an orange ball ended during setup when the Fold8 USB connection dropped. The two-phone check never started. Recording with a reversed landscape mount on 0.5 remains unverified.

## Camera interface and orientation

The previous S25 Ultra rover take contained an inverted picture with an identity MP4 track transform. The same run's Fold8 original was upright. Version 0.5 listens to display rotation and layout changes, including the switch between opposite landscape orientations. It supplies a common CameraX viewport to preview, analysis and capture, and sets the recording orientation when recording starts using the phone's physical orientation when available. Historical clips retain their original pixels and metadata.

In landscape the preview occupies the larger part of the screen. Framing and recording remain accessible as other controls scroll. The operator can keep the camera view open while checking the subject, or open Settings for sample checks, rehearsal and last-original playback. Crew setup groups role and phone-count selection in a single panel.

## Build and source checks

The existing Windows build wrapper ran `:app:assembleRelease`, `:app:assembleDebug`, `:app:testDebugUnitTest` and `:app:lintDebug`. All 39 app JVM tests passed. Debug lint reported 0 errors and 11 warnings. Four tests exercise preview geometry and recording orientation. All 63 configured inputs matched the integration tree. A separate G-drive stage matched all 61 inputs available without the Firebase client configuration and private rehearsal movie. Its `:app:assembleDebug` succeeded, its debug signature verified, and its SHA-256 was `7a204cee5ca0c30604c784a3a77a4cd73e8b958f17035650746b121972009682`. A source builder supplies a Firebase client configuration for inference. The empty rehearsal allows importing a local MP4.

## Recorded optical evidence on 0.4.2

The Galaxy Tab replayed two 1280×720 24 fps Google Flow originals. Galaxy S25 Ultra SM-S938N and Galaxy Z Fold8 SM-F971N, both on signed 0.4.2, filmed the tablet after the overhead light was switched off. USB controlled the phones during production and Nearby carried crew metadata. No cloud inference was enabled for either scene.

| Scene and capture | Camera A · S25 Ultra | Camera B · Fold8 |
| --- | --- | --- |
| Graduation · `7eb45084-03e0-4eea-8c00-3e971a4a17fd` | 413 frames · `a1809976473958d9b9b2ca11d77b1fc44f78d94b0b4266ce1509258401463b69` | 413 frames · `c8407b591481e71f081ea7409e0c36497654d787577dc1860028a19e6cec2ebe` |
| First Finish · `7c07af50-17c9-46e7-9bb9-f5c2953665c1` | 443 frames · `bf7ce44d58a1a7cd7008b3a0f4b283991636e592be74e40e742b13f0d59e4388` | 442 frames · `bf74a22dcfda3c4023a22eed59631907e1433e0cbf62aea251350f4f20f5bf62` |

Both takes used manual framing. In the race the wider view includes both the runner and the applauding companion. The tighter camera gives more space to the runner and orange bib. The graduation source SHA-256 is `5a66a99ecdc32f0fc57550c9290d6c79d9d9ae463c3fea9036e781d883b820bc`. The race source SHA-256 is `1682653b666f30846c4612691300484771f2fc6a72414788cfbcee81a9a621b9`. Each source is five seconds long. The earlier controlled test supplies the accepted action, verified fresh frames and no-adjustment comparison. [Two-phone control](../2026-11-28/README.md) · [Local inference on graduation](README.md)
