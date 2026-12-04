# 🌱 스마트팜 재배 일지 — 기말 대체과제

자바 웹 프로그래밍 응용 · 실습 7 「나만의 아이디어로 웹서비스 변형하기」

작물을 심은 날, 수확 예정일, 온도·습도, 생육 상태를 기록하는 웹서비스다.
**Spring Boot MVC** 구조로 만들었고, 잘못된 입력은 **Validation**으로 막아 DB에 저장하지 않는다.

## 주제 선정 이유

슬라이드 예시(가계부, 독서 기록장, 맛집 리스트) 대신, 진행 중인 스마트팜 프로젝트와 연결되는 주제를 골랐다.
스마트팜 기록은 온도·습도·날짜처럼 **범위와 순서가 정해진 값**이 많아서, 입력 검증을 보여 주기에 알맞다.

## 항목과 기능

| 구분 | 내용 |
|---|---|
| 항목 | 작물, 재배 구역, 심은 날, 수확 예정일, 온도, 습도, 생육 상태, 메모 |
| 기능 | 등록 · 조회 · 수정 · 삭제 (CRUD) |
| 필터 | 작물별, 생육 상태별, 구역·메모 키워드 검색 |
| 정렬 | 수확 임박순, 최근 심은 순, 온도 높은 순 |
| 통계 | 전체 기록 수, 생육 중 수, 평균 온도·습도, 환경 주의 건수 |
| 응용 | 수확까지 **D-day** 표시, 작물별 **적정 온도·습도와 비교**해 '적정/주의' 판정 |
| API | 같은 기능을 JSON으로 제공 (`/api/logs`) |

## 검증 규칙 (`CropLogForm`)

| 필드 | 규칙 | 애너테이션 |
|---|---|---|
| `cropType` 작물 | 반드시 선택 | `@NotNull` |
| `bedCode` 재배 구역 | 비어 있지 않고 `A-1`, `B-12` 형식 | `@NotBlank`, `@Pattern` |
| `plantedDate` 심은 날 | 필수, 미래 날짜 불가 | `@NotNull`, `@PastOrPresent` |
| `expectedHarvestDate` 수확 예정일 | 필수, **심은 날보다 뒤** | `@NotNull`, **`@HarvestAfterPlanting` (커스텀)** |
| `temperature` 온도 | -10 ~ 50℃ | `@DecimalMin`, `@DecimalMax` |
| `humidity` 습도 | 0 ~ 100% | `@Min`, `@Max` |
| `status` 생육 상태 | 생육 중 / 수확 완료 / 폐기 중 하나 | `@NotNull` + Enum |
| `memo` 메모 | 200자 이하 | `@Size` |

### 커스텀 검증 `@HarvestAfterPlanting`

"수확 예정일은 심은 날보다 뒤여야 한다"는 규칙은 **두 필드를 비교**해야 해서 기본 애너테이션으로는 만들 수 없다.
그래서 클래스에 붙이는 애너테이션과 `ConstraintValidator`를 직접 만들었고,
오류 메시지는 화면에서 '수확 예정일' 칸 아래에 보이도록 해당 필드에 연결했다.

## MVC 구조

```text
브라우저 ──요청──▶ Controller ──@Valid 검사──┬─ 성공 → Service → Repository → H2 DB
                     │                        └─ 실패 → 같은 입력 화면 + 오류 메시지 (저장 안 함)
                     ▼
                Model에 데이터 담기 ──▶ View (Thymeleaf) ──▶ HTML 응답
```

| 역할 | 파일 |
|---|---|
| **Model** | `entity/CropLog`, `CropType`, `GrowthStatus` · 입력 DTO `dto/CropLogForm` |
| **View** | `templates/logs/list.html`, `form.html`, `detail.html`, `error/404.html` |
| **Controller** | `controller/CropLogController` (화면), `CropLogApiController` (JSON) |
| Service | `service/CropLogService` — 저장·필터·정렬·통계 |
| Repository | `repository/CropLogRepository` — Spring Data JPA |
| 오류 처리 | `common/error/ViewExceptionHandler` (404 화면), `ApiExceptionHandler` (JSON) |

```text
final-smartfarm-croplog
├── pom.xml
├── README.md
└── src
    ├── main/java/com/example/croplog
    │   ├── CropLogApplication.java
    │   ├── common/error/        ErrorResponse, ApiExceptionHandler, ViewExceptionHandler
    │   └── crop
    │       ├── controller/      CropLogController, CropLogApiController, CropLogDataInitializer
    │       ├── dto/             CropLogForm, CropLogResponse, CropLogStats
    │       ├── entity/          CropLog, CropType, GrowthStatus
    │       ├── repository/      CropLogRepository
    │       ├── service/         CropLogService, CropLogNotFoundException
    │       └── validation/      HarvestAfterPlanting, HarvestAfterPlantingValidator
    ├── main/resources
    │   ├── application.properties
    │   ├── static/css/style.css
    │   └── templates/           fragments/layout, logs/*, error/*
    └── test/java/com/example/croplog
        ├── CropLogFormValidationTest.java   검증 규칙 단위 테스트 8개
        └── CropLogControllerTest.java       화면·API 통합 테스트 6개
```

## 실행 방법

JDK 17 이상이 필요하다. Maven을 따로 설치하지 않아도 Maven Wrapper(`mvnw`)로 실행할 수 있다.

```text
./mvnw spring-boot:run          (Windows: mvnw.cmd spring-boot:run)
```

- STS: `File → Import → Existing Maven Projects` → 이 폴더 선택 → `CropLogApplication` 우클릭 → `Run As → Spring Boot App`
- 접속: <http://localhost:8080>
- H2 콘솔: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:croplog`, 사용자 `sa`)
- 실행하면 예시 데이터 17건(작물 5종, A·B·C동)이 자동으로 들어간다.

테스트 실행:

```text
./mvnw test
```

## 시연 순서

1. **목록** — 통계 카드, D-day, '적정/주의' 배지 확인
2. **필터** — 작물 '상추' + 상태 '생육 중' 선택 → 조회. 주소창에 조건이 남는다 (GET).
3. **검증 실패** — 새 일지에서 구역 `1번`, 온도 `80`, 습도 `120`, 수확 예정일을 심은 날보다 앞으로 입력 → 등록
   → 저장되지 않고 칸마다 빨간 오류 메시지, 입력한 값은 그대로 남는다.
4. **정상 등록** — 값을 고쳐 등록 → 상세 화면으로 이동, "등록했습니다" 안내 (PRG 패턴)
5. **상세** — 작물별 적정 범위와 비교한 환경 점검 (예: 딸기 26℃ → "높음 - 환기 필요")
6. **수정·삭제**
7. **오류 화면** — `/logs/999` → 404 안내 화면 (스택 트레이스 노출 없음)
8. **API** — 아래 요청 예시

## API 요청 예시

```text
GET  /api/logs?crop=LETTUCE&status=GROWING
GET  /api/logs/1
POST /api/logs
PUT  /api/logs/1
DELETE /api/logs/1
```

잘못된 등록 요청:

```text
POST http://localhost:8080/api/logs
Content-Type: application/json

{
  "cropType": "TOMATO",
  "bedCode": "",
  "plantedDate": "2026-11-01",
  "expectedHarvestDate": "2026-10-01",
  "temperature": 25,
  "humidity": 120,
  "status": "GROWING"
}
```

응답 `400`:

```json
{
  "status": 400,
  "code": "INVALID_INPUT",
  "message": "bedCode: 재배 구역은 비어 있을 수 없습니다., humidity: 습도는 100% 이하여야 합니다., expectedHarvestDate: 수확 예정일은 심은 날보다 뒤여야 합니다."
}
```

(메시지 순서는 실행마다 달라질 수 있다.)

없는 일지 `GET /api/logs/999` → `404`:

```json
{ "status": 404, "code": "NOT_FOUND", "message": "재배 일지를 찾을 수 없습니다. id=999" }
```

## 구현하며 고민한 점

- **DTO와 Entity 분리** — 화면 입력은 `CropLogForm`이 받고 검증한다. 검증을 통과한 값만 `CropLog` Entity로 만들어 저장한다.
- **DTO를 record가 아닌 class로** — Thymeleaf `th:field`는 getter/setter로 값을 읽고 쓰므로, 검증에 실패해도 입력값이 화면에 남도록 class로 만들었다.
- **브라우저 검사 끄기(`novalidate`)** — 서버 검증 결과를 그대로 보여 주기 위해서다. 브라우저 검사는 사용자가 우회할 수 있으므로 서버 검증이 반드시 필요하다.
- **숫자 칸에 문자 입력** — `"덥다"`처럼 변환할 수 없는 값도 500 오류가 아니라 검증 오류로 처리된다 (테스트로 확인).
- **PRG 패턴** — 등록 후 redirect하여 새로고침해도 중복 등록되지 않는다.
- **안전한 오류** — 화면은 404/500 안내 페이지, API는 `status/code/message` JSON만 보여 주고 내부 정보는 숨긴다.
