# 렛츠 GO!입 (lets-go-ip)

마이스터고·특성화고 입시를 준비하는 중학생용 플래너. 마감일 기준으로 작은 행동 카드를 거꾸로 배치하고, 밀리면 남은 기간에 맞춰 다시 짠다.

- 마감: 12월 30일 (MVP)
- 현재 단계: **화면 만들기.** 백엔드는 배포까지 끝났다. 디자인이 나온 화면만 만든다.

## 제품 원칙
- 타이머를 쓰지 않는다. 행동의 크기를 작게 한다.
- 사용자가 할 일을 직접 쪼개지 않는다.
- 밀려도 경고나 죄책감을 주는 표현을 쓰지 않는다. ("미완료 N건" 금지)
- 거창한 AI 없이 카드 데이터와 규칙만으로 동작한다.

## 기술 스택
- 백엔드: Java 17+, Spring Boot, Gradle
- Spring Web, Spring Data JPA, Validation, Lombok
- DB: PostgreSQL (로컬·테스트는 H2)
- API 문서: springdoc-openapi (Swagger)
- 프론트: React + JavaScript, react-router-dom. TypeScript는 쓰지 않는다.

## 구조
```
lets-go-ip/
├── client/src/
│   ├── pages/        # 화면마다 폴더 하나 (Login/Login.jsx, Login.css)
│   ├── components/   # 여러 화면에서 쓰는 조각
│   ├── img/icons/    # 아이콘 svg. Icon 컴포넌트에서 파일 이름으로 쓴다
│   ├── styles/       # 여러 화면에서 쓰는 버튼, 입력칸 모양
│   ├── index.css     # 색, 글꼴, PC 바깥 배경
│   ├── usePlans.js   # 전체 일정 불러오기, 카드 완료와 취소
│   ├── useNotes.js   # 카드에 적은 글 (재료함)
│   └── api.js        # 서버 요청, 로그인 토큰
└── server/src/main/java/com/letsgoip/
    ├── user/      # 회원가입, 목표 학교·마감일
    ├── auth/      # 로그인, 로그아웃, 토큰
    ├── card/      # 카드 원본
    ├── plan/      # PlanController, PlanService, Scheduler
    ├── progress/  # 완료, 쉬는 날
    ├── special/   # 특수 일정 (시험 기간처럼 쉬거나 한 장만 하는 기간)
    ├── note/      # 메모 (재료함)
    ├── interview/ # 면접 모의 질문과 답변
    ├── saved/     # 저장한 학교
    ├── photo/     # 프로필 사진
    ├── inquiry/   # 오류 제보, 문의
    ├── faq/       # 자주 묻는 질문
    ├── grade/     # 성적 기록장 (환산 점수는 만들지 않는다)
    └── global/    # 예외 처리, 설정, 토큰 확인
```

## DB
| 테이블 | 주요 컬럼 |
|---|---|
| users | id, login_id, password_hash, recovery_code_hash, name, birth_date, region, email, terms_agreed_date, school_id, school_type, department, start_date, deadline, stage, daily_cards |
| login_sessions | user_id, token_hash, expires_on |
| cards | id, track, priority, d_day, title, done_criteria, merge_group, tip |
| completions | user_id, card_id, done_date |
| busy_days | user_id, date |
| special_periods | user_id, name, start_date, end_date, daily_cards |
| notes | user_id, card_id, text, photo_urls |
| interview_answers | user_id, question_id, text |
| grades | user_id, school_year, semester, subject, achievement, score |
| reviews | school_id, school_name, topic, content, admission_year, created_date, approved |
| saved_schools | user_id, school_id, deadline |
| user_photos | user_id, image |
| inquiries | user_id, type, school_id, school_name, content, created_date, resolved |

- track: 전형 파악 / 자소서 / 포트폴리오 / 면접
- priority: 필수(MUST) / 권장(SHOULD) / 여유(EXTRA)

## API
| 메서드 | 경로 | 역할 |
|---|---|---|
| POST | /users | 회원가입과 초기 설정, 토큰 발급 |
| POST | /auth/login, /auth/logout | 로그인, 로그아웃 |
| GET | /auth/login-ids/{loginId} | 아이디 중복 확인 |
| POST | /auth/email-check | 이메일 중복 확인 |
| POST | /auth/password-reset | 복구 코드로 비밀번호 새로 정하기 |
| GET, PUT | /users/me | 내 설정 보기, 수정 |
| PUT | /users/me/profile | 정보 수정 (아이디, 비밀번호, 이메일은 지금 비밀번호 확인) |
| GET, PUT, DELETE | /users/me/photo | 프로필 사진 (화면에서 작게 줄인 JPEG) |
| PUT | /users/me/plan-setting | 준비 상태, 하루 권장 카드 수 |
| POST | /users/me/recovery-code | 복구 코드 새로 받기 |
| POST | /users/me/withdrawal | 회원 탈퇴 |
| GET | /plans/today | 오늘의 카드 (컨디션은 쿼리) |
| GET | /plans | 전체 일정 |
| GET | /plans/summary | 원서·면접 준비 요약, 별, 오늘의 특수 일정 이름 |
| GET | /interview-tips | 면접 꿀팁 |
| GET | /interview-questions | 내 목표 학과에 맞는 면접 모의 질문과 내 답변 |
| PUT | /interview-questions/{id}/answer | 답변 저장 (비우면 삭제) |
| GET | /faqs | 자주 묻는 질문 |
| POST | /inquiries | 오류 제보, 문의 (지금 화면은 이메일로 받아서 쓰지 않는다) |
| GET | /schools, /schools/{id}, /schools/fields | 학교 검색, 상세, 분야 목록 |
| GET | /saved-schools, /saved-schools/{schoolId} | 저장한 학교와 디데이, 학교 하나의 디데이 |
| PUT, DELETE | /saved-schools/{schoolId} | 학교 저장, 해제 |
| PUT | /saved-schools/{schoolId}/deadline | 저장한 학교의 원서 마감일 입력 |
| GET, POST | /schools/{id}/reviews | 선배 후기 보기, 쓰기 |
| GET | /reviews | 모든 학교의 선배 후기 모아보기 |
| PUT, DELETE | /cards/{id}/completion | 완료, 취소 |
| PUT, DELETE | /busy-days/{date} | 쉬는 날 지정, 해제 |
| PUT, DELETE | /busy-days?from=&to= | 쉬는 날을 기간으로 지정, 해제 |
| GET, POST | /special-periods | 특수 일정 보기, 등록 (하루 0장이나 1장) |
| DELETE | /special-periods/{id} | 특수 일정 지우기 |
| PUT | /cards/{id}/note | 메모 저장 |
| GET | /notes | 재료함 |
| GET, POST | /grades | 성적 모아보기, 적기 |
| PUT, DELETE | /grades/{id} | 성적 고치기, 지우기 |

## 재역산 규칙
일정은 저장하지 않고 완료 기록과 쉬는 날, 특수 일정으로 요청마다 계산한다.

1. 하루 최대 2장. 마이페이지에서 1~5장으로 바꿀 수 있다
2. 넘치면 여유 카드, 그다음 권장 카드를 접는다
3. 그래도 넘치면 같은 merge_group의 필수 카드를 최대 3개까지 묶는다
4. 그래도 넘치면 하루 장수를 늘리고 응답에 표시한다
5. 특수 일정에서 한 장만 하기로 한 날은 늘리지 않는다. 남은 날이 모두 그런 날일 때만 늘린다

필수 카드는 접지 않는다. 오늘 완료한 카드는 오늘 분량에 포함해, 다음 카드가 계속 밀려오지 않게 한다.

## 코드 규칙
- `Scheduler`는 Spring·DB에 의존하지 않는 순수 자바로 작성하고 `today`를 인자로 받는다.
- 날짜는 `LocalDate`, "오늘"은 `Asia/Seoul` 기준.
- 엔티티를 API 응답으로 직접 반환하지 않고 DTO를 쓴다.
- `Scheduler`를 바꾸면 JUnit 테스트를 함께 고친다. (여유 있음, 늦게 시작, 쉬는 날, 마감 지남)
- 비밀번호·DB 접속 정보는 커밋하지 않고 환경 변수로 주입한다.

## 면접 모의 질문 규칙
- 질문은 `resources/data/interview-questions.json`에 미리 써 둔다. AI로 만들지 않는다.
- 공통 질문과, 목표 학과의 대표 분야(`Field.mainOf`) 하나의 질문만 보여준다.
- 실제 면접 문제를 그대로 옮기지 않는다. 화면에는 모의 질문이라 실제와 다를 수 있다고 적는다.

## 화면 규칙
- 휴대폰 너비로만 만들고 PC에서는 가운데에 보여준다. (최대 430px, 바깥은 베이지)
- 그라데이션 배경은 PC에서도 끊기지 않게 양옆 끝까지 이어서 칠한다. (`common.css`의 `.gradient-page` 사용)
- 로그인한 뒤의 화면은 `AppLayout` 안에 넣는다. 아래 메뉴는 휴대폰 너비로 화면 맨 아래에 고정한다.
- css는 화면 폴더 안에 두고, 클래스 이름은 화면 이름으로 시작한다. (`.login-input`)
- 색은 `index.css`의 변수를 쓴다.

## MVP에서 하지 않는 것
- 소셜 로그인, Spring Security 필터 (토큰 헤더 확인 인터셉터만 사용, 비밀번호 암호화는 `spring-security-crypto`)
- 만 14세 미만 가입 (보호자 동의를 확인할 방법이 아직 없음)
- 이름, 생년월일, 거주 지역, 이메일, 프로필 사진(선택) 외의 개인정보 수집. 로그인은 아이디와 비밀번호로 한다.
- 메모에 사진 올리기 (텍스트 메모 먼저)
