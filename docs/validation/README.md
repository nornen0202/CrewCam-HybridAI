# Test records

Each record names the build and device it used. These are small, controlled trials, not success rates.

## 1.0.1 rehearsal with cloud fallback

November 30, 2026. Galaxy Tab S7+ (SM-T975N) with no local model available. We ran the signed `1.0.1-hybrid (9)` APK (SHA-256 `312ebf37035e8cf46b84987caec819b1c20523047b0ef585737fa4b3852e56ef`) and confirmed that the installed APK had the same hash. The rehearsal used one device, two virtual views and one clip generated with Google Flow. We operated the app over USB. The subject was "the runner in the teal top", and the operator allowed cloud fallback.

| Run | Choice | First check (A / B) | New frames (A / B) | Result |
| --- | --- | --- | --- | --- |
| `4604fce7` | Apply suggestion | Medium / Medium | Medium / Close | Verified |
| `a8426d21` | Keep both views | Medium / Medium | Medium / Medium | Asked for another check |
| `e3e72c84` | Apply suggestion | Medium / Medium | Medium / Close | Verified |

All 12 checks returned `IN_CLOUD` from `gemini-3.5-flash-lite` in 2.0 to 4.9 seconds. Both first checks used the full frame nearest 0.25 seconds, and both new checks used the frame nearest 0.75 seconds. In the verified runs, view A included the runner and the supporter, and view B was close on the runner. [Run data](rehearsal-1.0.1.json)

## 0.5 race-bib checks on two phones

On November 29, a Galaxy S25 Ultra and a Galaxy Z Fold8 ran two separate checks of the runner's race bib in the signed `0.5-hybrid (7)` build. In the first, both phones returned `ON_DEVICE` and the app reported two tight views. In the second, camera B did not locate the bib. Both ended before anyone accepted a role. Version 1.0.1 changed the message shown when roles cannot be assigned. The final framing values from the first check were not kept, so we have not confirmed that the old message caused its result. [Run data](first-finish.json)
