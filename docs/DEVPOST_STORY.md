# CrewCam

## Inspiration

When a graduate lifts her diploma, two relatives can both zoom in and miss the applause beside her. Neither can see what the other is filming. CrewCam gives them a chance to change one shot while the moment is still ahead of them.

## What CrewCam does

Both operators choose the same subject. They can name it, tap a numbered suggestion in a frozen picture or draw around a detail. The lead compares their views and suggests who can hold the wider shot and who can move closer. Each operator can accept or decline. Once they mark ready, every phone checks a fresh frame. When the views match the plan, each phone can record its own original.

## How I built it

CameraX supplies a frame and a sensor timestamp for each camera. Firebase AI Logic asks Gemini Nano 4 on each phone to locate the subject. Kotlin maps its extent to wide, medium or close, checks the edges, and proposes the smallest useful adjustment. Each phone starts in local-only mode. Its operator can allow Gemini in the cloud to handle a request. The response identifies the route that actually ran. The phones exchange results over Nearby Connections.

I started the Firebase entry on November 17, 2026. An earlier CrewCam prototype contributed framing thresholds, allocation rules and Nearby pairing. I built the per-camera Firebase integration, individual cloud consent, App Check, the fresh-frame crew workflow and source receipts for this entry.

## What I tested

With Wi-Fi and mobile data off, Nano classified the generated test image in 11.959 seconds on a Galaxy S25 Ultra. A separate signed-build test allowed cloud fallback and requested an unavailable stable model. Firebase returned a cloud answer in 4.0 seconds. [Device measurements](validation/2026-11-19/README.md)

In a controlled two-phone test, a Galaxy S25 Ultra and a Z Fold8 initially both reported wide shots. The lead held its shot and the Fold8 operator zoomed in. Both phones checked new frames, verified wide and medium, and saved their own originals. In a matched test with no zoom change the app asked for another adjustment. A Windows PC operated the phone controls through USB during production. Nearby carried the camera observations. [Paired trial and control](validation/2026-11-28/README.md)

For the graduation film, a Galaxy Tab replayed an original Google Flow scene. Both phones returned local observations. One warned about the frame edge, so we composed the filming angles manually. A one-phone rehearsal is also available to judges. It runs two virtual views through the same role policy. [Graduation evidence](validation/2026-11-29/README.md) · [Rehearsal](REHEARSAL.md)

We also filmed a staged finish line with the two phone cameras. One view follows the runner and the other catches the applause. In the signed 0.5 app, both phones recognized the race bib on device and the crew received a prompt to widen one view. In a later check a phone missed the visible bib. The signed build is available to the judging group through Firebase App Distribution. [Two-phone results and tester download](validation/2026-11-29/final-candidate.md)

## What I learned

A phone can correctly identify a subject while its best framing is still uncertain. In that case CrewCam explains what needs another look. The distinction mattered in the field when both phones recognized a graduate but one reported insufficient room at the frame edge.

## What comes next

The next comparison measures how often an entire action stays visible when operators use CrewCam, film unassisted or agree on wide and close shots verbally. The current tests measure framing at the moment of each check.
