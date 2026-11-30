# CrewCam / First Finish

At a finish line, the runner looks up just as a friend starts clapping. Two people can film the race and still come home with the same shot. CrewCam gives the camera operators a chance to change that while the moment is still ahead of them.

## What it does

In a live crew, the operators pick a shared subject. They can type its name, tap an on-device candidate box, or drag around a detail in a frozen frame. Each phone checks its own camera frame with Firebase AI Logic. The phones share their observations over Nearby Connections, and CrewCam uses the size of the subject and the frame edges to suggest which camera should hold or change its framing. Each operator can respond to the suggestion and ask the crew to check fresh frames. Each camera records its own original.

The camera view keeps the subject, zoom and record control together. Opening the direction sheet reveals the instructions and crew controls beside the preview in landscape or below it in portrait. Each phone starts with local analysis and its operator can allow cloud fallback. The app shows which route actually ran.

## Try First Finish

First Finish is a shot study you can play on one Android device. One view follows the runner’s face and race bib. The other stays with the supporter’s expression and clapping hands. The app plays two authored crops of one generated movie at the same source time. You can see the difference without setting up two phones.

## What happened on two phones

In an earlier live test of build 0.5 on a Galaxy S25 Ultra and Galaxy Z Fold8, both cameras reported on-device results for the race bib. CrewCam asked one operator to widen because both views were tight. In a separate check after a zoom change, camera B reported it could not locate the bib. Both checks ended before either operator accepted an assignment.

## What I built during the contest

I adapted my earlier CrewCam prototype’s framing rules, angle allocation and Nearby pairing. During the hackathon I built the Android Firebase integration, per-phone cloud consent, inference route reporting, fresh-frame verification and the native camera and rehearsal interfaces.

[Android judging guide](JUDGE_GUIDE.md) · [Sources and licenses](PROVENANCE.md)
