# frogs-fate | 운명의 도약
v0.1.0 — Android 네이티브 초기 구현. 1~4인 한 기기 순차 플레이. 모든 코인은 무료이며 현금·상품 가치, 결제, 환전, 송금 기능이 없다.

## 빌드
JDK 17, Android SDK 35, Gradle 8.9. Android Studio 또는 gradle :app:assembleDebug.
GitHub Actions에서 엔진 테스트 후 debug APK artifact 생성.
로컬 규칙 검증: bash tests/run.sh.

## 범위 및 제한
11×11 격자, 16~20회 이동, 외곽 포함 정지 20%, 링/색상/특수 구역, 참가자별 선택 비공개, 풀 분배 및 이월, 중앙 보너스, 저장/재개. 초기 1000C, 일일 300C, 단말 세션 기준. 색상은 시계방향 적/청/황/녹, 특수 타일 제외. 1인용 하우스 시드 미구현, 중앙 보너스 자동 보충 없음. 장기 통계 및 재생 메뉴 미구현. Android 빌드 및 실기기 검증 전 단계.
