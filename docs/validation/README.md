# Test records

Each record names the build and device it used. These are small, controlled trials, not success rates.

## Two phones with 1.0.2 on November 30, 2026

A Galaxy Z Fold8 (A, lead) and a Galaxy S25 Ultra (B) filmed a Google Flow clip on a PC monitor. Both ran `1.0.2-hybrid (10)`, paired over Nearby and kept the default **On this phone** route. We operated the apps over USB. The clip was paused near 0.25 seconds for the checks and played while the trial 4 originals were recorded.

| Trial | What happened | New frames (A / B) | Result |
| --- | --- | --- | --- |
| 1 | CrewCam asked A to hold and B to widen. B went from 1.35x to 0.74x | B's check did not complete | Failed, cause not confirmed |
| 2 | B's subject was near the frame edge in the first check | None | Asked for another check |
| 3 | Same cue. B went from 1.48x to about 0.81x | B's check did not complete | Failed, cause not confirmed |
| **4** | Same cue. B went from 1.82x to 1.0x. The scene was shown at 83% size | **Close / Medium** | **Verified on both phones, originals saved** |
| 5, control | Same scene and starting zoom as trial 4. Roles accepted, B not moved | Close / Close | Asked for another check |

In trials 4 and 5, every new-frame check returned `ON_DEVICE`. Checks on new frames took about 2 seconds on the Fold8 and 18 seconds on the S25 Ultra. In trial 4, A's original is close on the runner, and B's includes the runner and supporter. Both phones recorded separately. CrewCam checked only the framing of the named subject. It did not identify the supporter or track anyone during recording.

A later solo check on the S25 Ultra at 0.74x completed and reported a medium view, so the zoom level alone does not explain trials 1 and 3. Their cause is still unknown. These results are not a success rate. [Trial data](two-phone-1.0.2.json)

![Frames from the two trial 4 originals, cropped to remove the monitor's edges. A is close on the runner. B includes the runner and supporter](../images/two-phone-originals.jpg)

## Race-scene rehearsals on November 30, 2026

Each run used one device and two virtual views of the same clip, which was generated with Google Flow. The subject was "the runner in the teal top". We operated the app over USB. The tested APKs were installed on the devices listed for them, and the installed files had the hashes below.

- `1.0.1-hybrid (9)`: `312ebf37035e8cf46b84987caec819b1c20523047b0ef585737fa4b3852e56ef`
- `1.0.2-hybrid (10)`: `7cde3a35ae6cc52bc277c1100a29976beeab427fa86129b40aeaa2b91d98874c`

| Run | Build | Device | Choice | Where checks ran | New frames (A / B) | Time per check | Result |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `4604fce7` | 1.0.1 | Tab S7+ | Apply | Cloud | Medium / Close | 2.3–4.9 s | Verified |
| `a8426d21` | 1.0.1 | Tab S7+ | Keep | Cloud | Medium / Medium | 2.0–4.7 s | Asked for another check |
| `e3e72c84` | 1.0.1 | Tab S7+ | Apply | Cloud | Medium / Close | 2.6–4.2 s | Verified |
| `5598477f` | 1.0.1 | S25 Ultra | Apply | On device | Medium / Close | 11.4–15.0 s | Verified |
| `bd3f8923` | 1.0.2 | S25 Ultra | Apply | On device | Medium / Close | 10.4–14.3 s | Verified |
| `929ec08d` | 1.0.2 | Tab S7+ | None | Cloud | None | 8.2 s (A) | Interrupted |
| `36d90d39` | 1.0.2 | Tab S7+ | Apply | Cloud | Medium / Close | 2.0–5.0 s | Verified |
| `2535b226` | 1.0.2 | S25 Ultra, **no network** | Apply | On device | Medium / Close | 7.5–10.8 s | Verified |

In each completed run, both starting views were medium. In each verified run, view A included the runner and supporter, and view B was close on the runner. The starting check used the frame nearest 0.25 seconds. In completed runs, the later check used the frame nearest 0.75 seconds.

- **Galaxy S25 Ultra (SM-S938N):** runs used on-device only mode and `nano-v4-fast`. The typed requests failed in the 1.0.1 run, and the checked text format was used. Output modes for all runs are in the data.
- **Galaxy Tab S7+ (SM-T975N):** no local model was available. With cloud fallback allowed, completed checks used `gemini-3.5-flash-lite`.
- **No network:** Wi-Fi and mobile data were off for run `2535b226`. A connection test failed before and after it.
- **Interrupted run:** the test automation looked for the next button before the starting check finished, so we restarted. It is not counted as a pass or a retry.

Version 1.0.2 also restores the framing cue and check button in landscape when the direction sheet is closed. We confirmed both on the S25 Ultra. [Run data](rehearsals.json)

## 0.5 race-bib checks on two phones

On November 29, a Galaxy S25 Ultra and a Galaxy Z Fold8 ran two separate checks of the runner's race bib in the signed `0.5-hybrid (7)` build. In the first, both phones returned `ON_DEVICE` and the app reported two tight views. In the second, camera B did not locate the bib. Both ended before anyone accepted a role. Since 1.0.1, the message shown when roles cannot be assigned names the framing the cameras reported. The final framing values from the first check were not kept, so we have not confirmed that the old message caused its result. [Run data](first-finish.json)
