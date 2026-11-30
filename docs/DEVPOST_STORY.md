# CrewCam

## Inspiration

When a graduate lifts her diploma, two relatives can both zoom in and miss the applause beside her. Neither can see what the other is filming. CrewCam gives them a chance to change one shot while the moment is still ahead of them.

**Value:** two or more phones filming the same moment end up with complementary shots, one wide and one closer, instead of two copies of the same angle. Every operator keeps their own original, and no shot is planned in the cloud unless that operator allows it.

## What CrewCam does

Both operators choose the same subject. They can name it, tap a numbered suggestion in a frozen picture or draw around a detail. The lead compares their views and suggests who can hold the wider shot and who can move closer. Each operator can accept or decline. Once they mark ready, every phone checks a fresh frame. When the views match the plan, each phone can record its own original.

## How I built it

CameraX supplies a frame and a sensor timestamp for each camera. Firebase AI Logic asks Gemini Nano 4 on each phone to locate the subject. Kotlin maps its extent to wide, medium or close, checks the edges, and proposes the smallest useful adjustment. The phones exchange results over Nearby Connections.

Hybrid inference is a per-phone choice. Each phone starts in `ONLY_ON_DEVICE` mode, so its frames stay on the phone. If its operator turns on **Allow cloud fallback**, that phone switches to `PREFER_ON_DEVICE` with a named Gemini cloud model, and the SDK routes to the cloud only when the local model is unavailable. The app reads `inferenceSource` from every response and shows whether the answer came from the phone or the cloud. Firebase App Check protects the calls, with Play Integrity in release builds.

I started the Firebase entry on November 17, 2026. An earlier CrewCam prototype contributed framing thresholds, allocation rules and Nearby pairing. I built the per-camera Firebase integration, individual cloud consent, App Check, the fresh-frame crew workflow and source receipts for this entry. [Provenance](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/PROVENANCE.md)

## What I tested

With Wi-Fi and mobile data off, Nano classified the generated test image in 11.959 seconds on a Galaxy S25 Ultra. A separate signed-build test allowed cloud fallback and requested an unavailable stable model. Firebase returned a cloud answer in 4.0 seconds. [Device measurements](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/validation/2026-11-19/README.md)

In a controlled two-phone test, a Galaxy S25 Ultra and a Z Fold8 initially both reported wide shots. The lead held its shot and the Fold8 operator zoomed in. Both phones checked new frames, verified wide and medium, and saved their own originals. In a matched test with no zoom change the app asked for another adjustment. A Windows PC operated the phone controls through USB during production. Nearby carried the camera observations. [Paired trial and control](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/validation/2026-11-28/README.md)

For the graduation film, a Galaxy Tab replayed an original Google Flow scene. Both phones returned local observations. One warned about the frame edge, so I composed the filming angles manually. A one-phone rehearsal is also available to judges. It runs two virtual views through the same role policy. [Graduation evidence](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/validation/2026-11-29/README.md) · [Rehearsal](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/REHEARSAL.md)

I also filmed a staged finish line with the two phone cameras. One view follows the runner and the other catches the applause. In the signed 0.5 app, both phones recognized the race bib on device and the crew received a prompt to widen one view. In a later check a phone missed the visible bib. The signed build is available to the judging group through Firebase App Distribution. [Two-phone results and tester download](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/validation/2026-11-29/final-candidate.md)

## Challenges I ran into

- **Malformed local answers.** On version 0.3 the Fold8's on-device model sometimes returned output the app could not parse, so a rover check needed an authorized cloud retry. Version 0.4 moved to Firebase's structured-output API for on-device framing, and the same phone then classified the rover locally. [Same-device comparison](https://github.com/nornen0202/CrewCam-HybridAI/blob/main/docs/validation/2026-11-29/README.md)
- **Different local fallbacks per phone.** The S25 Ultra's on-device text fallback returned a single observation wrapped in an array. Version 0.4.2 accepts exactly one complete observation in that shape and still rejects ambiguous replies.
- **Orientation.** An earlier S25 Ultra rover take came out upside down while the Fold8's take was upright. Version 0.5 tracks display rotation and shares one CameraX viewport between preview, analysis and recording.
- **Never reporting a stale success.** A pass only counts when every phone checks a newer frame under the current round, so a disconnect or a new run clears earlier verdicts.

## Accomplishments that I'm proud of

- Every inference shows the route that actually ran. The receipts link the local, cloud and automatic-fallback results to the exact signed APK.
- A real two-phone round went from duplicate wide shots to a verified wide and medium pair, and a matched control without the move was correctly rejected.
- I downloaded the signed 0.5 build through the judges' tester email and its SHA-256 matched the release.

## What I learned

A phone can correctly identify a subject while its best framing is still uncertain. In that case CrewCam explains what needs another look. The distinction mattered in the field when both phones recognized a graduate but one reported insufficient room at the frame edge.

## What comes next

The next comparison measures how often an entire action stays visible when operators use CrewCam, film unassisted or agree on wide and close shots verbally. The current tests measure framing at the moment of each check.
