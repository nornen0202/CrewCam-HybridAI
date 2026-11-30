# CrewCam 사용해 보기 (심사 가이드 한국어판)

> 심사위원용 원문은 영문 [JUDGE_GUIDE.md](../JUDGE_GUIDE.md)입니다. 앱 화면이 영어이므로 버튼 이름은 영어 그대로 적었습니다.

**Devpost 심사 양식의 테스트 빌드 링크를 열고 `CrewCam Hybrid 0.5-hybrid (7)`을 찾으세요.** Android에서 쓸 수 있는 Google 계정으로 CrewCam Hackathon Judges 그룹에 참여합니다. 그 기기에서 버전 0.5 Firebase 이메일을 열고 **Download the latest build**를 누릅니다. 앱은 무료입니다. 서명된 APK의 SHA-256은 `405a45b6b96907d6c610b78e6971971ac99cc6d7ca40431e140ab7d26e463300`입니다. [0.5 빌드 기록](../validation/2026-11-29/final-candidate.md)

## 필요한 폰

온디바이스 기능을 모두 쓰려면 Firebase AI Logic 온디바이스 SDK에서 Gemini Nano를 지원하는 Android 폰(예: Galaxy S25 Ultra, Z Fold8)이 필요합니다. [지원 기기](https://developers.google.com/ml-kit/genai)

로컬 모델이 없는 폰에서도 다음은 동작합니다.

- **Settings → Sample checks**의 **Cloud sample**, **Local-first sample**, **Stable-model fallback sample**. 로컬 우선 샘플은 자동으로 클라우드로 넘어가고, 결과에 출처가 **IN CLOUD**로 표시됩니다.
- **On this phone → Allow cloud fallback**을 선택한 뒤의 라이브 카메라 확인.
- **Select in photo**에서 탭이나 드래그로 피사체 지정.

다음은 온디바이스 모델이 필요합니다: **Try the rehearsal**, **On-device sample**, **Select in photo**의 번호 후보. 로컬 전용 요청은 프레임을 클라우드로 보내지 않으므로, 미지원 폰에서는 클라우드로 넘어가지 않고 결과 없이 끝납니다.

## 1분 샘플

**Settings → Sample checks**를 엽니다. 테스트 입력은 폰에서 그린 주황색 공 그림이라 카메라가 필요 없습니다.

1. **On-device sample**은 로컬 전용 응답을 요청합니다. 성공하면 출처가 **ON DEVICE**로 표시됩니다.
2. **Local-first sample**은 폰을 우선하고 클라우드로 폴백합니다. 사진 아래 출처를 확인하세요.
3. **Cloud sample**은 클라우드를 직접 요청합니다.
4. **Stable-model fallback sample**은 stable 온디바이스 모델 범주를 고릅니다. 폰에서 쓸 수 없으면 SDK가 자동으로 클라우드를 쓰고 그 사실을 표시합니다.

추가 클라우드 테스트 세 개가 결과가 알려진 미디엄 공, 클로즈 공, 빈 테이블을 확인합니다. **Model setup and other checks**의 **Check preview model availability**는 Firebase가 보는 모델 범주를 보여 주고, **Prepare local model**은 AICore가 다운로드 가능하다고 하면 다운로드를 시작합니다. [AICore 프리뷰](https://developers.google.com/ml-kit/genai/aicore-dev-preview)

## 폰 한 대로 리허설

첫 카메라 권한 화면의 **Try the rehearsal**, 또는 카메라를 켠 뒤 **Settings → Try the rehearsal**로 시작합니다. 폰 한 대가 내장된 생성 영상을 두 개의 가상 카메라로 재생하고, 각각 따로 온디바이스 요청을 보내며, 실제 크루와 같은 역할 배분과 재확인 정책을 거칩니다. **Keep current views**와 **Apply suggested framing**을 비교한 뒤 **Check new frames**를 누르세요. [리허설 상세](../REHEARSAL.md)

## 라이브 피사체 촬영

카메라 권한을 허용하고 후면 카메라로 개인 정보가 없는 소품을 비춥니다. 피사체를 구체적으로 입력하거나, **Select in photo**로 화면을 멈춘 뒤 번호 상자를 탭하거나 디테일을 드래그하고 **Use selection**을 누릅니다. **Check my frame**을 누르면 구도, SDK가 실제로 쓴 출처, 확인 시각이 나옵니다. 공개되거나 연출된 피사체라면 **On this phone → Allow cloud fallback**을 고를 수 있습니다. **Record original → Stop recording** 후 **Settings → Play last original**로 저장된 무음 영상을 엽니다.

## 폰 두 대 페어링

1. 카메라 A에서 **Crew setup → Lead a crew → 2 phones**, 카메라 B에서 **Crew setup → Join a crew → 2 phones**를 고릅니다. Nearby 권한을 허용하고 같은 페어링 숫자를 확인합니다.
2. 두 카메라를 같은 소품에 맞춥니다. A에서 설명을 입력하고 **Check team framing**을 시작합니다. B는 보이는 피사체를 확인합니다. 각 폰은 자기 클라우드 설정으로 따로 추론을 요청합니다.
3. 각 폰에서 제안을 읽고 수락합니다. 요청받은 만큼만 조정하고 각 폰에서 **My shot is ready**를 누릅니다. A에서 **Verify fresh views**를 누르고 B에서 후속 확인을 승인합니다.
4. 두 폰에서 녹화하고 각각 멈춘 뒤 파일을 재생합니다. 앱은 녹화 전에 구도를 확인하며, 셔터를 동기화하지는 않습니다.

멤버는 **Crew photo on**을 켜서 리더에게 작은 확인 사진을 보낼 수 있습니다. 기본값은 꺼짐이며 클라우드 분석과는 별개입니다.

## 문제가 생기면

연결이 끊기면 다시 페어링하고 새 확인을 시작하세요. 피사체가 불확실하면 피사체 전체가 보이게 구도를 바꾼 뒤 다시 시도하세요. 로컬 모델을 쓸 수 없으면 **Model setup and other checks**에서 프리뷰 범주를 확인하거나 클라우드 폴백을 허용하세요.
