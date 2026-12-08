# 📖 AI 표지 생성 도서 관리 시스템

도서를 등록·수정·삭제하고, OpenAI로 생성한 AI 표지를 도서에 저장하는 웹 서비스이다.  
React 프론트엔드와 Spring Boot REST API를 연동해, 기존 json-server 기반 화면을 JPA와 H2 데이터베이스를 쓰는 백엔드로 전환한다.

### 주요 기능

- 도서 목록 조회, 제목·저자 키워드 검색, 상세 조회
- 입력값 검증을 거친 도서 등록, 변경한 항목만 반영하는 부분 수정, 삭제
- 도서를 등록한 회원만 수정·삭제할 수 있는 작성자 권한 확인
- OpenAI로 표지를 생성하고 Data URL로 저장해 상세 화면에 표시
- 회원 기반 댓글 작성
- 공통 형식의 오류 응답

### API 명세

| Method | URL | 설명 | 성공 응답 |
|--------|-----|------|-----------|
| GET | `/books` | 도서 전체 목록 | 200 |
| GET | `/books?keyword={값}` | 제목·저자 키워드 검색 | 200 |
| GET | `/books/{id}` | 도서 상세 | 200 |
| POST | `/books` | 도서 등록 (입력값 검증) | 201 |
| PATCH | `/books/{id}` | 전달한 항목만 부분 수정, 표지 저장 | 200 |
| DELETE | `/books/{id}` | 도서 삭제 | 204 |
| POST | `/books/{id}/comments` | 댓글 작성 (로그인 필요) | 201 |

<br/>

## 구현 흐름

### 1. 도메인과 계층 설계

| 엔티티 | 테이블 | 주요 데이터 |
|--------|--------|-------------|
| `Book` | `books` | 제목, 저자, 내용, 표지 이미지, 등록 회원, 등록·수정 시각 |
| `User` | `users` | 이메일(유니크), 비밀번호 해시, 닉네임, 권한, 가입 시각 |
| `Comment` | `comments` | 댓글 내용, 대상 도서, 작성 회원, 등록·수정 시각 |
| `BookReaction` | `book_reactions` | 도서, 회원, 좋아요·싫어요, `(book_id, user_id)` 유니크 |


### 2. 도서 조회

- `findAll(keyword)`: 키워드가 없거나 공백이면 전체 목록, 있으면 제목 또는 저자에 키워드가 포함된 도서를 대소문자 구분 없이 검색
- `findById(id)`: 결과가 없으면 예외 발생
- `@DataJpaTest` 기반 `BookRepositoryTest`로 저장·조회, 키워드 검색, 수정, 삭제 4건 검증

### 3. 등록·수정·삭제

- 등록은 `BookRequest`와 `@Valid`로 제목·내용 공백을 막고, 로그인한 회원을 도서 작성자로 연결
- 수정은 `null`이 아닌 필드만 반영하고, 전달하지 않은 값은 기존 값 유지
- 수정·삭제는 작성자 여부를 확인하고, 작성자가 아니면 `403 Forbidden`을 반환
- 프론트엔드는 원본과 비교해 변경된 필드만 PATCH로 보내고, 변경이 없으면 요청 없이 안내

### 4. 예외 처리와 트랜잭션

- 존재하지 않는 도서는 `BookNotFoundException`("해당 도서를 찾을 수 없습니다.")으로 처리하고, 수정·삭제 때도 `findById`로 존재 여부 확인
- 등록·수정·삭제에는 `@Transactional`, 조회에는 `@Transactional(readOnly = true)`를 적용해 실패 시 변경 롤백

### 5. 전역 예외 처리

`@RestControllerAdvice`의 `GlobalExceptionHandler`가 컨트롤러 예외를 공통 JSON으로 반환

| 예외 | 상태 |
|------|------|
| `BookNotFoundException` | 404 |
| `@Valid` 검증 실패, 잘못된 JSON, ID 타입 오류 | 400 |
| 로그인 필요, 로그인 정보 불일치 | 401 |
| 이미 등록된 이메일 | 409 |

```json
{
  "status": 400,
  "message": "입력값이 올바르지 않습니다.",
  "timestamp": "2026-12-07T10:30:00",
  "errors": { "title": "제목은 비워둘 수 없습니다." }
}
```

### 6. AI 표지 생성과 저장

1. 도서를 먼저 등록한다.
2. React에서 OpenAI API를 직접 호출해 표지를 생성합한다.
3. 생성된 이미지의 Data URL을 `PATCH /books/{id}`로 보내 저장한다.
4. 저장된 표지를 도서 상세 화면에 표시한다.

표지 저장 시 서버에서 다음을 검증

- `data:image/`로 시작하지 않는 값은 `400` ("표지는 이미지 Data URL이어야 합니다.")
- 도서 등록자가 아닌 회원은 `403` ("작성자만 수정·삭제할 수 있습니다.")
- 로그인하지 않은 요청은 `401` ("로그인이 필요합니다.")

<br/>

## 트러블슈팅

| 문제 | 원인 | 해결 |
|------|------|------|
| `키워드_검색` 테스트에서 `Expected size: 2 but was: 3` | `@DataJpaTest`도 `data.sql`을 실행해 시드 데이터(`Spring 입문`)가 검색 결과에 섞임 | 시드에 없는 키워드(`HIBERNATE`)로 테스트 데이터 변경 |
| 사용자 없이 도서를 저장할 수 없음 (`books.user_id` NOT NULL) | `Book.user`가 `optional = false` | `optional = false` 제거 |
| `@DataJpaTest`가 `@SpringBootConfiguration`을 찾지 못함 | 테스트 클래스가 `java` 루트 아래 `repository` 패키지에 있었음 | `com.example.bookmanager.api.repository` 패키지로 이동 |
