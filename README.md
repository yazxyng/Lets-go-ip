# 렛츠 GO!입 (Lets-go-ip)

> 마감일에서 거꾸로, 오늘은 한 장만. 직업계고 입시 역산 플래너

마이스터고·특성화고 입시를 준비하는 중학생을 위한 서비스입니다.<br>
"자소서 완성하기" 같은 큰 할 일 대신, 바로 손이 가는 작은 카드를 하루 1~2장 보여줍니다.

## 주요 기능 (MVP 목표)
- **입시 역산:** 마감일을 입력하면 전형 파악·자소서·포트폴리오·면접 일정을 거꾸로 배치
- **저부담 카드:** 타이머 없이, 작은 행동과 가벼운 완료 기준
- **자동 재역산:** 밀려도 남은 기간에 맞춰 다시 정렬
- **재료함:** 카드에 남긴 메모를 자소서·면접 재료로 모아보기

## 기술 스택
- Backend: Java, Spring Boot, Spring Data JPA
- Database: PostgreSQL
- Frontend: React, JavaScript

## 폴더 구조
```
├── server/   # Spring Boot API
└── client/   # 웹 (화면마다 src/pages 안에 폴더 하나)
```

## 실행 방법
서버 (Java 17+, 로컬은 H2 메모리 DB라 따로 설치할 것 없음)
```bash
cd server
./gradlew bootRun
```
API 문서: http://localhost:8080/swagger-ui.html

클라이언트 (Node.js)
```bash
cd client
npm install
npm run dev
```
화면: http://localhost:5173 (`/api/*` 요청은 서버로 전달)

운영 DB(Neon)로 실행할 때는 `server/.env.example`을 `server/.env`로 복사해 접속 정보를 채운 뒤 실행합니다.
```bash
cd server
SPRING_PROFILES_ACTIVE=prod ./gradlew bootRun
```

## 서버 배포 (Render)
`main`에 합쳐진 코드가 자동으로 배포됩니다. 설정은 `render.yaml`과 `server/Dockerfile`에 있습니다.
1. Render에서 **New > Blueprint**를 누르고 이 저장소를 고릅니다.
2. `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`에 `server/.env`와 같은 값을 넣습니다.
3. 배포가 끝나면 `https://[서버 주소]/health`에서 `ok`가 나오는지 확인합니다.
4. 화면을 배포하면 환경 변수 `CORS_ALLOWED_ORIGINS`에 화면 주소를 넣습니다.

무료 요금제는 15분 동안 요청이 없으면 서버가 꺼지고, 다음 요청 때 다시 켜집니다. API 문서는 로컬에서만 열립니다.

## 화면 배포 (Vercel)
`main`에 합쳐진 코드가 자동으로 배포됩니다. 설정은 `client/vercel.json`에 있습니다.
1. Vercel에서 이 저장소를 가져옵니다.
2. **Root Directory**를 `client`로 고르고 배포합니다. 환경 변수는 없습니다.

`/api/*` 요청은 Render 서버로 전달됩니다. 서버 주소가 바뀌면 `client/vercel.json`도 고칩니다.

## 선배 후기 공개하기
후기는 팀이 읽어본 뒤에만 보입니다. Neon의 **SQL Editor**에서 처리합니다.
```sql
-- 확인을 기다리는 후기
select id, school_name, topic, admission_year, content from app.reviews where not approved order by id;

-- 공개 (숫자는 위에서 본 id)
update app.reviews set approved = true where id = 1;

-- 공개하지 않을 후기 삭제 (되돌릴 수 없음)
delete from app.reviews where id = 1;
```
욕설, 광고, 이름·연락처, 실제 면접 문제가 들어 있으면 공개하지 않습니다.

## 오류 제보와 문의 처리하기
지금 화면은 팀 이메일로 문의를 받습니다. `POST /inquiries`로 받은 내용은 Neon의 **SQL Editor**에서 보고, 답은 가입한 이메일로 보냅니다.
```sql
-- 확인을 기다리는 제보와 문의
select i.id, i.type, i.school_name, i.content, i.created_date, u.email
from app.inquiries i join app.users u on u.id = i.user_id
where not i.resolved order by i.id;

-- 처리 완료 (숫자는 위에서 본 id)
update app.inquiries set resolved = true where id = 1;
```
이메일은 답할 때만 쓰고 다른 곳에 옮겨 적지 않습니다.

## 진행 상황
- [x] DB 설계 및 카드 데이터
- [x] 회원가입·로그인 (아이디, 비밀번호)
- [x] 가입 정보 (이름, 생년월일, 거주 지역, 이메일, 약관 동의)
- [x] 비밀번호 복구 코드, 회원 탈퇴
- [x] 초기 설정 API
- [x] 오늘의 카드·재역산
- [x] 완료·쉬는 날 처리
- [x] 재료함
- [x] 학교 검색 (이름·지역·유형·계열)
- [x] 목표 학교 저장, 설정 수정
- [x] 준비 요약, 면접 꿀팁
- [x] 선배 후기, 후기 모아보기
- [x] 학과·분야 검색
- [x] 저장한 학교, 학교별 디데이
- [x] 성적 기록장
- [x] 서버 배포
- [x] 정보 수정, 하루 권장 카드 수, 오류 제보·문의, 자주 묻는 질문 API
- [x] 시작, 로그인, 회원가입 화면
- [x] 홈, 학교찾기, 마이페이지 화면
- [x] 플래너, 준비 화면
- [x] 학과에 맞는 면접 모의 질문과 답변
- [x] 카드에 글 쓰기, 재료함 화면

## 데이터 출처
- 학교 정보: [교육부 하이파이브 특성화고·마이스터고 학교현황](https://www.data.go.kr/data/15174574/fileData.do) (공공데이터포털, 2026년 12월 27일 내려받음)
- 학과 정보: [나이스 교육정보 개방 포털](https://open.neis.go.kr) 학급정보 (2026학년도, 2026년 12월 27일 내려받음)
