# CrewCam (한국어)

> 해커톤 심사와 Devpost 제출은 영어 문서를 기준으로 합니다. 이 폴더는 같은 내용을 한국어로 옮긴 참고용 문서입니다. [English README](../../README.md)

졸업생이 졸업장을 들어 올릴 때 두 친척이 모두 줌인하면, 옆에서 박수 치는 가족을 놓칩니다. CrewCam은 그 순간이 오기 전에 각 폰의 화면을 확인합니다. 누가 넓은 샷을 유지하고 누가 더 다가갈지 촬영자에게 알려 줍니다. 조정한 뒤에는 각 폰이 새 프레임을 다시 확인합니다. 각 촬영자는 자기 원본 영상을 그대로 가집니다.

**왜 중요한가:** 같은 순간을 찍는 폰들이 같은 각도의 영상 두 개 대신, 하나는 넓고 하나는 가까운 서로 보완되는 영상을 얻습니다. Firebase AI Logic을 통해 각 폰의 Gemini Nano 4가 구도를 확인하며, 촬영자가 허용한 폰만 클라우드를 씁니다.

## 문서 안내

| 문서 | 한국어판 | 영어 원문 |
| --- | --- | --- |
| Devpost 스토리 | [DEVPOST_STORY.md](DEVPOST_STORY.md) | [DEVPOST_STORY.md](../DEVPOST_STORY.md) |
| 심사 가이드 | [JUDGE_GUIDE.md](JUDGE_GUIDE.md) | [JUDGE_GUIDE.md](../JUDGE_GUIDE.md) |
| 리허설 | 영어만 있음 | [REHEARSAL.md](../REHEARSAL.md) |
| 출처와 재사용 코드 | 영어만 있음 | [PROVENANCE.md](../PROVENANCE.md) |
| 출품 계획과 공식 규칙 | 영어만 있음 | [ENTRY_PLAN.md](../ENTRY_PLAN.md) |

## Android에서 사용해 보기

**버전 0.5가 Firebase 심사위원 그룹에 배포되어 있습니다.** Galaxy S25 Ultra에서 테스터 이메일로 빌드 7을 내려받았고, SHA-256이 서명된 APK와 일치함을 확인했습니다. 새 카메라 화면은 구도 확인 버튼과 녹화 버튼을 항상 보이게 유지합니다. **Settings**에서 폰 한 대 리허설, 저장된 원본, 샘플 확인을 열 수 있습니다. **Crew setup**에서 단독 폰, 리더, 멤버를 고릅니다. [0.5 빌드와 현장 기록](../validation/2026-11-29/final-candidate.md)

1. **CrewCam Hybrid**를 엽니다. **Try the rehearsal**은 로컬 영상과 두 개의 가상 크롭을 씁니다. **Settings → Sample checks**는 폰에서 주황색 공을 그려 테스트합니다. 둘 다 카메라나 Nearby 권한 없이 시작됩니다. 로컬 모델이 없는 폰에서는 클라우드 샘플과 로컬 우선 샘플을 쓰거나 클라우드 폴백을 허용하세요. 실제 장면을 찍으려면 **Enable camera**를 누릅니다.
2. 피사체 이름을 입력합니다. **Select in photo**는 현재 카메라 화면을 멈춥니다. 감지된 후보를 탭하거나 디테일을 드래그한 뒤 **Use selection**을 누릅니다. **Check my frame**은 이후의 전체 프레임에서 그 기준을 찾습니다. 모델이 찾은 상자는 일치한 지점과 맞아야 하며, 기준이 모호하거나 방향이 바뀌거나 상자가 어긋나면 다시 선택하라고 안내합니다.
3. 크루로 찍을 때는 리더가 **Crew setup → Lead a crew**를 열고, 다른 폰은 **Join a crew**와 같은 총 대수를 고릅니다. 양쪽에서 같은 Nearby 숫자를 확인합니다. 각 카메라는 자기 클라우드 설정을 가지며, 관측값을 공유하기 전에 직접 피사체를 봅니다.
4. 리더가 피사체를 입력하고 **Check team framing**을 누릅니다. 각 멤버가 피사체를 확인하고 자기 구도를 확인합니다. 각 폰에서 제안을 수락하거나 거절하고, 구도를 조정한 뒤 **My shot is ready**를 누릅니다. 리더가 **Verify fresh views**를 누르면 다른 폰들이 새 화면을 확인합니다. 새 관측값이 서로 다른 배정 각도와 일치해야 통과합니다.
5. **Record original**과 **Stop recording**은 각 폰에 무음 MP4를 저장합니다. Android 10 이상에서는 갤러리의 Movies/CrewCam이나 **Play last original**로 엽니다. 녹화는 각 카메라의 로컬 시계를 쓰며 타임코드 동기화는 가정하지 않습니다.

기본값은 **On this phone**입니다. **Allow cloud fallback**을 켜면 그 폰의 축소된 전체 프레임, 피사체 텍스트, 선택한 경우 일치 지점을 Google이 처리하도록 허용합니다. Nearby는 구도, 출처, 시각을 리더에게 보냅니다. 멤버는 **Crew photo on**을 따로 켜서 긴 변 192픽셀 이하의 JPEG를 확인 결과와 함께 보낼 수 있으며, 기본값은 꺼짐입니다.

## 빌드와 설정

JDK 17 또는 21, Android SDK 플랫폼 35와 빌드 도구 35.0.0, 저장소에 포함된 Gradle 8.9 래퍼를 씁니다. `com.galaxycrew.crewcam.hybrid`를 Firebase 프로젝트에 등록하고, Gemini Developer API로 Firebase AI Logic과 App Check를 켭니다. Android 클라이언트 설정을 `app/google-services.json`으로 저장합니다(Git에서 제외됨). 이 파일 없이도 소스를 빌드하고 정책 테스트를 돌릴 수 있지만, 실제 추론에는 진짜 Firebase 앱이 필요합니다.

```sh
bash scripts/build-local.sh :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

자세한 빌드 옵션, App Check 디버그 토큰 등록, 구현 검증 방법은 [영어 README](../../README.md#build-and-configure)를 참고하세요.

## 구현 위치

Firebase AI Logic 호출은 [HybridInference.kt](../../app/src/main/java/com/galaxycrew/crewcam/HybridInference.kt)에 있습니다. [TeamRound.kt](../../app/src/main/java/com/galaxycrew/crewcam/TeamRound.kt)는 각 카메라의 프레임 순서, 수락한 역할, 관측된 구도를 확인합니다. 새 실행을 시작하면 진행 중이던 배정은 무효가 됩니다.

[라이선스 (Apache-2.0)](../../LICENSE)
