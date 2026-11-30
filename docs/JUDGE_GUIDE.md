# Try CrewCam on Android

## Install

Open the test-build link in the Devpost form. Join the **CrewCam Hackathon Judges** group with a Google account you can use on your Android device. Open the Firebase release email on that device and install **CrewCam Hybrid 1.0.2-hybrid (10)**. It is free. The package is `com.galaxycrew.crewcam.hybrid`, and the signed APK's SHA-256 is `7cde3a35ae6cc52bc277c1100a29976beeab427fa86129b40aeaa2b91d98874c`.

## Which device you need

- **With a supported Gemini Nano model:** checks can run on the device. On a Galaxy S25 Ultra, each rehearsal check took about 8 to 15 seconds in our tests, including a run with no network. In the two-phone test, new checks took about 2 seconds on a Galaxy Z Fold8 and 18 seconds on the S25 Ultra. Availability depends on the device, its software and the installed model. [Supported devices](https://developers.google.com/ml-kit/genai)
- **Without Gemini Nano:** run the rehearsal and live checks with **Allow cloud fallback**. This needs an internet connection. The rehearsal worked this way on a Galaxy Tab S7+. Numbered suggestions in a frozen photo always need a local model, but you can tap or drag to select instead.

## Start with one phone (about 2 minutes)

1. Open **Try the rehearsal**. It doesn't need camera access.
2. If your device doesn't have Gemini Nano, tap **Analysis: On this phone** and choose **Allow cloud fallback**. Google may then process the reduced frames, the subject name and the matched point if you selected a subject in the still.
3. Keep "the runner in the teal top" and tap **Check starting views**. Each result says **ON DEVICE** or **IN CLOUD**.
4. If CrewCam suggests a close view, tap **Apply suggested framing**, then **Check new frames**. If the new views match, you will see **Verified**.
5. Tap **Play both virtual views** to compare them. Then tap **Reset for another take** and try **Keep current views**. If both views stay the same size, CrewCam asks for another check.

This is one device with two virtual views of a generated clip. Model answers can vary, so CrewCam may ask for another check. [How the rehearsal works](REHEARSAL.md)

**Settings → First Finish framing study** is a separate example. Its two views were framed by hand and do not use AI.

## Film with two phones

1. Allow camera access. Open **Crew setup** from the camera name. On A choose **Lead a crew → 2 phones → Open crew**. On B choose **Join a crew → 2 phones → Find crew**. Allow Nearby permissions and confirm that the codes match.
2. Aim both phones at the same subject. Zoom in on both first so CrewCam has room to ask one to widen. On A open **Direction sheet**, enter the subject and tap **Check team framing**. On B tap **I see the subject · Check frame** and confirm.
3. If CrewCam assigns views, tap **Accept cue** on both phones. Adjust as asked, then tap **My shot is ready** on both. Choosing a wider view does not make the AI look for another person. The operator decides what else to include.
4. On A tap **Verify fresh views**, then confirm the new view on B. **Fresh views verified** means both views matched at the time of the check.
5. Tap **Record original** on each phone, then **Stop recording**. **Settings → Play last original** opens that phone's silent MP4. The recordings do not start together.

Each phone starts with **On this phone**. To change only that phone, use **Settings → On this phone → Allow cloud fallback**. Google may then process its reduced full frame, the subject name and the selected point. Nearby shares each framing result, its source and its time with the lead. A member can also turn on **Crew photo on** to share a small check photo. It is off by default.

## Check a live subject with one phone

Allow camera access, enter a subject in **Direction sheet** and tap **Check my frame**. You can also use **Select in photo** to tap or drag around a detail in a frozen image.

If a check fails, keep the whole subject clear and away from the edges, unless you want a close view. Then try again. If the phones disconnect, pair them again and start a new check. [Test records](validation/README.md) · [Build from source](../README.md#build-and-configure)
