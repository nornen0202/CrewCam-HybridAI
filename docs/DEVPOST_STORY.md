# CrewCam

## The problem

Two friends film the same finish line. Both zoom in on the runner, and both miss the friend clapping beside her. They find out only after the moment is gone.

**Value:** CrewCam helps people filming together choose different views before the moment happens. One can stay close while another keeps the scene around them. Each operator keeps their own original.

## What it does

1. Two Android phones pair over Nearby Connections.
2. The lead names one subject, such as "the runner in the teal top".
3. Each phone checks its own camera frame and measures how large the subject appears.
4. CrewCam compares the views and suggests who can hold or change their shot. If it can't assign different views, it asks the crew to adjust and check again.
5. The operators accept, adjust and mark their shots ready. CrewCam then checks new frames. Accepting a suggestion is not enough to pass.
6. Each phone can record its own original.

The one-phone rehearsal uses the same Firebase checks and crew rules on two virtual views of a generated race scene.

## How it uses Firebase AI Logic hybrid inference

A crew is whatever phones your friends brought. Some have Gemini Nano and some don't. Hybrid inference lets CrewCam support both, while each operator controls their own phone.

- **On the phone by default.** Each phone uses `InferenceMode.ONLY_ON_DEVICE`, so its camera frames are not sent to the cloud.
- **In the cloud with consent.** If an operator allows fallback, only that phone uses `InferenceMode.PREFER_ON_DEVICE`. The SDK can use `gemini-3.5-flash-lite` when no local model is available.
- **A visible source.** CrewCam reads `response.inferenceSource` and shows where each successful check ran. It also records the response time and, when available, the model name.
- **Typed on-device output.** CrewCam first asks for the subject's location with `generateObject` and a Kotlin schema. If an available local model can't return typed output, it uses a checked text reply. It can retry an invalid local reply once, in the cloud only if that operator allowed it.
- **Model and app checks.** CrewCam uses `checkStatus()` to find an available local model and can start a download if one is offered. Firebase App Check protects the Firebase calls.

Gemini locates the subject. Tested Kotlin rules turn its size into wide, medium or close and choose different views. CrewCam does not identify a second person. The operator decides what to include in a wider shot.

## What I tested

**Two phones.** A Galaxy Z Fold8 led a crew with a Galaxy S25 Ultra over Nearby Connections. Both started close on the same runner. CrewCam asked the Fold8 to hold and the S25 Ultra to widen. After the zoom changed from 1.82x to 1.0x, Gemini Nano checked new frames on both phones. The Fold8 stayed close, the S25 Ultra was now medium, and both phones showed **Fresh views verified**. The checks took about 2 seconds on the Fold8 and 18 seconds on the S25 Ultra. Each phone then saved an original. One is close on the runner. The other includes the runner and the supporter.

I repeated the same starting setup and accepted both cues, but did not widen the second view. CrewCam asked for another check. These were trials 4 and 5 of five. In two earlier trials, the second phone did not complete its new check, and I have not confirmed why. In another, its subject was too close to the edge. The scene was a generated clip on a monitor, and I operated the phones over USB.

**Offline.** With Wi-Fi and mobile data off, the S25 Ultra verified the one-phone rehearsal on device. Each check took 7.5 to 10.8 seconds.

**Both inference routes.** I ran the race-scene rehearsal on both routes with the signed 1.0.2 build. On a Galaxy S25 Ultra set to on-device only, Gemini Nano completed all four checks in 10.4 to 14.3 seconds each. On a Galaxy Tab S7+ with no local model and cloud fallback allowed, Gemini in the cloud completed all four in 2.0 to 5.0 seconds each. Each completed run followed the suggestion and passed on new frames. View A included the runner and supporter, while view B was close on the runner.

In a 1.0.1 control on the tablet, I kept both views unchanged and CrewCam asked for another check. Each run used one device with two virtual views. The records also include an interrupted tablet run. [Test records](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/validation/README.md)

I generated the race scene with Google Flow.

## What I built during the contest

I started this Firebase entry on November 17, 2026. It reuses framing thresholds, angle allocation and Nearby pairing from my earlier CrewCam prototype. During the contest I added Firebase AI Logic on each camera, cloud consent for each phone, source records, App Check, photo selection and fresh-frame checks. I also built the Android camera interface and the one-phone rehearsal. [Reused and new work](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/PROVENANCE.md)

## Challenges

- **Local models can return different formats.** CrewCam tries typed output first, then checks any text reply. If it can't read the result, it gives no framing cue.
- **Agreeing to move is not proof of a better shot.** CrewCam waits until every operator is ready, then requires newer frames from every camera.

## What I learned

Finding a subject is only the first step. People also need to know what to change, and the app needs to check the new view.

## What's next

I want to let a crew name a second subject for the wider view and help operators start recording together.

## Try it

Start with **Try the rehearsal** on one Android device. If it doesn't have Gemini Nano, choose **Allow cloud fallback** first. [Installation and judging guide](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/JUDGE_GUIDE.md)
