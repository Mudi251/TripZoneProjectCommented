# TripZone Commented Study Guide

이 폴더는 "작동하는 프로젝트"를 넘어 "왜 이렇게 동작하는지 이해하는 프로젝트"로 읽기 위한 해설판입니다.

이 문서는 가장 먼저 읽는 입구입니다.

## 0-0. 이 해설판이 설명하는 방식

이 교재는 그냥 "정답만 빨리 알려주는 문서"가 아니라,
선배 개발자가 옆에서 같이 코드 읽어 주듯 설명하는 걸 목표로 합니다.

조금 더 현실적으로 말해 보면,
"이거 잘못 이해하면 나중에 어디서 막히는지"
"실무에서 이런 실수하면 뭐가 터지는지"
까지 같이 짚어 주는 설명을 목표로 합니다.

예를 들어
- CORS를 대충 넘기면 프론트와 백엔드가 멀쩡한데 브라우저에서만 막히는 상황을 이해 못 할 수 있고
- JWT 흐름을 대충 외우기만 하면 인증은 되는데 왜 `principal`이 null인지 못 좇아갈 수 있고
- DTO를 왜 쓰는지 모르고 Entity를 바로 던지기 시작하면 화면 요구사항이 바뀔 때 코드가 크게 꼬일 수 있습니다.

그래서 이 문서는 그냥 "이게 답입니다" 식으로 끝내지 않고,
"왜 여기서 이걸 조심해야 하는지"까지 같이 설명하려고 합니다.

그래서 설명할 때 아래 기준을 계속 반복합니다.

1. 항상 큰그림부터 먼저 보기
- 이 기능이 사이트 전체에서 무슨 역할인지 먼저 봅니다.
- 프론트엔드, 백엔드, DB, 서버, 인증, API 흐름 중 어디쯤인지 먼저 잡습니다.
- 그 다음에 현재 파일과 메서드로 내려갑니다.

2. 축약어는 무조건 풀어서 보기
- 예: JWT = JSON Web Token
- 예: CORS = Cross-Origin Resource Sharing
- 예: CSRF = Cross-Site Request Forgery

알파벳 몇 글자만 보고 겁먹지 않게,
"풀네임 -> 쉬운 뜻 -> 이 프로젝트에서 왜 필요한지 -> 코드 어디에 나오는지"
순서로 계속 설명합니다.

3. 메서드는 반드시 더 풀어서 보기
메서드를 설명할 때는 그냥
"값 꺼내는 메서드"
"저장하는 메서드"
정도로 퉁치지 않습니다.

아래 5가지를 같이 봅니다.
- 누가 제공하는 메서드인가
- 입력값은 무엇인가
- 반환값은 무엇인가
- 왜 여기서 쓰는가
- 실행 후 흐름이 어디로 이어지는가

그리고 가능하면 여기까지도 같이 봅니다.
- 이 메서드를 잘못 이해하면 어디서 실수하기 쉬운가
- 실무에서는 이 메서드 주변에서 어떤 문제가 자주 생기는가

3-1. 애노테이션 이름만 보고 지나가지 않기
초보자가 진짜 많이 놓치는 부분이 여기예요.

예를 들어
- `@NoArgsConstructor(access = AccessLevel.PROTECTED)`
- `@ManyToOne(fetch = FetchType.LAZY)`
- `@Column(nullable = false, length = 100)`

이런 코드는 애노테이션 이름만 보면 반만 읽은 겁니다.

괄호 안 옵션값도 같이 읽어야 합니다.
- `access = AccessLevel.PROTECTED` 는 "기본 생성자는 만들되 아무 데서나 막 new 하지 못하게 어느 정도 막아 두자"는 뜻에 가깝고
- `fetch = FetchType.LAZY` 는 "연관 데이터를 지금 당장 다 읽지 말고 필요할 때 읽자"는 뜻이고
- `nullable = false` 는 "이 값이 비어 있으면 안 된다"는 뜻입니다.

실무에서는 애노테이션 이름보다
그 안 옵션값을 대충 넘겨서 사고 나는 경우도 정말 많아요.
예를 들어 `LAZY`를 모르고 서비스 바깥에서 연관 객체를 건드리면
나중에 `LazyInitializationException` 같은 걸 만나서 꽤 당황하기 쉽습니다.

그래서 이 해설판은
"애노테이션 이름 -> 옵션값 -> 왜 이런 선택을 했는지 -> 잘못 이해하면 어디서 문제 나는지"
순서로 계속 설명합니다.

3-2. DTO는 "Entity 복사본"이라고 생각하면 꼭 막힌다
DTO를 처음 배울 때
"엔티티랑 비슷하게 생긴 클래스"
정도로 이해하고 넘어가면,
마이페이지나 관리자 페이지 같은 화면을 읽을 때 금방 막히게 됩니다.

DTO는 더 현실적으로 이렇게 보는 게 좋습니다.
- Entity는 DB 원본 설계도
- DTO는 화면이나 API 목적에 맞게 다시 포장한 결과물

예를 들어 마이페이지 홈 화면은
- 회원 이름
- 예약 개수
- 쿠폰 개수
- 최근 결제 요약
정도만 필요할 수 있어요.

그런데 이 값들은 사실
- `User`
- `Booking`
- `UserCoupon`
- `Payment`
여러 엔티티에 흩어져 있습니다.

그래서 서비스는 여러 엔티티에서 필요한 조각만 꺼내서
화면이 딱 쓰기 좋은 DTO로 다시 조립합니다.

이걸 모르고 Entity를 그대로 프론트에 넘기기 시작하면
- 필요 없는 값까지 노출될 수 있고
- 프론트가 원본 구조에 너무 세게 묶이고
- 화면 요구사항이 바뀔 때 백엔드가 크게 흔들릴 수 있어요.

초보자 때는 DTO가 괜히 번거롭게 느껴질 수 있는데,
실무에서는 오히려 DTO를 잘 나눠 둔 코드가 나중에 덜 아픕니다.

4. 쉬운 것도 절대 쉽게 넘기지 않기
초보자에게는
- DTO
- API
- 헤더
- 포트
- principal
- static method
- List
- Map
- Generic(제네릭)
- Collection Framework(컬렉션 프레임워크)
같은 것도 충분히 어렵습니다.

그래서 "이 정도는 알겠지" 하고 생략하지 않고,
필요하면 같은 내용을 다른 표현으로 또 설명합니다.

5. 한 번에 이해 못해도 괜찮게 만들기
이 교재는 한 번 읽고 끝나는 자료가 아닙니다.
두 번, 열 번, 백 번 읽으면서 점점 더 큰 그림이 연결되도록 만드는 자료입니다.

그래서 같은 개념을
- 코드 주석
- md 문서
- html 가이드
- 용어 사전
- 언어 비교 문서
에서 여러 번 다른 각도로 반복합니다.

이 기준을 머리에 두고 읽으면,
처음엔 복잡해 보여도 점점 "아, 이게 이 흐름이구나" 하고 연결되기 시작할 거예요.

특히 막히는 구간이 나오면
"나는 왜 이것도 모르지?" 하고 자책하지 말고,
"좋아, 이건 나중에 진짜 많이 부딪히는 포인트구나"
라고 생각하는 편이 훨씬 좋습니다.

그리고 한 가지를 더 꼭 붙잡아야 합니다.
TripZone 같은 프로젝트를 읽다 보면
- JPA 메서드 이름 조회
- `@Query`
- JPQL
- join
- fetch join
- `@EntityGraph`
가 계속 나옵니다.

초보자는 여기서
"JPA인데 왜 SQL 얘기가 나오지?"
"join은 SQL 아닌가?"
하고 정말 자주 헷갈립니다.

그래서 이 해설판은 JPA와 SQL을 따로 떼지 않고 같이 설명합니다.
특히 [Beginner Glossary](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\05_BEGINNER_GLOSSARY.md)에
아래 내용을 따로 정리해 두었습니다.

- SQL
- JPA와 SQL 차이
- JPQL
- JOIN
- LEFT JOIN
- FETCH JOIN
- JPA 메서드 이름 조회 vs `@Query` vs SQL

이 감각을 잡아두면 repository가 훨씬 덜 마법처럼 보입니다.

## 0. 한눈에 보는 종합 HTML 가이드

- [TripZone Master Guide HTML](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\00_TRIPZONE_MASTER_GUIDE.html)
- [Beginner Glossary](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\05_BEGINNER_GLOSSARY.md)
- [Language Bridge: Java vs JavaScript vs Python vs C](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\06_LANGUAGE_BRIDGE_JAVA_JS_PYTHON.md)
- [Modern Fullstack & AI Guide](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\07_MODERN_FULLSTACK_AND_AI.md)
- [정보처리기사 Bridge](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\08_CERT_BRIDGE_정보처리기사.md)
- [멀티미디어콘텐츠제작전문가 Bridge](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\09_CERT_BRIDGE_멀티미디어콘텐츠제작전문가.md)

이 HTML은 "프로젝트 전체 지도" 역할을 합니다.
- 어떤 기능의 사이트인지
- 프론트 -> 백엔드 -> DB 흐름이 어떻게 이어지는지
- JWT 토큰 인증이 어떻게 동작하는지
- 마이페이지/예약/결제/위시리스트가 어떤 엔티티와 클래스들을 거치는지
- 어려운 부분은 코드 예시까지 같이
한 번에 읽을 수 있게 정리한 문서입니다.

`Beginner Glossary` 문서는
- DTO
- API
- Entity
- Repository
- JWT
- principal
같은 기본 용어를 모르는 사람도 따라올 수 있게 만든 초보자용 사전입니다.

`Language Bridge` 문서는
- 자바
- 자바스크립트
- 파이썬
- C
를 비교해서,
"문법은 달라도 개념은 어떻게 이어지는지"
보여주는 연결 가이드입니다.


## 0-1. 왜 언어 비교 문서도 꼭 같이 봐야 하는가

많은 초보자들이 자바를 어려워하는 이유는 "개념"이 어려워서라기보다,
익숙한 언어와 문법 모양이 달라서 처음에 낯설기 때문입니다.

그래서 이 해설판에서는 `06_LANGUAGE_BRIDGE_JAVA_JS_PYTHON.md`를 꽤 중요하게 다룹니다.

예를 들어,
- Java의 `DTO`는 JavaScript의 "응답용 객체 모양"과 어떻게 비슷한지
- Java의 `Service`는 Python에서 업무 함수를 모아둔 계층처럼 어떻게 이해하면 되는지
- Java의 `Repository`는 "DB 접근 전용 객체"로 어떤 감각으로 보면 되는지
- Java의 클래스/객체/참조 구조를 C의 함수/구조체/포인터 감각과 어떻게 연결하면 좋은지
반복해서 연결해 두었습니다.

처음 자바를 읽을 때 답답하다 싶으면,
코드를 억지로 외우기보다 `Language Bridge` 문서로 다시 돌아가서
"이 개념을 내가 다른 언어에서 이미 어디서 봤지?" 를 연결해 보는 게 훨씬 도움이 됩니다.
## 1. 이 프로젝트를 어떻게 보면 좋은가

이 프로젝트는 크게 4층으로 나눠서 보면 이해가 빨라집니다.

1. 프론트엔드
   - 사용자가 버튼을 누르고 화면을 보는 곳입니다.
   - 별도 프론트 저장소 경로:
     - `C:\SpringBootProject\workspace\real-final-trip-zone\frontend`

2. 컨트롤러(Controller)
   - 프론트에서 들어온 HTTP 요청을 처음 받는 곳입니다.
   - 예:
     - `src/main/java/com/kh/trip/controller/MypageController.java`

3. 서비스(Service)
   - "실제 업무 규칙"을 처리하는 곳입니다.
   - 예:
     - 예약 가능 여부 검사
     - 쿠폰 적용
     - 마이페이지 응답 DTO 조립

4. 리포지토리(Repository) / 엔티티(Entity)
   - DB에서 데이터를 읽고 쓰는 층입니다.
   - 엔티티는 테이블과 연결되고, 리포지토리는 조회/저장 창구입니다.

## 2. 가장 먼저 읽을 추천 순서

### 백엔드 큰 그림
- `src/main/java/com/kh/trip/config/CustomSecurityConfig.java`
- `src/main/java/com/kh/trip/security/JwtAuthenticationFilter.java`
- `src/main/java/com/kh/trip/security/JwtProvider.java`
- `src/main/java/com/kh/trip/security/CustomUserDetailsService.java`

### 마이페이지 기능 흐름
- `src/main/java/com/kh/trip/controller/MypageController.java`
- `src/main/java/com/kh/trip/service/MypageService.java`
- `src/main/java/com/kh/trip/service/MypageServiceImpl.java`
- `src/main/java/com/kh/trip/dto/MypageDTO.java`

### DB와 조회 최적화 이해
- `src/main/java/com/kh/trip/repository/BookingRepository.java`
- `src/main/java/com/kh/trip/repository/PaymentRepository.java`
- `src/main/java/com/kh/trip/repository/MypageBookingRepository.java`
- `src/main/java/com/kh/trip/repository/RoomRepository.java`

### 엔티티 이해
- `src/main/java/com/kh/trip/domain/User.java`
- `src/main/java/com/kh/trip/domain/UserAuthProvider.java`
- `src/main/java/com/kh/trip/domain/Booking.java`
- `src/main/java/com/kh/trip/domain/Room.java`
- `src/main/java/com/kh/trip/domain/Lodging.java`
- `src/main/java/com/kh/trip/domain/Payment.java`
- `src/main/java/com/kh/trip/domain/WishList.java`

## 3. 이 프로젝트에서 꼭 잡아야 하는 질문

코드를 읽을 때 아래 질문을 계속 던지면 실력이 빨리 늡니다.

- 이 요청은 프론트의 어느 화면에서 시작되는가?
- 어떤 URL로 백엔드에 오는가?
- 컨트롤러는 어떤 DTO를 입력으로 받는가?
- 서비스는 어떤 엔티티/리포지토리를 사용해서 어떤 규칙을 수행하는가?
- 최종적으로 어떤 DTO를 프론트로 반환하는가?
- 이 과정에서 인증은 어디서 확인되는가?
- DB를 읽을 때 연관 엔티티는 어떻게 같이 가져오는가?
- 애노테이션 괄호 안 옵션은 왜 이렇게 줬는가?
- 이 DTO는 어느 화면 때문에 이렇게 잘라서 만든 걸까?
- 여기서 흔히 하는 실수는 무엇이고, 실무에서는 어디서 자주 터질까?

## 4. 이 프로젝트에서 자주 보는 기술 키워드

- `@RestController`
  - HTTP 요청을 받아 JSON 응답을 반환하는 클래스

- `@Service`
  - 비즈니스 로직 클래스

- `@Repository`는 보통 인터페이스 대신 `JpaRepository` 확장으로 표현
  - DB 읽기/쓰기 담당

- `@Entity`
  - DB 테이블과 연결되는 클래스

- `@Query`
  - 메서드 이름만으로 부족할 때 직접 JPQL 작성

- `@EntityGraph`
  - 연관 엔티티를 한 번에 같이 읽어서 N+1 문제를 줄이는 도구

- `@Lock(PESSIMISTIC_WRITE)`
  - 동시에 같은 데이터에 접근할 때 충돌을 줄이기 위해 DB row 잠금

- `@Transactional`
  - 서비스 로직을 하나의 트랜잭션으로 묶음

- `OAuth 2.0`
  - 구글/카카오/네이버 같은 외부 로그인 시스템과 안전하게 연결하는 방식

- `Authorization Code`
  - 소셜 로그인에서 access token으로 교환하기 전 잠깐 쓰는 인가 코드

- `ID Token`
  - 특히 구글 로그인에서 사용자 신원 확인용으로 자주 보이는 토큰

## 5. 프론트-백엔드 연결을 볼 때 중요한 파일

### 프론트
- `C:\SpringBootProject\workspace\real-final-trip-zone\frontend\src\lib\appClient.js`
- `C:\SpringBootProject\workspace\real-final-trip-zone\frontend\src\pages\common\LoginPage.jsx`
- `C:\SpringBootProject\workspace\real-final-trip-zone\frontend\src\services\mypageService.js`

### 백엔드
- `src/main/java/com/kh/trip/controller/MypageController.java`
- `src/main/java/com/kh/trip/controller/auth/AuthController.java`
- `src/main/java/com/kh/trip/security/JwtAuthenticationFilter.java`

## 6. 다음 문서

아래 문서를 순서대로 읽으면 전체 그림이 훨씬 선명해집니다.

- [Full Stack Overview](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\01_FULLSTACK_OVERVIEW.md)
- [Auth Token Flow](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\02_AUTH_TOKEN_FLOW.md)
- [Mypage Request Flow](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\03_MYPAGE_REQUEST_FLOW.md)
- [Beginner Glossary](C:\SpringBootProject\workspace\TripZoneProjectCommented\docs\05_BEGINNER_GLOSSARY.md)

### 이번에 security를 읽을 때 꼭 같이 떠올릴 질문

- 일반 로그인과 소셜 로그인의 차이는 어디서 갈라질까?
- 구글은 왜 `idToken`을 검증하고, 카카오/네이버는 왜 `code -> access token` 흐름일까?
- `AuthUserPrincipal`은 어디서 만들어지고 왜 컨트롤러까지 내려올까?
- `SocialUserInfo`는 왜 굳이 공통 DTO로 한 번 더 정리할까?






