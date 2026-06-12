# S-Semi 반도체 시료 생산주문관리 시스템

Spring Boot 기반 콘솔(CLI) 애플리케이션. 반도체 시료의 주문 접수부터 생산·출고까지 전 과정을 추적한다.
데이터는 JSON 파일로 영속하며, DB 없이 동작한다.

## 실행 방법

```bash
./gradlew bootRun
```

초기 시료 데이터는 앱 기동 시 `DummyDataInitializer`가 자동으로 적재한다.  
데이터 저장 경로: `./data/` (변경: `application.properties` → `app.data.dir`)

## 주요 기능

| 메뉴 | 설명 |
|------|------|
| 시료 관리 | 시료 등록·목록 조회 |
| 시료 주문 | 주문 접수 (RESERVED 상태 생성) |
| 주문 승인/거절 | 재고 충분 → CONFIRMED, 부족 → PRODUCING + 생산 큐 등록, 거절 → REJECTED |
| 모니터링 | 전체 주문·재고 현황 |
| 생산라인 | 생산 큐 진행률 확인 및 수동 완료 처리 |
| 출고 처리 | CONFIRMED → RELEASE 전환 |

## 주문 상태 흐름

```
RESERVED ──► CONFIRMED ──► RELEASE
   │              ▲
   │   (재고 부족) │
   └──► PRODUCING ┘  ← estimatedMinutes 경과 시 자동 완료 (ProductionScheduler)
   │
   └──► REJECTED
```

재고 부족 시 `actualProdQty = ceil(부족수량 / (수율 × 0.9))`로 생산량을 계산하고 큐에 등록한다.  
`ProductionScheduler`가 60초마다 경과 시간을 확인해 자동으로 완료 처리한다.

## 빌드 및 테스트

```bash
# 전체 테스트 + JaCoCo 커버리지
./gradlew test jacocoTestReport

# 커버리지 리포트 확인
open build/reports/jacoco/test/html/index.html

# 빌드 (테스트 제외)
./gradlew build -x test
```

JaCoCo 커버리지 목표: 100% (CLI 진입점·Repository IOException 경로 등 테스트 불가 클래스 제외).

## 기술 스택

| 항목 | 내용 |
|------|------|
| 언어 | Java 17 |
| 프레임워크 | Spring Boot 3.3.2 (web 미사용, `spring.main.web-application-type=none`) |
| 직렬화 | Jackson + `jackson-datatype-jsr310` |
| 코드 생성 | Lombok |
| 테스트 | JUnit 5, Mockito, AssertJ |
| 커버리지 | JaCoCo |

## 프로젝트 구조

```
src/main/java/com/ssemi/sampleorder/
├── Application.java          # CommandLineRunner 메인 루프, @EnableScheduling
├── config/                   # ObjectMapper, Path dataDir, Clock, Scanner 빈
├── model/                    # Order, Sample, ProductionQueueItem, OrderStatus
├── repository/               # 인터페이스 + impl/ (JSON 파일 기반 구현체)
├── service/                  # OrderService, ProductionService, SampleService
│   └── ProductionScheduler   # @Scheduled 자동 완료 처리
├── controller/               # View↔Service 흐름 위임
├── view/                     # 콘솔 입출력 (AnsiColors 색상)
├── exception/                # 커스텀 RuntimeException 4종
└── util/                     # AnsiColors, DummyDataInitializer
```
