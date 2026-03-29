# Frontend Backend File Map

이 문서는 "백엔드 코드 한 줄"과 "프론트 화면 한 장면"을 연결해서 보는 지도입니다.
초보자는 여기서 정말 많이 막혀요.
백엔드만 보면 백엔드대로 따로 놀고,
프론트만 보면 프론트대로 따로 노는 느낌이 들기 쉽거든요.
그래서 이 문서는 일부러 두 쪽을 한 줄로 이어서 보게 만들려고 만든 지도입니다.

프론트 저장소 경로:
- `C:\SpringBootProject\workspace\real-final-trip-zone\frontend`

## 1. 공통 HTTP 요청 파일

### 프론트
- `src/lib/appClient.js`

역할:
- `fetch()`를 공통 함수로 감싼다.
- 요청 body가 있으면 `Content-Type: application/json`을 붙인다.
- 로그인 후 저장된 `accessToken`이 있으면 `Authorization: Bearer ...` 헤더를 붙인다.
- 응답이 실패면 `Error` 객체로 바꿔 화면 코드가 처리하기 쉽게 한다.

이 파일을 먼저 보는 습관이 좋은 이유도 분명해요.
실무에서 API가 안 붙는 문제는 생각보다 자주
"백엔드 로직"보다
"헤더가 안 붙었네?"
"에러를 여기서 삼켜버렸네?"
같은 공통 클라이언트 파일에서 시작하거든요.

백엔드와 연결 포인트:
- 백엔드는 `Authorization` 헤더를 `JwtAuthenticationFilter`에서 읽는다.

## 2. 로그인 화면

### 프론트
- `src/pages/common/LoginPage.jsx`

역할:
- 사용자가 `loginId`, `password` 입력
- `/api/auth/login` 호출
- 성공 시 토큰/사용자 정보를 프론트 세션에 저장

### 백엔드에서 이어지는 지점
- `controller/auth/AuthController`
- `service/auth/AuthServiceImpl`
- `security/CustomUserDetailsService`
- `security/JwtProvider`

## 3. 마이페이지 공통 서비스

### 프론트
- `src/services/mypageService.js`

역할:
- 마이페이지 화면들이 호출할 API 함수를 모아둔다.
- 예:
  - `fetchMyPageHome()`
  - `fetchMyProfile()`
  - `fetchMyBookings()`
  - `fetchMyWishlist()`

### 백엔드 대응
- `MypageController`
- `MypageServiceImpl`
- 각종 mypage 전용 repository 메서드

## 4. 위시리스트 예시

### 프론트 파일
- `src/pages/user/MyWishlistPage.jsx`
- `src/services/mypageService.js`

### 실제 호출
- `GET /api/mypage/wishlist`

### 백엔드 파일
- `src/main/java/com/kh/trip/controller/MypageController.java`
- `src/main/java/com/kh/trip/service/MypageServiceImpl.java`
- `src/main/java/com/kh/trip/repository/WishListRepository.java`

### 데이터 흐름
1. 화면 진입
2. `fetchMyWishlist()` 실행
3. 백엔드 `/api/mypage/wishlist` 호출
4. 백엔드가 `WishlistResponse` 반환
5. 프론트가 `wishlistRows` 상태값에 저장
6. `map()`으로 화면 렌더링

## 5. 예약 생성 예시

### 프론트에서 필요한 일반 흐름
- 객실 선택
- 날짜 선택
- 인원 선택
- 쿠폰 선택
- 예약 생성 API 호출

### 백엔드 대응
- `MypageController.createBooking`
- `MypageServiceImpl.createBooking`
- `RoomRepository.findByRoomNo`
- `MypageBookingRepository.countOverlappingBookings`

### 실무 포인트
- 프론트는 "폼 데이터 수집" 중심
- 백엔드는 "검증 + 재고 체크 + 저장" 중심

## 6. 왜 이 파일 맵이 중요한가

실무에서는 버그가 났을 때 아래 식으로 따라갑니다.

- 화면에서 버튼 클릭 안 된다
  - 프론트 컴포넌트 확인
- 요청은 나가는데 401 난다
  - `appClient.js` 헤더 확인
  - `JwtAuthenticationFilter` 확인
- 응답은 오는데 화면 값이 이상하다
  - 백엔드 DTO 확인
  - 프론트 state 저장 위치 확인

즉 "프론트 한 파일"과 "백엔드 한 파일"을 연결해서 보는 습관이 매우 중요합니다.

이 습관이 없으면 어디서 힘들어지냐면,
화면은 멀쩡해 보이는데 응답이 이상할 때
"프론트 탓인가, 백엔드 탓인가, DTO 탓인가, 토큰 탓인가"
를 전혀 분리하지 못하게 됩니다.
반대로 이 파일 맵 감각이 있으면 디버깅 속도가 훨씬 빨라져요.
