# PRD — SampleOrderSystem (반도체 시료 생산주문관리 시스템)

> **프로젝트명:** SampleOrderSystem  
> **분류:** 최종 프로젝트 — 반도체 시료 생산주문관리 시스템 전체 구현  
> **버전:** 1.0.0  
> **작성일:** 2026-06-12  
> **상위 PRD:** `../docs/PRD.md` (전체 총괄)

---

## 목차

1. [배경 및 문제 정의](#1-배경-및-문제-정의)
2. [목표 및 성공 지표](#2-목표-및-성공-지표)
3. [사용자 정의](#3-사용자-정의)
4. [기능 요구사항](#4-기능-요구사항)
5. [화면 설계](#5-화면-설계)
6. [시스템 아키텍처](#6-시스템-아키텍처)
7. [도메인 모델](#7-도메인-모델)
8. [비기능 요구사항](#8-비기능-요구사항)
9. [개발 주안점 (절대 준수 사항)](#9-개발-주안점-절대-준수-사항)
10. [마일스톤 및 일정](#10-마일스톤-및-일정)
11. [리스크 및 미해결 사항](#11-리스크-및-미해결-사항)
12. [용어 정의](#12-용어-정의)

---

## 1. 배경 및 문제 정의

### 1.1 현재 상황 (As-Is)

가상의 반도체 회사 **S-Semi**는 연구소, 팹리스(Fabless) 업체, 대학 연구실 등에 반도체 시료(Sample)를 납품한다. 기존에는 엑셀과 메모장으로 주문을 관리하여 아래 문제가 지속적으로 발생한다:

| 문제 | 영향 |
|------|------|
| 주문 처리 여부 파악 불가 | 고객 불만, 중복 주문 처리 |
| 재고와 공정 현황 한눈에 파악 불가 | 불필요한 생산 공정 가동 |
| 공정 예약 완성 시점 불투명 | 납기 지연 |

### 1.2 핵심 문제 (Problem Statement)

> 수기 관리 체계로 인해 주문 접수부터 출고까지의 전 과정을 추적할 수 없어, 재고 낭비와 납기 지연이 반복된다.

### 1.3 해결 방향

콘솔 기반의 **반도체 시료 생산주문관리 시스템**을 개발하여 주문 상태 실시간 추적, 재고 현황 즉시 파악, 생산 큐 자동 관리를 구현한다.

### 1.4 In-Scope / Out-of-Scope

**In-Scope:**
- 시료 관리 (등록/조회/검색)
- 시료 주문 (예약 접수)
- 주문 승인/거절 (재고 자동 확인 및 상태 전이)
- 모니터링 (상태별 주문량, 재고 현황)
- 생산라인 조회 (FIFO 스케줄링, 실 생산량 계산)
- 출고 처리 (CONFIRMED → RELEASE)
- 데이터 영속성 (재시작 후 데이터 유지)

**Out-of-Scope:**
- 웹/모바일 UI
- 고객 직접 접속 포털
- 이메일 자동 발송
- 결제 처리
- 다중 생산 라인 (병렬 처리)

---

## 2. 목표 및 성공 지표

### 2.1 비즈니스 목표

- 주문 접수부터 출고까지 전 과정을 콘솔에서 완결 처리
- 재고 현황 및 생산 큐 실시간 파악 가능
- 주문 상태 정합성 100% 보장

### 2.2 KPI

| 지표 | 목표 |
|------|------|
| 콘솔 명령 응답 시간 | 1초 이내 |
| 주문 상태 전이 정합성 오류 | 0건 |
| 데이터 영속성 보장률 | 100% (재시작 후 데이터 일치) |
| 단위 테스트 통과율 | 100% |
| 전체 기능 동작 완결률 | 100% |

---

## 3. 사용자 정의

### 3.1 역할 및 책임

| 역할 | 책임 |
|------|------|
| 주문 담당자 | 고객 시료 요청 접수, 주문서 생성, 출고 처리 |
| 생산 담당자 | 시료 등록, 주문 승인/거절, 생산라인 관리 |

### 3.2 역할별 기능 접근 권한

| 기능 | 주문 담당자 | 생산 담당자 |
|------|:----------:|:----------:|
| [1] 시료 관리 | ○ | ○ |
| [2] 시료 주문 (예약) | ○ | - |
| [3] 주문 승인/거절 | - | ○ |
| [4] 모니터링 | ○ | ○ |
| [5] 생산라인 조회 | - | ○ |
| [6] 출고 처리 | ○ | - |

### 3.3 사용자 여정 (User Journey)

```
고객 → 이메일로 시료 요청
         ↓
주문 담당자 → [2] 시료 주문: sampleId, 고객명, 수량 입력 → RESERVED
         ↓
생산 담당자 → [3] 주문 승인/거절
    ├─ 거절 → REJECTED (종료)
    └─ 승인 → 재고 자동 확인
                ├─ 재고 충분 → CONFIRMED (출고 대기)
                └─ 재고 부족 → 생산 큐 자동 등록 → PRODUCING
                                    ↓ (생산 완료 후)
                                CONFIRMED
                                    ↓
주문 담당자 → [6] 출고 처리: CONFIRMED 주문 선택 → RELEASE
```

---

## 4. 기능 요구사항

### 4.1 [메인 메뉴] 시스템 현황 표시

```
As a 담당자,
I want to 메인 메뉴 진입 시 시스템 현황을 즉시 확인하고,
So that 전체 상황을 한눈에 파악할 수 있다.

Acceptance Criteria:
  - [ ] 현재 일시 표시 (yyyy-MM-dd HH:mm:ss)
  - [ ] 등록 시료 종류 수, 총 재고 수량 표시
  - [ ] 전체 주문 건수, 생산라인 대기 건수 표시
  - [ ] 메뉴 번호 선택 입력
  - [ ] 잘못된 번호 입력 시 재입력 유도
```

### 4.2 [1] 시료 관리

#### 4.2.1 시료 등록

```
As a 생산 담당자,
I want to 새로운 시료를 시스템에 등록하고,
So that 해당 시료에 대한 주문을 접수할 수 있다.

Acceptance Criteria:
  - [ ] 입력값: 시료 ID (중복 불가), 이름, 평균 생산시간(min/ea), 수율(0.0~1.0)
  - [ ] 중복 sampleId 입력 시 오류 메시지 출력 및 재입력 유도
  - [ ] 수율 범위 검증 (0.0 초과 1.0 이하)
  - [ ] 등록 완료 후 등록된 시료 정보 확인 출력
  - [ ] 초기 재고는 0으로 설정
```

#### 4.2.2 시료 목록 조회

```
Acceptance Criteria:
  - [ ] 등록된 모든 시료를 표로 출력
  - [ ] 표시 항목: sampleId, 이름, 평균 생산시간, 수율, 현재 재고 수량
  - [ ] 10건 초과 시 페이지네이션 제공 ([N] 다음페이지)
```

#### 4.2.3 시료 검색

```
Acceptance Criteria:
  - [ ] 시료명 키워드로 검색 (부분 일치 허용)
  - [ ] 결과 없을 경우 "검색 결과 없음" 메시지 출력
```

### 4.3 [2] 시료 주문 (예약)

```
As a 주문 담당자,
I want to 고객 요청에 따라 시료 주문을 접수하고,
So that 주문이 시스템에 등록되어 처리 흐름을 추적할 수 있다.

Acceptance Criteria:
  - [ ] 입력값: 시료 ID, 고객명, 주문 수량
  - [ ] 미등록 sampleId 입력 시 오류 메시지 출력
  - [ ] 주문 수량은 1 이상 정수
  - [ ] 주문번호 자동 생성: ORD-YYYYMMDD-NNNN 형식
  - [ ] 주문 등록 후 상태: RESERVED
  - [ ] 등록 완료 후 주문 확인 정보 출력 (주문번호, 상태)
```

### 4.4 [3] 주문 승인/거절

#### 4.4.1 RESERVED 주문 목록 조회

```
Acceptance Criteria:
  - [ ] RESERVED 상태 주문 전체 목록 표시
  - [ ] 표시 항목: 번호, 주문번호, 고객명, 시료명, 수량, 상태
```

#### 4.4.2 주문 승인

```
As a 생산 담당자,
I want to 접수된 주문을 승인하고,
So that 재고 상황에 따라 자동으로 출고 대기 또는 생산이 시작된다.

Acceptance Criteria:
  - [ ] 목록 번호 선택으로 특정 주문 승인
  - [ ] 재고 충분 (재고 >= 주문 수량):
        - 재고에서 주문 수량 차감
        - 주문 상태: RESERVED → CONFIRMED
  - [ ] 재고 부족 (재고 < 주문 수량):
        - 부족분 계산: 주문 수량 - 현재 재고
        - 실 생산량 계산: ceil(부족분 / (수율 * 0.9))
        - 총 생산 시간 계산: 평균 생산시간 * 실 생산량
        - 생산 큐에 자동 등록 (FIFO)
        - 주문 상태: RESERVED → PRODUCING
  - [ ] 승인 완료 후 상태 변경 결과 출력
```

#### 4.4.3 주문 거절

```
Acceptance Criteria:
  - [ ] 목록 번호 선택으로 특정 주문 거절
  - [ ] 주문 상태: RESERVED → REJECTED
  - [ ] 거절 후 확인 메시지 출력
```

### 4.5 [4] 모니터링

#### 4.5.1 주문량 확인

```
Acceptance Criteria:
  - [ ] 상태별 주문 건수 표시: RESERVED / CONFIRMED / PRODUCING / RELEASE
  - [ ] REJECTED는 모니터링 제외
  - [ ] 전체 건수 합계 표시
```

#### 4.5.2 재고량 확인

```
Acceptance Criteria:
  - [ ] 시료별 현재 재고 수량 표시
  - [ ] 재고 상태 표시:
        - 여유: 주문 대비 재고 충분
        - 부족: 주문 대비 재고 수량 부족 (0 초과)
        - 고갈: 재고 수량 0
  - [ ] 잔여율 표시 (가능한 경우)
```

### 4.6 [5] 생산라인 조회

```
As a 생산 담당자,
I want to 현재 생산 중인 시료와 대기 중인 생산 큐를 확인하고,
So that 생산 일정을 파악하고 고객 납기를 안내할 수 있다.

Acceptance Criteria:
  - [ ] 현재 처리 중인 주문 정보 표시:
        주문번호, 시료명, 주문량, 재고, 부족분, 실 생산량, 진행률, 예상 완료 시간
  - [ ] 대기 중인 주문 목록 (FIFO 순서):
        순서, 주문번호, 시료명, 주문량, 부족분, 실 생산량, 예상 완료 시간
  - [ ] 실 생산량 공식: ceil(부족분 / (수율 * 0.9))
  - [ ] 총 생산 시간 공식: 평균 생산시간(min) * 실 생산량
  - [ ] 생산 완료 처리: PRODUCING → CONFIRMED (재고 업데이트 포함)
```

### 4.7 [6] 출고 처리

```
As a 주문 담당자,
I want to CONFIRMED 상태 주문에 대해 출고를 처리하고,
So that 고객에게 시료가 최종 출고된 것을 기록할 수 있다.

Acceptance Criteria:
  - [ ] CONFIRMED 상태 주문 목록 표시
  - [ ] 목록 번호 선택으로 특정 주문 출고 처리
  - [ ] 주문 상태: CONFIRMED → RELEASE
  - [ ] 출고 완료 후 주문번호, 출고 수량, 처리 일시, 상태 변경 결과 출력
```

---

## 5. 화면 설계

### 5.1 메인 메뉴

```
===========================================================
  반도체 시료 생산주문관리 시스템 (S-Semi)
===========================================================
시스템 현황   2026-06-12 09:32:15

등록 시료     12종       총 재고      2,840 ea
전체 주문     36건       생산라인     3건 대기
-----------------------------------------------------------
[1] 시료 관리          [2] 시료 주문
[3] 주문 승인/거절     [4] 모니터링
[5] 생산라인 조회      [6] 출고 처리
[0] 종료
-----------------------------------------------------------
선택 > _
```

> ⚠️ 화면 구성은 자유롭게 결정 가능. 위 내용은 참고용 예시.

---

## 6. 시스템 아키텍처

### 6.1 기술 스택

| 구분 | 기술 |
|------|------|
| 언어 | Java 17+ |
| 빌드 도구 | Gradle |
| 아키텍처 | Layered Architecture (MVC 기반) |
| UI | Console (CLI) |
| 데이터 저장 | Oracle DB (DataPersistence PoC 결과 기반) |
| 테스트 | JUnit 5 |

### 6.2 패키지 구조

```
com.ssemi.sampleorder
├── model
│   ├── Sample.java
│   ├── Order.java
│   ├── OrderStatus.java         # enum
│   └── ProductionQueueItem.java
├── repository
│   ├── SampleRepository.java    # 인터페이스
│   ├── OrderRepository.java     # 인터페이스
│   ├── ProductionQueueRepository.java
│   └── impl
│       ├── DbSampleRepository.java
│       ├── DbOrderRepository.java
│       └── DbProductionQueueRepository.java
├── service
│   ├── SampleService.java
│   ├── OrderService.java
│   ├── ProductionService.java
│   └── MonitorService.java
├── controller
│   ├── SampleController.java
│   ├── OrderController.java
│   ├── ProductionController.java
│   ├── MonitorController.java
│   └── ReleaseController.java
├── view
│   ├── MainView.java
│   ├── SampleView.java
│   ├── OrderView.java
│   ├── ProductionView.java
│   ├── MonitorView.java
│   └── ReleaseView.java
├── config
│   └── DatabaseConfig.java
└── Application.java
```

### 6.3 레이어 의존성

```
View → Controller → Service → Repository → DB
                      ↑
                    Model (공유 엔티티, 단방향 의존 없음)
```

---

## 7. 도메인 모델

### 7.1 Sample (시료)

```java
public class Sample {
    private String sampleId;        // e.g. S-001 (Primary Key)
    private String name;            // e.g. 실리콘 웨이퍼-8인치
    private double avgProdTime;     // 평균 생산시간 (min/ea)
    private double yield;           // 수율 (0.0 < yield <= 1.0)
    private int stock;              // 현재 재고 수량 (ea)
}
```

### 7.2 Order (주문)

```java
public class Order {
    private String orderId;         // e.g. ORD-20260612-0001
    private String sampleId;        // FK → Sample
    private String customerName;
    private int quantity;
    private OrderStatus status;     // RESERVED/REJECTED/PRODUCING/CONFIRMED/RELEASE
    private LocalDateTime createdAt;
}

public enum OrderStatus {
    RESERVED, REJECTED, PRODUCING, CONFIRMED, RELEASE
}
```

### 7.3 ProductionQueueItem (생산 큐)

```java
public class ProductionQueueItem {
    private String orderId;          // FK → Order
    private String sampleId;
    private int deficitQty;          // 부족분 = 주문 수량 - 현재 재고
    private int actualProdQty;       // 실 생산량 = ceil(deficitQty / (yield * 0.9))
    private int estimatedMinutes;    // 총 생산 시간 = avgProdTime * actualProdQty
    private LocalDateTime queuedAt;  // 등록 시각 (FIFO 기준)
}
```

### 7.4 핵심 계산 공식

```java
// 실 생산량 (수율 및 오차 반영)
int actualProdQty = (int) Math.ceil(deficitQty / (yield * 0.9));

// 총 생산 시간 (분)
double totalProdTime = avgProdTime * actualProdQty;

// 주문번호 생성
String orderId = "ORD-" + LocalDate.now().format("yyyyMMdd") + "-" + String.format("%04d", seq);
```

---

## 8. 비기능 요구사항

### 8.1 성능

| 항목 | 기준 |
|------|------|
| 모든 콘솔 명령 응답 | 1초 이내 |
| 전체 주문 목록 조회 (100건 기준) | 1초 이내 |
| 재고 현황 조회 (10종 기준) | 500ms 이내 |

### 8.2 데이터 정합성

- 주문 상태 전이는 정의된 흐름 외 전환 불가:
  - `RESERVED → CONFIRMED / PRODUCING / REJECTED` 만 허용
  - `PRODUCING → CONFIRMED` 만 허용
  - `CONFIRMED → RELEASE` 만 허용
- 재고 차감과 주문 상태 변경은 하나의 트랜잭션으로 처리

### 8.3 안전성

- 잘못된 입력값 예외 처리 (NumberFormatException, 범위 초과 등)
- DB 연결 실패 시 시작 시점에 명확한 오류 메시지 출력

### 8.4 코드 품질

- 메서드 길이 20줄 이하 권장
- 매직 넘버 상수화 (`0.9` → `PRODUCTION_SAFETY_FACTOR`)
- 단위 테스트 커버리지: 핵심 비즈니스 로직 80% 이상

---

## 9. 개발 주안점 (절대 준수 사항)

| # | 주안점                 | 적용 방법                                                        |
|---|---------------------|--------------------------------------------------------------|
| 1 | **문서 관리**           | `CLAUDE.md`와 이 `PRD.md`를 프로젝트 시작 전 완성하고, 기능 변경 시 즉시 반영       |
| 2 | **Harness 도입**      | TDD 스킬 활용 — 모든 기능 구현 전 테스트 코드 먼저 작성 (RED → GREEN → REFACTOR) |
| 3 | **Test(Unit, E2E)** | 핵심 비즈니스 로직(승인 처리, 실 생산량 계산, 상태 전이) 단위 테스트 & E2E 테스트 필수       |
| 4 | **CleanCode**       | 의미 있는 네이밍, 단일 책임 원칙, 중복 제거, 매직 넘버 상수화                        |
| 5 | **Commit 이력**       | 기능 단위 커밋 (시료관리 → 주문 → 승인/거절 → 모니터링 → 생산라인 → 출고 순서)           |

---

## 10. 마일스톤 및 일정

| 순서 | 기능 | 산출물 |
|------|------|-------|
| 1 | 프로젝트 초기 설정, DB 스키마 | 빌드 성공, 테이블 생성 |
| 2 | 시료 관리 기능 | 등록/조회/검색 동작 확인 |
| 3 | 시료 주문 기능 | 주문 접수, RESERVED 상태 확인 |
| 4 | 주문 승인/거절 기능 | 상태 전이, 재고 자동 확인, 생산 큐 등록 |
| 5 | 모니터링 기능 | 상태별 주문량, 재고 현황 표시 |
| 6 | 생산라인 조회 기능 | FIFO 큐, 실 생산량 계산 |
| 7 | 출고 처리 기능 | CONFIRMED → RELEASE 전환 |
| 8 | 통합 테스트, 리팩토링 | 전체 시나리오 오류 없음 확인 |

---

## 11. 리스크 및 미해결 사항

### 11.1 기술적 리스크

| 리스크 | 대응 방안 |
|-------|---------|
| 생산 완료 자동 상태 전이 구현 복잡도 | 수동 "생산 완료" 트리거 방식으로 단순화 |
| Oracle DB 연결 환경 의존성 | DataPersistence PoC에서 연결 환경 사전 검증 |

### 11.2 Open Questions

- [ ] 생산 완료 트리거: 자동(타이머) vs 수동(담당자 입력) — PoC 결과 기반 결정
- [ ] 재고 초기 적재: DummyDataGenerator 활용 vs 직접 입력

---

## 12. 용어 정의

| 용어 | 설명 |
|------|------|
| 시료 (Sample) | 반도체 공정을 통해 생산되는 제품 단위 |
| 수율 (Yield) | 정상적인 시료 / 총 생산 시료 (예: 100개 중 90개 = 0.9) |
| 실 생산량 | `ceil(부족분 / (수율 * 0.9))` — 수율 및 오차 반영 생산 수량 |
| 부족분 | 주문 수량 - 현재 재고 수량 |
| 생산 라인 | 시료를 하나씩 생산하는 단일 설비 흐름 (FIFO 방식) |
| FIFO | First In First Out — 먼저 등록된 주문을 먼저 생산 |
| RESERVED | 주문 접수 완료 상태 |
| PRODUCING | 재고 부족으로 생산 중인 상태 |
| CONFIRMED | 재고 충분(또는 생산 완료)하여 출고 대기 중인 상태 |
| RELEASE | 출고 완료 상태 |
| REJECTED | 주문 거절 상태 (정상 흐름 외) |

---

*변경 이력*

| 버전 | 날짜 | 변경 내용 | 작성자 |
|-----|------|---------|-------|
| 1.0.0 | 2026-06-12 | 최초 작성 | - |
