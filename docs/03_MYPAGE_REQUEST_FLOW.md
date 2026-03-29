# Mypage Request Flow

## 1. 마이페이지가 왜 따로 중요한가

마이페이지는 "한 화면"처럼 보이지만 실제로는 여러 도메인이 모인 집합입니다.
처음엔 이걸 보고 "그냥 회원 페이지 아닌가?" 싶을 수 있어요.
그런데 실무에선 오히려 이런 화면이 제일 많은 걸 끌어모읍니다.
그래서 마이페이지를 잘 읽으면
DTO, 서비스 조립, 인증, 페이지네이션, 상태값 처리 감각을 한 번에 키우기 좋아요.

마이페이지 안에는 보통 아래 정보가 함께 존재합니다.
- 회원 프로필
- 예약
- 쿠폰
- 마일리지
- 결제
- 위시리스트
- 문의

즉 마이페이지는 한 테이블이 아니라, 여러 도메인의 데이터를 "사용자 기준으로 재조립"하는 영역입니다.

그래서 서비스 코드가 조금 길어지더라도, 화면에서 바로 쓰기 좋은 DTO를 만들어주는 것이 중요합니다.
이걸 무시하고 엔티티를 대충 이어 붙이면,
처음엔 빨라 보여도 나중에 화면 요구사항이 조금만 바뀌어도 훨씬 크게 꼬이기 쉽습니다.

## 2. 마이페이지 핵심 파일

- Controller
  - `src/main/java/com/kh/trip/controller/MypageController.java`
- Service
  - `src/main/java/com/kh/trip/service/MypageService.java`
  - `src/main/java/com/kh/trip/service/MypageServiceImpl.java`
- DTO
  - `src/main/java/com/kh/trip/dto/MypageDTO.java`

## 3. 요청 흐름 예시

### 예시 A. 홈 화면

프론트:
- `mypageService.fetchMyPageHome()`
- 호출 URL:
  - `/api/mypage/home`

백엔드:
- `MypageController.getHome(...)`
- `MypageServiceImpl.getHome(userNo)`

DB 조회:
- 사용자
- 예약
- 쿠폰
- 결제
- 위시리스트

응답:
- `MypageDTO.HomeResponse`

### 예시 B. 위시리스트

프론트:
- `fetchMyWishlist()`
- 실제 코드:
  - `C:\SpringBootProject\workspace\real-final-trip-zone\frontend\src\services\mypageService.js`

백엔드:
- `MypageController.getWishlist(...)`
- `MypageServiceImpl.getWishlist(userNo)`

리포지토리:
- `WishListRepository.findByUserId(userNo, Pageable.unpaged())`

응답:
- `MypageDTO.WishlistResponse`

## 4. 예약 생성 흐름

```mermaid
sequenceDiagram
  participant FE as Frontend
  participant C as MypageController
  participant S as MypageServiceImpl
  participant RoomRepo as RoomRepository
  participant BookingRepo as MypageBookingRepository
  participant CouponRepo as UserCouponRepository
  participant DB as Oracle

  FE->>C: POST /api/mypage/bookings
  C->>S: createBooking(userNo, request)
  S->>RoomRepo: findByRoomNo(roomNo) with lock
  RoomRepo->>DB: 객실 조회 + row lock
  DB-->>RoomRepo: room
  S->>S: 날짜/인원/상태 검증
  S->>BookingRepo: countOverlappingBookings(...)
  BookingRepo->>DB: 겹치는 예약 수 조회
  DB-->>BookingRepo: count
  S->>CouponRepo: 쿠폰 조회(선택)
  S->>BookingRepo: save(booking)
  BookingRepo->>DB: insert booking
  DB-->>BookingRepo: saved booking
  S-->>C: BookingCreatedResponse
  C-->>FE: JSON 응답
```

## 5. 왜 DTO가 큰가

`MypageDTO`는 초보자가 보면 "왜 이렇게 클래스가 많지?" 싶을 수 있습니다.

이유는 단순합니다.

화면마다 필요한 응답 모양이 다르기 때문입니다.

예:
- 홈 화면은 `overview`, `menus`, `profileSummary`가 필요
- 결제 화면은 `summary`, `items`가 필요
- 위시리스트는 `items`만 필요

즉 엔티티를 그대로 넘기는 대신:
- 화면에 필요한 구조
- 프론트가 바로 쓰기 좋은 이름
로 DTO를 설계한 것입니다.

여기서 선배처럼 한마디 하자면,
마이페이지 같은 화면은 "원본 데이터"보다 "화면에서 당장 쓸 수 있는 구조"가 훨씬 중요해요.
그래서 DTO가 커지는 건 나쁜 신호라기보다,
여러 도메인을 한 화면으로 잘 묶어냈다는 신호일 때도 많습니다.

여기서 꼭 기억할 것:
- `User`, `Booking`, `Payment`, `WishList` 는 DB 원본(Entity)
- `MypageDTO.*` 는 화면 출력용 결과(DTO)
- 즉 Service가 중간 번역기 역할을 한다

예를 들어:
- `BookingItem.lodgingName`
  - 그냥 Booking 테이블 컬럼이 아니다
  - `Booking -> Room -> Lodging` 로 타고 가서 꺼낸 값이다
- `PaymentItem.roomName`
  - `Payment -> Booking -> Room` 경로에서 나온다
- `WishlistItem.name`
  - `WishList -> Lodging` 에서 나온다

그래서 DTO를 볼 때는
"이 필드는 어느 Entity에서 왔을까?"
를 계속 역추적하는 습관이 중요하다.

## 6. 왜 리포지토리 메서드가 여러 개 추가되는가

마이페이지는 "사용자 기준 모아보기" 화면입니다.

그래서 기본 CRUD만으로는 부족하고:
- 사용자 번호 기준
- 최신순 정렬
- 삭제 제외
- 연관 엔티티 동시 조회
같은 조건이 자주 필요합니다.

그래서 아래 메서드들이 중요해집니다.
- `findMypageBookings`
- `findMypagePayments`
- `findMypageMileage`
- `findMypageCoupons`
- `findMypageInquiries`

초보자용 한 줄 정리:
- Repository는 "DB 원본 데이터를 가져오는 클래스"
- DTO는 "화면에 내보낼 결과 구조"
- Service는 "원본 데이터를 결과 구조로 바꾸는 클래스"

## 7. 초보자가 이 흐름을 공부할 때 체크할 것

- 컨트롤러 입력 파라미터는 무엇인가?
- 서비스가 어떤 리포지토리를 몇 개 쓰는가?
- 리포지토리가 어떤 엔티티를 반환하는가?
- 서비스가 엔티티를 DTO로 어떻게 바꾸는가?
- 프론트는 이 DTO를 어떤 상태 변수에 넣고 화면에 그리는가?

이 5개를 반복해서 추적하면 "풀스택 데이터 흐름"이 눈에 보이기 시작합니다.
