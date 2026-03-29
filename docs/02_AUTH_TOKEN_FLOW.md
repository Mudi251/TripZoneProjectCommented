# Auth Token Flow

## 1. 로그인은 어디서 시작되는가

프론트 로그인 화면:
- `C:\SpringBootProject\workspace\real-final-trip-zone\frontend\src\pages\common\LoginPage.jsx`

이 파일은 사용자가 입력한
- `loginId`
- `password`
를 `/api/auth/login` 으로 보냅니다.

## 2. 프론트에서 요청을 보내는 코드

프론트 공통 HTTP 유틸:
- `C:\SpringBootProject\workspace\real-final-trip-zone\frontend\src\lib\appClient.js`

마이페이지 API를 실제로 호출하는 서비스:
- `C:\SpringBootProject\workspace\real-final-trip-zone\frontend\src\services\mypageService.js`

여기서 중요한 포인트:
- `postJson("/api/auth/login", body)` 형태로 요청
- 로그인 성공 후 받은 `accessToken`, `refreshToken`을 프론트 세션 저장소에 기록
- 이후 다른 API 호출 때 `Authorization: Bearer <accessToken>` 헤더 자동 추가

즉 프론트는 보통 이렇게 동작합니다.
1. 로그인 페이지가 `/api/auth/login` 호출
2. 로그인 성공 응답에서 `accessToken` 수신
3. 이후 `fetchMyPageHome()` 같은 함수가 `getJson("/api/mypage/home")` 호출
4. `appClient.js`가 자동으로 Bearer 토큰을 헤더에 추가
5. 백엔드 JWT 필터가 이 헤더를 먼저 읽음

## 3. 백엔드에서 토큰은 어떻게 사용되는가

핵심 파일:
- `src/main/java/com/kh/trip/config/CustomSecurityConfig.java`
- `src/main/java/com/kh/trip/security/JwtAuthenticationFilter.java`
- `src/main/java/com/kh/trip/security/JwtProvider.java`
- `src/main/java/com/kh/trip/security/CustomUserDetailsService.java`
- `src/main/java/com/kh/trip/security/AuthUserPrincipal.java`

## 4. 토큰 인증 흐름

```mermaid
sequenceDiagram
  participant FE as Frontend
  participant Filter as JwtAuthenticationFilter
  participant Provider as JwtProvider
  participant UserService as CustomUserDetailsService
  participant Security as SecurityContext
  participant Controller as Controller

  FE->>Filter: Authorization: Bearer ACCESS_TOKEN
  Filter->>Provider: validateToken(token)
  Provider-->>Filter: true / false
  Filter->>Provider: getTokenType(token)
  Provider-->>Filter: ACCESS
  Filter->>Provider: getUserNo(token)
  Provider-->>Filter: userNo
  Filter->>UserService: loadUserByUserNo(userNo)
  UserService-->>Filter: AuthUserPrincipal
  Filter->>Security: setAuthentication(authentication)
  Filter->>Controller: 다음 필터/컨트롤러로 전달
```

처음 보면 이 흐름이 너무 길어 보여서 겁먹기 쉬워요.
그런데 크게 보면 사실 3단계예요.

1. 프론트가 토큰을 헤더에 실어 보낸다
2. 백엔드 필터가 토큰이 믿을 만한지 검사한다
3. 믿을 만하면 현재 로그인 사용자(principal)로 바꿔 컨트롤러까지 넘긴다

이 3단계만 먼저 머리에 넣어두면,
세부 클래스가 조금 많아 보여도 훨씬 덜 무섭습니다.

## 5. 각 클래스의 역할

### JwtProvider
- JWT 토큰 생성
- JWT 토큰 검증
- 토큰에서 claims 꺼내기

초보자 포인트:
- 이 클래스는 토큰을 "문자열"로만 다루는 게 아니라
- `userNo`, `roleNames`, `tokenType` 같은 값을 넣고 꺼내는 담당자라고 보면 이해가 쉽습니다.
- 여기서 자주 하는 실수는
  "validateToken만 true면 끝난 거 아닌가?"라고 생각하는 것입니다.
  실제로는 그 뒤에
  - ACCESS / REFRESH 구분
  - userNo 추출
  - DB 재조회
  - principal 생성
  흐름이 더 이어집니다.

토큰 안에 들어가는 대표 정보:
- `userNo`
- `userName`
- `roleNames`
- `tokenType`

선배처럼 한마디 덧붙이면:
여기서 자주 하는 실수는 "토큰만 valid면 끝"이라고 생각하는 거예요.
그런데 실무에선 그 뒤에
- 이게 access인지 refresh인지
- 누구 토큰인지
- 지금도 권한이 같은지
를 더 봐야 안전합니다.

### JwtAuthenticationFilter
- 모든 요청 앞에서 `Authorization` 헤더 확인
- Bearer 토큰이면 검증
- 정상 토큰이면 사용자 인증 객체를 만들어 `SecurityContext`에 저장

중요:
- 이 필터가 먼저 실행되기 때문에 컨트롤러는 토큰 파싱 코드를 직접 가질 필요가 없습니다.
- 컨트롤러는 그냥 `principal`만 받아서 userNo를 쓰면 됩니다.

### CustomUserDetailsService
- userNo 또는 loginId를 바탕으로 실제 사용자 정보 조회
- `AuthUserPrincipal` 객체 생성

이유:
- 로그인 시점에는 `loginId/password` 기준 조회
- 로그인 후 토큰 인증 시점에는 `userNo` 기준 조회
- 두 흐름 모두 최종 목표는 `AuthUserPrincipal` 생성입니다.

실무 포인트:
- 토큰 안에 userNo가 있다고 해서 거기 적힌 정보만 믿고 끝내면
  계정 비활성화나 권한 변경을 놓칠 수 있습니다.
- 그래서 꽤 많은 프로젝트가
  `토큰 -> 식별값 추출 -> DB 재조회 -> principal 재생성`
  흐름을 씁니다.

### AuthUserPrincipal
- Spring Security가 "현재 로그인 사용자"로 쓰는 객체
- 컨트롤러에서 `@AuthenticationPrincipal`로 받을 수 있는 객체

쉽게 말하면:
- 토큰 그 자체도 아니고
- User 엔티티 그 자체도 아니고
- "시큐리티가 지금 로그인 사용자라고 인정한 작업용 사용자 객체"
라고 생각하면 이해가 쉽습니다.

## 5-1. 일반 로그인과 소셜 로그인은 어디서 갈라질까

- 일반 로그인:
  - 사용자가 `loginId`, `password` 입력
  - 백엔드가 `UserAuthProvider`에서 LOCAL 계정 조회
  - 비밀번호 해시 비교
  - 성공하면 JWT 발급

- 소셜 로그인:
  - 프론트가 구글/카카오/네이버 로그인 완료 결과를 받음
  - 백엔드가 그 결과가 진짜인지 provider 서버에 다시 확인
  - `SocialUserInfo`로 공통 형식 정리
  - 회원 조회/생성 후 JWT 발급

초보자 포인트:
- 겉으로 보면 둘 다 "로그인"이지만,
  내부에서는 출발점이 꽤 다릅니다.
- 이 차이를 이해하면 `UserAuthProvider`, `SocialUserInfo`, provider별 verifier가 왜 존재하는지 훨씬 덜 헷갈립니다.

## 6. 왜 토큰만 믿지 않고 DB를 다시 조회하는가

토큰 안에 사용자 번호가 있어도, 백엔드는 그걸 곧바로 "완전한 사용자 정보"로 쓰지 않습니다.

이유:
- 사용자가 비활성화됐을 수 있음
- 권한이 바뀌었을 수 있음
- 최신 사용자 상태를 기준으로 인증해야 함

그래서 흐름은 보통:
- 토큰에서 `userNo` 꺼냄
- DB에서 다시 사용자 조회
- 그 결과로 인증 객체 생성

## 7. 컨트롤러에서는 어떻게 쓰는가

예:
- `@AuthenticationPrincipal AuthUserPrincipal principal`

이렇게 받으면 컨트롤러는 직접 토큰을 파싱하지 않아도 됩니다.

컨트롤러 입장에서는 이미 필터가 인증을 끝냈기 때문에:
- 현재 로그인 사용자 번호
- 로그인 아이디
- 권한
같은 값을 `principal`에서 바로 꺼내 쓰면 됩니다.

## 8. 실무에서 꼭 이해해야 하는 포인트

- 로그인 요청은 "아이디/비밀번호"를 보내는 단계
- 로그인 성공 후에는 "토큰"으로 인증하는 단계
- 토큰은 프론트가 헤더에 넣고
- 백엔드는 필터가 읽어서
- `principal`로 바꿔 컨트롤러에 전달한다

마이페이지 예시로 연결하면:
1. 프론트 `mypageService.js` 가 `/api/mypage/home` 요청
2. `appClient.js` 가 `Authorization` 헤더 추가
3. `JwtAuthenticationFilter` 가 토큰 검증
4. `CustomUserDetailsService` 가 DB에서 사용자 재조회
5. `MypageController` 가 `@AuthenticationPrincipal` 로 현재 사용자 받음
6. `MypageServiceImpl` 이 `userNo` 로 예약/결제/쿠폰/위시리스트 데이터를 모아 DTO 반환

이 흐름을 이해하면
- 로그인
- 인증
- 인가
- 마이페이지 사용자 구분
이 한 번에 연결됩니다.

그리고 정말 많이 하는 실수를 하나 더 말하면,
"컨트롤러에서 토큰 문자열을 직접 까서 쓰고 싶어지는" 순간이 있어요.
그런데 그 길로 가면 인증 로직이 여기저기 흩어져서 나중에 꼭 지저분해집니다.
그래서 이 프로젝트처럼
"필터에서 인증 끝내고, 컨트롤러는 principal만 받는 구조"
를 익숙하게 만들어 두는 게 실무에서 꽤 큰 힘이 됩니다.
