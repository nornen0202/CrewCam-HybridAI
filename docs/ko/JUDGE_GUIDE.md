# CrewCam 사용해 보기

> 심사용 원문은 [영문 심사 가이드](../JUDGE_GUIDE.md)입니다. 앱 화면이 영어이므로 버튼 이름도 영어로 적었습니다.

## 설치

Devpost 양식의 테스트 빌드 링크를 열고, Android에서 쓰는 Google 계정으로 **CrewCam Hackathon Judges** 그룹에 가입하세요. 기기에서 Firebase 배포 이메일을 열고 **CrewCam Hybrid 1.0.2-hybrid (10)**를 설치합니다. 앱은 무료입니다. 패키지는 `com.galaxycrew.crewcam.hybrid`이고, 서명된 APK의 SHA-256은 `7cde3a35ae6cc52bc277c1100a29976beeab427fa86129b40aeaa2b91d98874c`입니다.

## 어떤 기기에서 쓸 수 있나요?

- **지원되는 Gemini Nano 모델이 있는 기기:** 온디바이스로 확인할 수 있습니다. S25 Ultra에서 시험했을 때는 인터넷을 끈 시험을 포함해 리허설 확인 한 번에 약 8~15초 걸렸습니다. 두 폰 시험의 새 프레임 확인은 Fold8에서 약 2초, S25 Ultra에서 약 18초 걸렸습니다. 기기, 소프트웨어, 설치된 모델에 따라 다릅니다. [지원 기기](https://developers.google.com/ml-kit/genai)
- **Gemini Nano가 없는 기기:** **Allow cloud fallback**을 선택하면 리허설과 실시간 확인을 할 수 있습니다. 인터넷이 필요합니다. 리허설은 Galaxy Tab S7+에서 확인했습니다. 사진 속 번호 후보에는 로컬 모델이 꼭 필요하지만, 탭하거나 드래그해 피사체를 고를 수 있습니다.

## 한 기기로 시작하기(약 2분)

1. **Try the rehearsal**을 엽니다. 카메라 권한은 필요 없습니다.
2. Gemini Nano가 없다면 **Analysis: On this phone**을 누르고 **Allow cloud fallback**을 선택합니다. Google이 축소된 화면과 피사체 이름을 처리할 수 있습니다. 정지 화면에서 피사체를 골랐다면 일치한 지점도 처리할 수 있습니다.
3. "the runner in the teal top"을 그대로 두고 **Check starting views**를 누릅니다. 결과마다 **ON DEVICE** 또는 **IN CLOUD**가 표시됩니다.
4. 더 가까운 구도를 제안하면 **Apply suggested framing**과 **Check new frames**를 차례로 누릅니다. 새 화면이 제안과 맞으면 **Verified**가 나옵니다.
5. **Play both virtual views**로 두 화면을 비교합니다. **Reset for another take**를 누르고 **Keep current views**도 시험해 보세요. 두 화면의 구도 크기가 여전히 같으면 다시 확인하라는 안내가 나옵니다.

한 기기에서 생성 영상 하나를 두 가상 화면으로 보여 주는 시험입니다. 모델의 응답에 따라 다시 확인하라는 안내가 나올 수 있습니다. **Settings → First Finish framing study**는 사람이 구도를 정한 별도 예시이며 AI를 쓰지 않습니다.

## 두 폰으로 촬영하기

1. 카메라 권한을 허용하고, 카메라 이름을 눌러 **Crew setup**을 엽니다. A에서는 **Lead a crew → 2 phones → Open crew**를, B에서는 **Join a crew → 2 phones → Find crew**를 선택합니다. Nearby 권한을 허용하고, 두 폰의 코드가 같은지 확인합니다.
2. 같은 피사체를 비춥니다. 나중에 화면을 넓힐 수 있게 먼저 두 폰을 확대합니다. A의 **Direction sheet**에 피사체를 입력하고 **Check team framing**을 누릅니다. B에서는 **I see the subject · Check frame**을 누르고 확인합니다.
3. 구도가 배정되면 두 폰에서 **Accept cue**를 누릅니다. 안내대로 조정한 다음, 두 폰에서 **My shot is ready**를 누릅니다. AI는 다른 사람을 찾지 않습니다. 넓은 화면에 무엇을 더 담을지는 촬영자가 정합니다.
4. A에서 **Verify fresh views**를 누르고, B에서도 새 화면을 확인합니다. **Fresh views verified**는 확인한 순간에 두 화면이 제안과 맞았다는 뜻입니다.
5. 각 폰에서 **Record original**을 누르고, 끝나면 **Stop recording**을 누릅니다. **Settings → Play last original**에서 그 폰의 무음 MP4를 볼 수 있습니다. 두 폰의 녹화가 자동으로 함께 시작되지는 않습니다.

각 폰은 **On this phone**으로 시작합니다. **Settings → On this phone → Allow cloud fallback**을 선택하면 그 폰에만 적용됩니다. Google이 그 폰의 축소된 전체 화면, 피사체 이름, 선택한 지점을 처리할 수 있습니다. Nearby는 판정, 처리 위치, 확인 시간을 리드 폰에 보냅니다. 참가한 폰에서 **Crew photo on**을 켜면 작은 확인 사진도 보냅니다. 기본값은 꺼짐입니다.

## 폰 한 대로 실제 피사체 확인하기

카메라 권한을 허용하고 **Direction sheet**에 피사체를 입력한 다음, **Check my frame**을 누릅니다. **Select in photo**로 화면을 멈추고 탭하거나 드래그해 피사체를 고를 수도 있습니다.

확인에 실패하면 피사체 전체가 잘 보이게 하고 화면 끝에서 떨어뜨린 뒤 다시 시도하세요. 가까운 구도를 원할 때는 일부가 잘려도 됩니다. 연결이 끊기면 다시 연결하고 새로 확인합니다. [시험 기록(영어)](../validation/README.md)
