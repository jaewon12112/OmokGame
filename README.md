# 오목조목

폭죽이 터지는 특별한 오목 게임. Java Swing으로 만든 데스크톱 오목 게임으로, 2인 대전과 난이도별 AI 대전, 리플레이, 랭킹, 업적 기능을 제공합니다.

<p align="center">
  <img src="docs/images/start.png" width="600" alt="시작 화면">
</p>

## 스크린샷

| 승리 연출 (클래식 테마) | AI 대전 (다크 테마) |
| :---: | :---: |
| <img src="docs/images/win.png" width="420" alt="승리 시 폭죽과 콤보 효과"> | <img src="docs/images/ai_dark.png" width="420" alt="다크 테마 AI 대전"> |

## 주요 기능

### 게임 모드
- **2인 대전**: 한 컴퓨터에서 두 플레이어가 번갈아 착수
- **AI 대전**: 플레이어가 흑, AI가 백을 잡고 대국

### AI 난이도
| 난이도 | 동작 방식 |
| --- | --- |
| 하 (쉬움) | 30% 확률로 상대 4목 방어, 30% 확률로 자신의 3목 공격, 나머지는 중앙 근처 랜덤 착수 |
| 중 (보통) | 승리 > 4목 방어 > 4목 공격 > 열린 3목 방어 > 3목 공격 순의 우선순위 + 위치 평가 함수 |
| 상 (어려움) | 즉시 승리/방어, 4목, 쌍삼 탐색 후 미니맥스 + 알파베타 가지치기(깊이 3) |

### 게임 플레이
- 15 x 15 바둑판, 좌표 표시와 마지막 착수 위치 강조
- 마우스 호버 시 착수 미리보기
- 턴당 30초 제한 시간 (초과 시 턴이 상대에게 넘어감)
- 무르기 / 다시하기, 일시정지
- 3목 또는 4목을 만들면 **콤보** 이펙트
- 5목 완성 시 승리 라인 표시와 **폭죽** 애니메이션
- 오른쪽 패널에 착수 이력 표시

### 테마
- 클래식 / 모던 / 다크

### 기록
- **저장 / 불러오기**: 진행 중인 대국을 파일로 저장하고 이어서 진행
- **리플레이**: 대국이 끝나면 `replays/` 폴더에 자동 저장되며, 한 수씩 넘겨보거나 자동재생 가능
- **랭킹**: 플레이어별 승리 횟수(흑/백 구분)와 최대 연승
- **업적**: 첫 승리, 10게임 달성, 3연승, 5연승 마스터, 10연승 레전드

> 랭킹과 업적은 프로그램 실행 중에만 유지되며, 종료하면 초기화됩니다.

## 실행 방법

### 요구 사항
- JDK 8 이상

### 빌드 및 실행
```bash
javac -encoding UTF-8 -d out src/OmokGame.java
java -cp out Omok.OmokGame
```

### 효과음 (선택)
실행 위치 기준 `sounds/` 폴더에 아래 파일을 두면 효과음이 재생됩니다. 파일이 없어도 게임은 정상 동작합니다.

```
sounds/
├── ButtonClick.wav   # 버튼 클릭음
└── StoneSound.wav    # 착수음
```

## 프로젝트 구조

모든 코드는 `src/OmokGame.java` 한 파일에 들어 있습니다.

| 클래스 | 역할 |
| --- | --- |
| `OmokGame` | 진입점 |
| `MainFrame` | 메인 창, 시작 화면과 게임 화면 전환 (CardLayout) |
| `StartScreen` | 테마, 게임 모드, AI 난이도, 플레이어 이름 설정 |
| `GamePanel` | 게임 화면 레이아웃 구성 |
| `GameController` | 착수, 승패 판정, 콤보, 턴 타이머, 무르기/다시하기, 저장/불러오기 |
| `BoardPanel` | 바둑판과 돌, 호버, 승리 라인, 이펙트 렌더링 |
| `StatusPanel` / `ControlPanel` / `MoveHistoryPanel` | 상단 상태 표시, 우측 버튼, 착수 이력 |
| `EasyAI` / `NormalAI` / `HardAI` | `OmokAI` 인터페이스를 구현한 난이도별 AI |
| `Firework` / `Particle` / `ComboEffect` | 폭죽과 콤보 애니메이션 |
| `GameStats` / `PlayerStats` / `AchievementManager` | 전적, 랭킹, 업적 |
| `ReplayManager` / `ReplayViewer` / `ReplayBoardPanel` | 리플레이 저장, 불러오기, 재생 |
| `ClickSound` | 효과음 재생 |

## 기술 스택
- Java
- Swing / AWT
- javax.sound.sampled
