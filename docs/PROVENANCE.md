# Source and asset provenance

The Firebase contest entry began on November 17, 2026. The individual entrant’s earlier CrewCam prototype had a repository by November 12 and an Android source import on November 13. This entry uses a separate Android package and repository.

| Origin | Contribution to the entry |
| --- | --- |
| Earlier CrewCam prototype | Subject-extent thresholds, angle allocation, Nearby pairing topology and camera identities, and the Gradle wrapper. The connection code uses a dedicated service ID. |
| Firebase contest work | Firebase AI Logic inference on each camera, per-phone cloud consent, receipts for the actual inference source, App Check, on-device photo reference selection, the camera interface, and the crew’s fresh-frame verification workflow. |

## First Finish

The entrant created a five-second film of a fictional finish line in Google Flow. In the First Finish study, both virtual views use the same source frame. An authored crop follows the runner, and a wider authored crop holds the runner and the supporter. The source is 1280 × 720 at 24 fps. Its SHA-256 is `1682653b666f30846c4612691300484771f2fc6a72414788cfbcee81a9a621b9`.

Tests with this scene are listed with their builds and devices in the [test records](validation/README.md).

The camera interface uses the entrant’s editable viewfinder and direction-sheet layouts. The implementation renders Android controls over live CameraX input. The design file contains a still preview for comparing layouts. [Editable camera designs](https://www.figma.com/design/uyO3qSe1tKZZNoQTAKofuT)

The [final demo video](https://www.youtube.com/watch?v=qBPc_sNV5SY) uses English titles, English captions and narration synthesized with Gemini TTS. The narration is not a recording of a person, and the video has no music. An earlier demo used a score, “After the Line”, which was composed and synthesized from oscillators and percussion envelopes. That score contains no sampled performance or recorded crowd audio. Segoe UI, Georgia and Consolas appear as rasterized text in the video or stills. Font files are not embedded. [Microsoft’s guidance on video captions and graphics](https://learn.microsoft.com/en-us/typography/fonts/font-faq)

## Android rehearsal

The rehearsal opens with the First Finish clip above, which is included in Git. It feeds two virtual crops from that clip into the framing workflow. Operators can also open a local MP4 through Android’s document picker. Earlier builds opened with a generated first-birthday clip that stays outside Git.

## Licenses

The entrant recorded the right to publish the inherited components under Apache-2.0. The repository’s Apache-2.0 license covers its source. Firebase Android SDKs, Google Play services Nearby, AndroidX CameraX, Kotlin, Gradle and Android build tools retain their respective licenses. The Flow scene, rehearsal movie and camera originals are separate assets. Device configuration, signing material and development tokens stay outside public Git. [Apache-2.0 license](../LICENSE)
