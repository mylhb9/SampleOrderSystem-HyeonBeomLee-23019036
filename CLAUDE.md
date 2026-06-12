# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 프로젝트 개요

**S-Semi 반도체 시료 생산주문관리 시스템** — Spring Boot 기반 콘솔(CLI) 애플리케이션. 주문 접수·승인·생산·출고 전 과정을 JSON 파일 영속성으로 추적한다.

상세 요구사항은 `docs/PRD.md`, 전체 배경은 `docs/TOTAL_PRD.md` 참조.

## 빌드 및 테스트 명령어

```bash
# 빌드 (테스트 제외)
./gradlew build -x test

# 전체 테스트 + JaCoCo 리포트 생성
./gradlew test jacocoTestReport

# 단일 클래스 테스트
./gradlew test --tests "com.ssemi.sampleorder.service.OrderServiceTest"

# 단일 메서드 테스트
./gradlew test --tests "com.ssemi.sampleorder.service.OrderServiceTest.approve_sufficientStock_confirmedAndStockDecreased"

# 커버리지 리포트 열기 (테스트 실행 후)
open build/reports/jacoco/test/html/index.html

# 앱 실행
./gradlew bootRun
```

E2E 테스트(`OrderFlowIT`)는 `./data-e2e-test/` 디렉터리를 생성하며 테스트 종료 후 자동 삭제된다.

## 아키텍처

레이어드 아키텍처 (단방향 의존):

```
View → Controller → Service → Repository → JSON 파일 (./data/)
                      ↑
                    model (공유 엔티티)

ProductionScheduler (@Scheduled) → ProductionService (자동 완료 트리거)
```

- **View**: 콘솔 입출력 전담. `Scanner` 입력 + `System.out` 출력. `AnsiColors` 상수로만 색상 적용.
- **Controller**: View↔Service 흐름 위임. 예외 catch 후 `view.showError()`로 전달.
- **Service**: 도메인 로직 집중 (`@Transactional` 미사용). 상태 전이·생산량 계산 위치.
  - `ProductionScheduler`: 60초마다 큐 최선두 항목의 `estimatedMinutes` 경과 여부 확인 후 자동 완료 처리. `Clock` 빈을 주입받아 테스트에서 시각 제어 가능.
- **Repository**: 인터페이스 + `impl/` 구현체 분리. `synchronized` read-modify-write로 JSON 파일 원자성 보장.
- **config**: `JsonDataConfig` (`ObjectMapper` 빈 + `Path dataDir` 빈 + `Clock` 빈), `ScannerConfig` (`Scanner` 빈).
- **util**: `AnsiColors` (ANSI 색상 상수), `DummyDataInitializer` (`ApplicationRunner` 기반 초기 데이터).
- **exception**: `DuplicateSampleIdException`, `SampleNotFoundException`, `OrderNotFoundException`, `InvalidOrderStatusTransitionException`.

루트 패키지: `com.ssemi.sampleorder`

### JSON 영속성 패턴

```
data/               ← app.data.dir=./data (application.properties)
├── samples.json
├── orders.json
├── queue.json
└── order_seq.txt   ← 주문번호 시퀀스 (정수 텍스트, nextSequence()로 원자 증가)
```

Repository 구현체 생성자는 `(ObjectMapper objectMapper, Path dataDir)` 두 인자만 받는다. `@TempDir`을 주입해 Spring context 없이 단위 테스트 가능.

## 핵심 도메인 규칙

### 주문 상태 전이 (이 외 전환 시 `InvalidOrderStatusTransitionException`)

```
RESERVED → CONFIRMED   (승인, 재고 >= 주문수량 → 재고 차감)
RESERVED → PRODUCING   (승인, 재고 부족 → 생산 큐 자동 등록)
RESERVED → REJECTED    (거절)
PRODUCING → CONFIRMED  (생산 완료 처리 — 수동 또는 ProductionScheduler 자동)
CONFIRMED → RELEASE    (출고 처리)
```

`Order.changeStatus()`가 `OrderStatus.canTransitionTo()`로 전이 유효성을 검증한다.

### 핵심 계산 공식

```java
private static final double PRODUCTION_SAFETY_FACTOR = 0.9;

// 실 생산량
int actualProdQty = (int) Math.ceil(deficitQty / (yield * PRODUCTION_SAFETY_FACTOR));

// 총 생산 시간(분) — double 타입 (PRD 7.3의 int는 오류, 7.4 공식 기준)
double estimatedMinutes = avgProdTime * actualProdQty;

// 주문번호
String orderId = String.format("ORD-%s-%04d",
        LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")), seq);
```

### ProductionScheduler 시각 제어

`ProductionScheduler`는 `Clock` 빈을 생성자로 주입받는다. 단위 테스트에서 `Clock.fixed()`로 시각을 고정할 수 있다.

```java
Clock clock = Clock.fixed(BASE_TIME.plusMinutes(30).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
scheduler = new ProductionScheduler(productionService, clock);
```

E2E 테스트(`OrderFlowIT`)에서는 스케줄러가 자동 실행되지 않도록 `@MockBean ProductionScheduler`로 격리한다.

## TDD 개발 프로세스

모든 기능 구현은 아래 사이클을 따른다:

| 단계 | 커밋 타입 | 내용 |
|------|----------|------|
| RED | `test:` | 실패하는 테스트 먼저 작성 |
| GREEN | `feat:` | 테스트를 통과시키는 최소 구현 |
| REVIEW | `review:` | compliance-verifier 에이전트 검증 후 커밋 |
| (선택) | `refactor:` | 동작 변경 없는 구조 개선 |

### 테스트 작성 규칙

- 클래스명: `{대상클래스}Test`, 통합테스트: `{대상클래스}IT`
- 메서드명: `{메서드}_{조건}_{기대결과}` (예: `approve_sufficientStock_confirmedAndStockDecreased`)
- `@DisplayName` 한글 필수 (클래스·메서드 모두). 본문은 `// given / // when / // then` 구분.
- 같은 메서드 여러 시나리오는 `@Nested` 클래스로 그룹화.
- Repository 테스트: `@TempDir` 단위 테스트 (Spring context 불필요).
- Service 테스트: `MockitoAnnotations.openMocks(this)` + `@Mock` / `@InjectMocks`.
- E2E 테스트: `@SpringBootTest(properties = "app.data.dir=./data-e2e-test")` + `@BeforeEach` 클린업 + `@MockBean ProductionScheduler`.

## Git 커밋 컨벤션

```
<type>(<scope>): <subject>
```

- `type`: `feat` / `fix` / `refactor` / `test` / `chore` / `docs` / `review`
- `scope`: 레이어명 (예: `model`, `repository`, `service`, `controller`, `view`, `config`, `e2e`, `scheduler`)
- `subject`: 50자 이내, 마침표 없음

## Java 코드 규칙 (핵심)

- 생성자 주입 전용: `@RequiredArgsConstructor` + `final` 필드. `@Autowired` 필드 주입 금지.
- Lombok: `@Getter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` 우선. `@Data`는 엔티티에 지양.
- null 반환 대신 `Optional`. Repository `findById` 계열은 `Optional<T>` 반환.
- `RuntimeException` 직접 사용 금지 — `exception/` 패키지의 커스텀 예외 사용.
- import 와일드카드(`*`) 금지. 미사용 import 제거.
- 들여쓰기 4 spaces. 한 줄 최대 120자. 중괄호 K&R 스타일.
