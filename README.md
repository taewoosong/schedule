# 일정 관리 앱 (Schedule)

## 1. 프로젝트 소개

Spring Boot와 JPA를 활용한 일정 관리 REST API 프로젝트입니다.

일정 생성, 조회, 수정, 삭제 기능을 기본으로 하며, 댓글 작성 및 조회, 사용자 입력값 검증 기능을 추가로 구현하였습니다.

## 2. 개발 환경

- Java 17
- Spring Boot
- Spring Data JPA
- MySQL
- Gradle
- Lombok
- Postman

## 3. API 명세서

| 기능 | Method | URL | 성공 상태 코드 |
|---|---|---|---|
| 일정 생성 | POST | /schedules | 201 Created |
| 전체 일정 조회 | GET | /schedules | 200 OK |
| 단건 일정 조회 | GET | /schedules/{id} | 200 OK |
| 일정 수정 | PATCH | /schedules/{id} | 200 OK |
| 일정 삭제 | DELETE | /schedules/{id} | 204 No Content |
| 댓글 생성 | POST | /schedules/{scheduleId}/comments | 201 Created |

### 일정 생성

POST /schedules

- 일정 제목, 내용, 작성자명, 비밀번호를 입력받습니다.
- 일정의 고유 ID는 자동으로 생성합니다.
- 최초 생성 시 작성일과 수정일은 동일합니다.

Request Body

```json
{
    "title": "Spring 공부",
    "content": "일정 관리 앱 구현하기",
    "author": "작성자",
    "password": "1234"
}
```

Response Body

```json
{
    "id": 1,
    "title": "Spring 공부",
    "content": "일정 관리 앱 구현하기",
    "author": "작성자",
    "createdAt": "2026-11-26T12:00:00",
    "modifiedAt": "2026-11-26T12:00:00"
}
```

### 전체 일정 조회

GET /schedules

- 작성자명은 선택적인 검색 조건입니다.
- 수정일 기준 내림차순으로 정렬합니다.
- 작성자명 검색 예시: /schedules?author=작성자

Response Body

```json
[
    {
        "id": 1,
        "title": "Spring 공부",
        "content": "일정 관리 앱 구현하기",
        "author": "작성자",
        "createdAt": "2026-11-26T12:00:00",
        "modifiedAt": "2026-11-26T12:00:00"
    }
]
```

### 단건 일정 조회

GET /schedules/{id}

- 일정의 고유 ID를 기준으로 조회합니다.
- 해당 일정에 등록된 댓글 목록을 함께 반환합니다.
- 댓글이 존재하지 않는 경우 빈 리스트를 반환합니다.
- 일정 및 댓글의 비밀번호는 응답에서 제외합니다.

Response Body

```json
{
    "id": 1,
    "title": "Spring 공부",
    "content": "일정 관리 앱 구현하기",
    "author": "작성자",
    "createdAt": "2026-11-26T12:00:00",
    "modifiedAt": "2026-11-26T12:00:00",
    "comments": [
        {
            "id": 1,
            "content": "첫 번째 댓글입니다.",
            "author": "댓글 작성자",
            "scheduleId": 1,
            "createdAt": "2026-11-30T11:00:00",
            "modifiedAt": "2026-11-30T11:00:00"
        }
    ]
}
```

### 일정 수정

PATCH /schedules/{id}

- 제목과 작성자명만 수정할 수 있습니다.
- 비밀번호가 일치해야 수정할 수 있습니다.
- 작성일은 유지하고 수정일은 갱신합니다.
- 수정 요청에 대한 사용자 입력값 검증을 수행합니다.

Request Body

```json
{
    "title": "Spring 복습",
    "author": "수정된 작성자",
    "password": "1234"
}
```

Response Body

```json
{
    "id": 1,
    "title": "Spring 복습",
    "content": "일정 관리 앱 구현하기",
    "author": "수정된 작성자",
    "createdAt": "2026-11-26T12:00:00",
    "modifiedAt": "2026-11-26T13:00:00"
}
```

### 일정 삭제

DELETE /schedules/{id}

- 비밀번호가 일치할 경우 삭제합니다.
- 비밀번호 필수값 검증을 수행한 후 기존 비밀번호와 비교합니다.

Request Body

```json
{
    "password": "1234"
}
```

Response

204 No Content (응답 본문 없음)

### 댓글 생성

POST /schedules/{scheduleId}/comments

- 특정 일정에 댓글을 작성할 수 있습니다.
- 일정 ID는 URL 경로를 통해 전달받습니다.
- 존재하지 않는 일정에는 댓글을 작성할 수 없습니다.
- 하나의 일정에는 최대 10개의 댓글을 작성할 수 있습니다.
- 댓글의 고유 ID는 자동으로 생성합니다.
- 작성일과 수정일은 JPA Auditing으로 관리합니다.
- 비밀번호는 API 응답에서 제외합니다.

Request Body

```json
{
    "content": "첫 번째 댓글입니다.",
    "author": "댓글 작성자",
    "password": "1234"
}
```

Response Body

```json
{
    "id": 1,
    "content": "첫 번째 댓글입니다.",
    "author": "댓글 작성자",
    "scheduleId": 1,
    "createdAt": "2026-11-30T11:00:00",
    "modifiedAt": "2026-11-30T11:00:00"
}
```

## 4. ERD

```mermaid
erDiagram
    schedules ||--o{ comments : contains

    schedules {
        BIGINT id PK
        VARCHAR(30) title
        VARCHAR(200) content
        VARCHAR author
        VARCHAR password
        DATETIME created_at
        DATETIME modified_at
    }

    comments {
        BIGINT id PK
        VARCHAR(100) content
        VARCHAR author
        VARCHAR password
        DATETIME created_at
        DATETIME modified_at
        BIGINT schedule_id
    }
```

- 일정과 댓글의 ID는 자동 증가 방식으로 생성합니다.
- 작성일과 수정일은 JPA Auditing으로 관리합니다.
- 비밀번호는 API 응답에서 제외합니다.
- 일정과 댓글은 논리적으로 1:N 관계를 가집니다.
- JPA 연관관계 매핑을 사용하지 않고 scheduleId를 통해 댓글이 소속된 일정을 구분합니다.
- @Column을 활용하여 문자열 길이 및 NULL 허용 여부를 설정합니다.

## 5. 프로젝트 구조

- Controller: HTTP 요청 및 응답 처리
- Service: 비즈니스 로직 처리 및 사용자 입력값 검증
- Repository: 데이터베이스 접근
- Entity: 데이터베이스 테이블 매핑
- DTO: 요청 및 응답 데이터 전달

일정과 댓글의 역할을 구분하기 위해 각각 Controller, Service, Repository, Entity 및 DTO를 분리하여 작성하였습니다.

## 6. 설계 및 개념 정리

### 6-1. 3 Layer Architecture를 사용하는 이유

하나의 클래스에서 요청 처리, 비즈니스 로직,
데이터베이스 접근을 모두 담당하면 코드가 길어지고
가독성이 떨어지며 유지보수가 어려워집니다.

이를 방지하기 위해 각 계층의 역할과 책임을 분리합니다.

- Controller: 클라이언트의 요청 처리 및 응답 반환
- Service: 비즈니스 로직 처리, 비밀번호 및 입력값 검증
- Repository: 데이터베이스 접근 및 데이터 관리

각 계층의 역할을 분리하면 코드의 가독성, 재사용성,
유지보수성이 향상되며 특정 기능을 수정할 때
다른 계층에 미치는 영향을 줄일 수 있습니다.

### 6-2. @RequestParam

URL의 쿼리 파라미터 값을 전달받는 어노테이션입니다.

주로 검색 조건이나 필터링에 사용합니다.
required = false를 설정하면 해당 값을 필수로
전달하지 않아도 됩니다.

이번 프로젝트에서는 전체 일정 조회 시 작성자명을
선택적인 검색 조건으로 전달받기 위해 사용했습니다.

### 6-3. @PathVariable

URL 경로에 포함된 값을 매개변수로 전달받는 어노테이션입니다.

주로 특정 데이터를 식별하기 위해 사용합니다.

이번 프로젝트에서는 일정 ID를 전달받아
단건 조회, 수정, 삭제 및 댓글 생성 기능을 처리하기 위해 사용했습니다.

### 6-4. @RequestBody

HTTP 요청 본문에 담긴 JSON 데이터를 Java 객체로
변환하여 전달받는 어노테이션입니다.

Request DTO와 함께 사용하여 요청에 필요한 데이터를
정의하고 Entity와 요청 데이터를 분리할 수 있습니다.

이번 프로젝트에서는 일정 생성, 수정, 삭제 및
댓글 생성 요청에 필요한 데이터를 전달받기 위해 사용했습니다.

### 6-5. 의존성 주입(DI)의 필요성

의존성 주입은 필요한 객체를 직접 생성하지 않고
외부에서 전달받아 사용하는 방식입니다.

Spring이 객체의 생성과 관리를 담당하므로
객체 간 결합도를 낮출 수 있으며 유지보수와
테스트가 쉬워집니다.

이번 프로젝트에서는 @RequiredArgsConstructor를
활용한 생성자 주입 방식을 사용했습니다.

Controller에는 Service를 주입하고,
Service에는 Repository를 주입하여 사용했습니다.

댓글 생성 시에는 일정의 존재 여부를 확인하기 위해
CommentRepository와 ScheduleRepository를 함께 주입하여 사용했습니다.

### 6-6. DTO를 사용하는 이유

Entity를 직접 반환할 경우 비밀번호와 같이
외부에 노출되어서는 안 되는 데이터가 포함될 수 있습니다.

이를 방지하기 위해 요청 DTO와 응답 DTO를 분리하고,
응답에 필요한 데이터만 전달하도록 구현했습니다.

또한 일정 단건 조회 시 댓글 목록을 함께 반환하기 위해
단건 조회 전용 ChoiceScheduleDetailResponse를 생성하였습니다.

이를 통해 기존 전체 일정 조회 기능에 영향을 주지 않고
단건 조회 기능을 확장할 수 있었습니다.

### 6-7. Stream API 활용

댓글 생성 시 해당 일정에 등록된 댓글의 개수를 확인하고,
일정 단건 조회 시 해당 일정의 댓글만 반환하기 위해
Stream API를 사용했습니다.

| 메서드 | 역할 |
|---|---|
| stream() | 데이터 처리 시작 |
| filter() | 조건을 만족하는 요소 선택 |
| count() | 선택된 요소의 개수 반환 |
| map() | Entity를 응답 DTO로 변환 |
| toList() | 처리 결과를 List로 반환 |

댓글 생성 시에는 일정 ID가 일치하는 댓글만 선택한 후
count()를 사용하여 댓글 개수를 확인합니다.

```java
long commentCount = comments.stream()
        .filter(comment -> scheduleId.equals(comment.getScheduleId()))
        .count();

if (commentCount >= 10) {
    throw new IllegalArgumentException(
            "댓글은 최대 10개까지 작성할 수 있습니다."
    );
}
```

일정 단건 조회 시에는 filter(), map(), toList()를 활용하여
해당 일정의 댓글만 응답 DTO 목록으로 변환합니다.

### 6-8. 사용자 입력값 검증

잘못된 데이터가 데이터베이스에 저장되는 것을 방지하기 위해
Entity의 컬럼 제약 조건과 Service의 입력값 검증을 적용했습니다.

Bean Validation을 사용하지 않고 Java 조건문과
String 메서드를 활용하여 직접 검증하도록 구현했습니다.

| 검증 대상 | 필수값 | 최대 글자 수 |
|---|---|---|
| 일정 제목 | O | 30자 |
| 일정 내용 | O | 200자 |
| 댓글 내용 | O | 100자 |
| 작성자명 | O | 별도 제한 없음 |
| 비밀번호 | O | 별도 제한 없음 |

- null, 빈 문자열 및 공백 입력을 검증합니다.
- length()를 활용하여 문자열 길이를 검증합니다.
- 조건을 만족하지 않으면 IllegalArgumentException을 발생시킵니다.
- @Column을 활용하여 데이터베이스 컬럼의 제약 조건을 설정합니다.

```java
if (request.getTitle() == null || request.getTitle().isBlank()) {
    throw new IllegalArgumentException("제목을 입력해주세요.");
} else if (request.getTitle().length() > 30) {
    throw new IllegalArgumentException(
            "제목은 최대 30자까지 입력할 수 있습니다."
    );
}
```

## 7. 구현 진행 상황

### 필수 과제

- [x] Lv.0 API 명세서 및 ERD 작성
- [x] Lv.1 일정 생성
- [x] Lv.2 일정 조회
- [x] Lv.3 일정 수정
- [x] Lv.4 일정 삭제

### 도전 과제

- [x] Lv.5 댓글 생성
- [x] Lv.6 일정 단건 조회 업그레이드
- [x] Lv.7 사용자 입력값 검증

필수 과제 및 도전 과제의 기능을 모두 구현하였으며,
Postman을 활용하여 정상 요청과 주요 예외 상황을 테스트하였습니다.

## 8. 주요 테스트 결과

| 테스트 항목 | 결과 |
|---|---|
| 일정 생성, 조회, 수정, 삭제 | 성공 |
| 댓글 생성 | 성공 |
| 존재하지 않는 일정에 댓글 작성 방지 | 성공 |
| 일정별 최대 댓글 개수 제한 | 성공 |
| 일정 단건 조회 시 댓글 목록 반환 | 성공 |
| 댓글이 없는 일정 조회 시 빈 리스트 반환 | 성공 |
| 응답 데이터에서 비밀번호 제외 | 성공 |
| 문자열 길이 초과 입력 검증 | 검증 수행 |
| 필수값 누락 및 공백 입력 검증 | 검증 수행 |
| 비밀번호 불일치 검증 | 성공 |

## 9. 향후 개선 사항

- JPA 쿼리 메서드를 활용한 데이터 조회 효율 개선
- 예외 상황에 적합한 HTTP 상태 코드 반환
- 반복되는 입력값 검증 로직 분리
- 비밀번호 암호화 적용
- 동시 요청에 대한 댓글 개수 제한 처리 개선
- 일정 삭제 시 소속된 댓글에 대한 처리 개선