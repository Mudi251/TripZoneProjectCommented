# Language Bridge: Java vs JavaScript vs Python vs C

이 문서는 "언어가 달라서 생기는 두려움"을 줄이기 위한 비교 가이드입니다.

목표:
- 자바스크립트를 먼저 배운 사람이 자바를 덜 낯설게 느끼게 하기
- 파이썬을 먼저 배운 사람이 자바 구조를 이해하기 쉽게 만들기
- C를 먼저 배운 사람이 자바의 클래스/객체/참조를 덜 낯설게 느끼게 하기
- 자바를 배우는 사람이 다른 언어도 더 빨리 받아들이게 하기

핵심 메시지:
**문법은 달라도, 개념은 생각보다 많이 같습니다.**

처음엔 언어가 다르면 완전히 다른 세상처럼 보일 수 있어요.
특히 자바를 처음 볼 때는
"왜 이렇게 길지?"
"파이썬이나 자바스크립트보다 훨씬 답답한데?"
하는 느낌이 들기 쉽습니다.
그런데 여기서 너무 빨리 겁먹지 않는 게 중요해요.
겉모양은 달라도, 속에서 반복되는 개념은 생각보다 많이 겹칩니다.

---

## 1. 가장 먼저 기억할 것

처음엔 언어가 완전히 달라 보여도,
실제로는 아래 개념이 비슷하게 반복됩니다.

- 변수
- 함수 / 메서드
- 조건문
- 반복문
- 클래스
- 객체
- 리스트/배열
- 딕셔너리/맵/객체
- 예외 처리
- 모듈/패키지/import
- 메모리와 참조 감각

즉,
"새 언어를 배우는 것"은
"완전히 새로운 세상을 배우는 것"이 아니라
"익숙한 개념을 다른 문법으로 다시 읽는 것"에 더 가깝습니다.

이 감각이 잡히면 새 언어를 볼 때 덜 흔들립니다.
좋은 개발자는 모든 문법을 외운 사람이라기보다,
"아, 이 언어에선 이 개념을 이런 모습으로 표현하는구나"
하고 빠르게 연결하는 사람에 더 가깝거든요.

---

## 2. 변수 선언 비교

### Java
```java
String name = "TripZone";
int count = 3;
```

### JavaScript
```javascript
const name = "TripZone";
let count = 3;
```

### Python
```python
name = "TripZone"
count = 3
```

### 초보자 포인트
- 자바는 타입을 직접 적는 경우가 많다.
- 자바스크립트와 파이썬은 변수 선언이 더 자유롭다.
- 자바가 더 엄격해서 처음엔 답답할 수 있지만, 큰 프로젝트에서는 타입이 큰 도움을 준다.

---

---

---

## 2-1. 짧은 코드와 좋은 코드는 같은 말이 아니다

초보자들이 언어를 비교할 때 제일 많이 하는 오해가 있어요.
바로 "더 짧게 쓰이는 언어가 더 좋은 언어인가?" 하는 질문입니다.

결론부터 말하면, 꼭 그렇지는 않습니다.

우리가 코드를 볼 때는 보통 아래를 같이 봐야 합니다.

- 코드가 짧은가
- 읽기 쉬운가
- 실행 효율이 좋은가
- 실수하기 쉬운가
- 팀으로 같이 고치기 좋은가

예를 들어,
- Python은 정말 짧고 읽기 좋게 느껴질 때가 많습니다.
- Java는 같은 일을 더 길게 적는 것처럼 보일 수 있습니다.
- 하지만 Java는 타입과 구조가 분명해서 협업할 때 훨씬 안전할 때가 많습니다.
- C는 아주 직접적이고 제어력이 강하지만, 메모리 관리 부담이 큽니다.

즉, "짧다"와 "좋다"와 "빠르다"는 같은 뜻이 아닙니다.
이 구분을 이해하면 언어 비교를 훨씬 건강하게 할 수 있습니다.

실무에서도 여기서 많이 갈립니다.
짧게만 짠 코드는 처음엔 시원해 보여도,
팀으로 유지보수할 때는 오히려 읽기 어려워질 수 있어요.
반대로 자바처럼 조금 장황해 보여도,
타입과 구조가 분명해서 나중에 덜 꼬이는 경우가 꽤 많습니다.
## 3-1. C를 먼저 배운 사람이 자바를 볼 때

C를 먼저 배운 사람은 자바를 보면 보통 이런 지점에서 낯설 수 있어요.

- `struct` 대신 `class`가 나온다
- 포인터를 직접 많이 안 보는데도 객체가 참조처럼 움직인다
- 메모리를 `malloc/free`로 직접 관리하지 않는다
- 함수가 클래스 안의 메서드 형태로 많이 들어 있다

그런데 감각을 이렇게 바꾸면 이해가 빨라집니다.

- Java의 객체는 "참조로 다루는 값"이라는 점에서 포인터 감각과 닿아 있습니다.
- Java의 클래스는 C의 구조체보다 더 큰 개념으로, 데이터 + 메서드를 함께 묶습니다.
- Java의 메모리 관리는 GC가 많이 맡기 때문에, 초보자는 로직에 더 집중할 수 있습니다.

즉 C를 배웠다면 자바를 완전히 새로 배우는 게 아니라,
`구조체 + 함수 + 포인터 감각`을 더 안전하고 큰 구조로 확장해 간다고 생각하면 좋습니다.

이렇게 연결해서 보면 C를 배운 경험도 절대 헛되지 않아요.
오히려 메모리와 구조를 먼저 고민해 본 사람은
자바 객체와 참조를 이해할 때 생각보다 빨리 감을 잡는 경우가 많습니다.
## 3. 함수 / 메서드 비교

### Java
```java
public String getUserName() {
    return userName;
}
```

### JavaScript
```javascript
function getUserName() {
  return userName;
}
```

### Python
```python
def get_user_name():
    return user_name
```

### 초보자 포인트
- 자바에서는 반환 타입(`String`)과 접근제어자(`public`)를 자주 적는다.
- 자바스크립트/파이썬은 훨씬 간단해 보인다.
- 하지만 결국 세 언어 모두 "값을 받아 처리하고 결과를 반환한다"는 점은 같다.

---

## 4. 클래스와 객체 비교

### Java
```java
public class User {
    private String email;
}
```

### JavaScript
```javascript
class User {
  constructor(email) {
    this.email = email;
  }
}
```

### Python
```python
class User:
    def __init__(self, email):
        self.email = email
```

### 초보자 포인트
- 자바는 클래스 구조가 더 엄격하고 길다.
- 자바스크립트/파이썬은 상대적으로 짧다.
- 하지만 세 언어 모두 "관련 데이터와 기능을 묶는다"는 목적은 같다.

---

## 5. 리스트 / 배열 비교

### Java
```java
List<String> names = List.of("A", "B", "C");
```

### JavaScript
```javascript
const names = ["A", "B", "C"];
```

### Python
```python
names = ["A", "B", "C"]
```

### 초보자 포인트
- 자바는 `List<String>`처럼 안에 무엇이 들어가는지도 타입으로 적는다.
- 자바스크립트와 파이썬은 더 간단해 보이지만, 큰 규모에서는 타입 정보가 없는 만큼 헷갈릴 때도 있다.

---

## 6. 객체 / 딕셔너리 / 맵 비교

### Java
```java
Map<String, String> result = Map.of("result", "SUCCESS");
```

### JavaScript
```javascript
const result = { result: "SUCCESS" };
```

### Python
```python
result = {"result": "SUCCESS"}
```

### 초보자 포인트
- 자바의 `Map`
- 자바스크립트의 객체(object)
- 파이썬의 dict

이 셋은 자주 비슷한 역할을 합니다.
키와 값 쌍으로 데이터를 저장하는 구조라고 생각하면 됩니다.

다만 여기서 하나 꼭 구분해 두면 좋아요.

- Java의 `Map`은 타입을 같이 적는 경우가 많아서 구조가 더 분명합니다.
- JavaScript 객체는 훨씬 자유롭고 빠르게 만들기 좋습니다.
- Python `dict`도 유연해서 빠른 실험과 데이터 가공에 강합니다.

그래서 짧게 쓰기엔 JS/Python 쪽이 더 편할 때가 많고,
팀 프로젝트에서 안전하게 유지보수하기엔 Java 쪽이 더 든든할 때가 많습니다.
이 차이를 같이 보는 눈이 생기면 언어 비교가 훨씬 건강해져요.

---

## 7. null / undefined / None 비교

### Java
- `null`

### JavaScript
- `null`
- `undefined`

### Python
- `None`

### 초보자 포인트
- "값이 없음"을 표현하는 방식이 언어마다 다르다.
- 자바스크립트는 `null`과 `undefined`가 둘 다 있어서 초보자가 더 헷갈릴 수 있다.
- 자바와 파이썬은 상대적으로 단순하다.

이 부분도 실무에서 꽤 중요해요.
초보자 때는 "값 없음이면 다 비슷한 거 아닌가?" 싶을 수 있는데,
여기 감각이 약하면 나중에 API 응답 처리에서 엄청 헷갈립니다.

예를 들어
- Java 백엔드에서 `null`
- JavaScript 프론트에서 `undefined`
- Python 데이터 처리에서 `None`

이런 값들이 섞이기 시작하면,
"왜 화면에 아무것도 안 나오지?"
"왜 조건문이 생각대로 안 타지?"
같은 문제를 자주 만나게 됩니다.

그래서 언어를 바꿔 배울수록
"값이 없다"를 이 언어는 어떤 모양으로 표현하는지
계속 의식하는 습관이 중요합니다.

---

## 8. 조건문 비교

### Java
```java
if (user == null) {
    throw new RuntimeException();
}
```

### JavaScript
```javascript
if (!user) {
  throw new Error();
}
```

### Python
```python
if user is None:
    raise Exception()
```

### 초보자 포인트
- 문법은 달라도 "조건이 참이면 실행"은 같다.
- 자바는 괄호와 중괄호가 강하게 보이고,
- 파이썬은 들여쓰기가 중요하다.

---

---

## 8-1. 구조체와 클래스 감각 비교

### C
```c
struct User {
    long userNo;
    char* userName;
};
```

### Java
```java
public class User {
    private Long userNo;
    private String userName;
}
```

### 초보자 포인트
- C의 `struct`는 데이터를 묶는 느낌이 강합니다.
- Java의 `class`는 데이터뿐 아니라 메서드도 함께 묶습니다.
- 그래서 자바는 "데이터와 동작을 한 팀으로 묶는다"는 객체지향 느낌이 더 강합니다.

---

## 8-2. 포인터와 참조 감각 비교

### C 감각
- 주소를 직접 다룰 수 있음
- 포인터 연산 가능
- 메모리 해제 책임이 개발자에게 있음

### Java 감각
- 객체는 참조로 다뤄짐
- 하지만 주소를 직접 만지지 않음
- 메모리 정리는 GC가 많이 맡아 줌

### 초보자 포인트
C를 먼저 배운 사람은 자바를 볼 때
"포인터가 없는데 왜 객체를 다른 메서드에 넘겨도 값이 유지되지?"
에서 헷갈릴 수 있어요.

이때는
"자바도 참조 개념은 있지만, 포인터를 직접 만지지 못하게 감싸 둔 것"
이라고 생각하면 이해가 훨씬 쉽습니다.
## 9. 예외 처리 비교

### Java
```java
try {
    return userRepository.findById(userNo)
        .orElseThrow(() -> new RuntimeException("not found"));
} catch (Exception e) {
    throw e;
}
```

### JavaScript
```javascript
try {
  const response = await fetch(url);
} catch (error) {
  throw error;
}
```

### Python
```python
try:
    user = repo.find_by_id(user_no)
except Exception as e:
    raise e
```

### 초보자 포인트
- 세 언어 모두 "에러가 나면 잡아서 처리할 수 있다"는 개념은 같다.
- 자바는 예외 타입 개념이 조금 더 강하고,
- 자바스크립트는 비동기 코드와 자주 연결되고,
- 파이썬은 문법이 가장 짧은 편이다.

---

## 10. import 비교

### Java
```java
import com.kh.trip.domain.User;
```

### JavaScript
```javascript
import { getJson } from "../lib/appClient";
```

### Python
```python
from myapp.user import User
```

### 초보자 포인트
- 세 언어 모두 "다른 파일/모듈의 코드를 가져다 쓴다"는 개념은 같다.
- 자바는 패키지 경로가 길게 보일 수 있다.

---

## 11. Java의 Controller / JS의 fetch / Python의 API 코드 연결

### Java 백엔드
```java
@GetMapping("/home")
public MypageDTO.HomeResponse getHome(@AuthenticationPrincipal AuthUserPrincipal principal) {
    return mypageService.getHome(principal.getUserNo());
}
```

### JavaScript 프론트
```javascript
export async function fetchMyPageHome() {
  const data = await getJson("/api/mypage/home");
  return data;
}
```

### Python으로 비슷하게 생각하면
```python
def fetch_my_page_home():
    data = request_api("/api/mypage/home")
    return data
```

### 초보자 포인트
- 자바 백엔드는 "요청을 받는 쪽"
- 자바스크립트 프론트는 "요청을 보내는 쪽"
- 파이썬으로 생각하면 함수 호출 흐름 자체는 크게 다르지 않다

---

## 12. Java의 DTO를 JS/Python 감각으로 보기

### Java DTO
```java
public class UserDTO {
    private Long userNo;
    private String userName;
}
```

### JavaScript 감각
```javascript
const user = {
  userNo: 1,
  userName: "홍길동",
};
```

### Python 감각
```python
user = {
    "userNo": 1,
    "userName": "홍길동",
}
```

### 초보자 포인트
- 자바 DTO는 "타입이 있는 응답 객체"
- 자바스크립트/파이썬에서는 딕셔너리/객체처럼 느껴도 된다
- 다만 자바는 클래스 형태로 더 엄격하게 정의해 두는 편이다

### C 감각으로 DTO를 보면
DTO는 구조체를 떠올리면 꽤 이해하기 쉽습니다.
다만 자바 DTO는 단순히 필드만 있는 구조체 느낌에서 끝나지 않고,
검증, 직렬화, getter/setter, 클래스 분리 같은 실무 구조가 더 붙는다고 생각하면 됩니다.

---

## 13. Java의 Repository를 Python/JS 감각으로 보기

### Java
```java
userRepository.findById(userNo)
```

### JavaScript 감각
```javascript
db.users.findById(userNo)
```

### Python 감각
```python
user_repo.find_by_id(user_no)
```

### 초보자 포인트
- 언어가 달라도 핵심 개념은 "데이터를 가져오는 전용 객체"다
- 자바의 Repository는 실무에서 꽤 중요한 패턴이다

### C 감각으로 Repository를 보면
C에서는 보통 DB 접근 함수를 파일 단위로 묶어 둘 수 있습니다.
자바의 Repository는 그보다 더 구조화된 "DB 접근 전용 인터페이스/객체"라고 생각하면 됩니다.

---

## 14. Java의 Service를 Python/JS 감각으로 보기

### Java
```java
public UserDTO getUser(Long userNo) {
    User user = userRepository.findById(userNo)...;
    return entityToDTO(user);
}
```

### JavaScript 감각
```javascript
function getUser(userNo) {
  const user = userRepository.findById(userNo);
  return toUserDto(user);
}
```

### Python 감각
```python
def get_user(user_no):
    user = user_repo.find_by_id(user_no)
    return to_user_dto(user)
```

### 초보자 포인트
- 서비스는 언어가 달라도 "업무 규칙 처리"라는 성격이 매우 비슷하다

---

## 15. 자바가 특히 낯설게 느껴지는 이유

자바스크립트/파이썬을 먼저 배운 사람은 자바를 볼 때 보통 이런 점이 낯설 수 있습니다.

- 타입을 많이 적는다
- 클래스/메서드 선언이 길다
- `public`, `private`, `Long`, `List<UserDTO>` 같은 문법이 많다
- 파일이 더 잘게 나뉘어 있다

그런데 이건 나쁜 점만은 아닙니다.
프로젝트가 커질수록
- 구조가 분명해지고
- 협업이 쉬워지고
- 타입 덕분에 실수를 빨리 찾기 쉽습니다.

---

## 16. 언어를 넘어서 공통으로 잡아야 할 것

진짜 중요한 건 문법보다 아래 개념입니다.

1. 입력값이 어디서 오나
2. 어떤 함수/메서드가 받나
3. 어떤 데이터 구조로 바꾸나
4. 어디에 저장하나
5. 어떤 결과를 반환하나

이 다섯 가지는
- 자바
- 자바스크립트
- 파이썬
어디를 가도 거의 계속 반복됩니다.

---

## 17. 마지막 한 줄

새 언어를 배울 때 가장 좋은 태도는
"이 문법은 낯설다"에서 멈추지 않고
"아, 이건 내가 다른 언어에서 알던 그 개념이구나"
라고 연결해서 보는 것입니다.

그 습관이 생기면
- 자바를 배우면서 자바스크립트를 더 잘 이해하고
- 파이썬을 배우면서 자바를 더 잘 비교하고
- 결국 어떤 언어를 만나도 겁먹지 않게 됩니다.

---

## 18. TripZone에서 이 언어 비교를 어떻게 써먹으면 좋은가

이제 이 비교를 실제 프로젝트 읽기에 바로 연결해 볼게요.

### 18-1. Controller는 어떤 감각으로 보면 좋을까

TripZone의 Controller는
"요청을 처음 받는 입구"입니다.

- Java에서는 `@RestController` + `@GetMapping`, `@PostMapping`
- JavaScript에서는 Express의 라우터 핸들러
- Python에서는 Flask/FastAPI의 route 함수

처럼 떠올리면 훨씬 편합니다.

#### Java 예시
```java
@GetMapping("/home")
public MypageDTO.HomeResponse getHome(@AuthenticationPrincipal AuthUserPrincipal principal) {
    return mypageService.getHome(principal.getUserNo());
}
```

이 코드는 어렵게 보이지만 사실 구조는 단순합니다.
- `/home` 요청을 받는다
- 로그인한 사용자 정보를 `principal`로 받는다
- 그 사용자 번호를 서비스에 넘긴다
- 서비스가 만든 응답 DTO를 그대로 돌려준다

즉 JavaScript나 Python에서 보면
"route handler가 service function을 부르고 결과를 반환한다"
와 거의 같은 그림입니다.

### 18-2. Service는 왜 따로 둘까

초보자들이 여기서 많이 묻습니다.
"그냥 Controller 안에서 다 하면 안 되나요?"

짧게 말하면,
작은 프로젝트에서는 가능할 수도 있지만,
실무에서는 업무 규칙이 커질수록 Controller가 금방 무거워지기 때문입니다.

TripZone에서 Service는 이런 역할을 합니다.
- 여러 Repository를 동시에 호출
- 예약 가능 여부 검사
- 사용자 소유권 확인
- DTO 조립
- 상태 변경 규칙 처리

즉 Service는
JavaScript의 "비즈니스 로직 함수 모음"
또는 Python의 "도메인 처리 계층"
처럼 이해하면 좋습니다.

### 18-3. Repository는 SQL 파일이 아니라 '데이터 창구'다

자바 초보자들은 Repository를 처음 보면
"이게 DAO랑 뭐가 다르지?"
"왜 인터페이스인데 동작하지?"
에서 막히곤 합니다.

TripZone에서는 Repository를
"엔티티를 DB에서 읽고 저장하는 전용 창구"
라고 이해하면 충분합니다.

예를 들어,
```java
userRepository.findById(userNo)
bookingRepository.findMyBookings(userNo, pageable)
```

이런 코드는 결국
- 필요한 데이터를 찾고
- Service 쪽으로 넘겨주고
- Service가 그 데이터를 가공해서 DTO로 돌려주는
흐름 안에 있습니다.

### 18-4. DTO는 프론트와 대화하기 위한 포장 상자다

JavaScript를 먼저 배운 사람은 DTO를 보면
"그냥 객체 아닌가?" 싶을 수 있어요.
그 생각, 절반은 맞습니다.

정말 쉽게 말하면 DTO는
프론트와 백엔드가 주고받는 데이터를
의미 있게 포장해 둔 자바 클래스입니다.

- 프론트 JavaScript에서는 보통 plain object로 보입니다.
- Python에서는 dict나 응답 모델처럼 느껴질 수 있습니다.
- Java에서는 타입이 분명한 클래스로 정의해 둡니다.

TripZone의 `MypageDTO.WishlistItem` 같은 클래스는
결국 프론트 마이페이지 화면에 필요한 데이터를
딱 맞는 모양으로 담기 위해 존재합니다.

### 18-5. Entity는 화면용 객체가 아니라 DB 중심 객체다

이 부분은 반복해서 강조해도 지나치지 않습니다.

- DTO는 화면/요청/응답 중심
- Entity는 DB/테이블 중심

TripZone에서 `User`, `Booking`, `Payment` 같은 Entity는
JPA가 DB 테이블과 연결하기 위해 사용하는 객체입니다.

그래서 실무에서는 보통 Entity를 프론트로 바로 던지지 않고,
Service에서 필요한 값만 꺼내 DTO로 바꿔 보냅니다.

이걸 이해하면
"왜 DTO 파일이 이렇게 많지?"
라는 답답함이 훨씬 줄어듭니다.

### 18-6. Java를 읽을 때 추천하는 번역 습관

코드를 볼 때 속으로 이렇게 번역해 보세요.

- `Controller` = 요청 받는 입구
- `Service` = 업무 규칙 처리자
- `Repository` = DB 창구
- `Entity` = DB와 연결된 모델
- `DTO` = 화면/요청/응답용 포장 상자
- `principal` = 로그인한 현재 사용자 정보
- `Pageable` = 몇 페이지를 어떤 정렬로 볼지에 대한 요청 조건

이 번역 습관이 생기면,
자바 문법이 아직 낯설어도 구조는 꽤 빠르게 읽히기 시작합니다.

### 18-7. 마지막 조언

자바를 볼 때 겁먹지 않아도 되는 이유는,
여기 있는 대부분의 개념이 사실 이미 다른 언어에도 존재하기 때문입니다.

겉모양이 좀 더 엄격할 뿐,
결국 하는 일은 같습니다.
- 값을 받는다
- 검증한다
- 필요한 데이터를 찾는다
- 가공한다
- 결과를 돌려준다

이 다섯 줄기만 놓치지 않으면,
자바도 분명히 손에 익습니다.

---

## 18-1. 언어별 장단점을 아주 현실적으로 보면

아래 표는 "어떤 언어가 무조건 더 좋다"가 아니라,
"어떤 상황에서 어떤 장점이 드러나는가"를 보기 위한 표입니다.

| 언어 | 코드 길이 느낌 | 읽기 쉬움 | 실행 효율/제어 | 유지보수/협업 | 초보자가 자주 느끼는 점 |
| --- | --- | --- | --- | --- | --- |
| Java | 길게 느껴질 수 있음 | 익숙해지면 구조가 잘 보임 | 안정적이고 서버 개발에 강함 | 매우 강함 | 처음엔 장황하고 답답함 |
| JavaScript | 짧고 유연함 | 프론트 흐름과 잘 붙음 | 런타임 특성상 주의할 점 많음 | 팀 규칙 없으면 흔들릴 수 있음 | 금방 되지만 가끔 왜 되는지 헷갈림 |
| Python | 매우 짧고 읽기 쉬움 | 입문자 친화적 | 자동화/데이터 쪽 강점 큼 | 구조를 스스로 잘 잡아야 함 | 쉬워 보여서 구조를 놓치기 쉬움 |
| C | 매우 직접적 | 문법은 단순해 보여도 쉽진 않음 | 제어력과 성능 이해에 강함 | 안전장치가 적어서 부담 큼 | 메모리/포인터에서 많이 막힘 |

### 선배가 꼭 해주고 싶은 말
- Java는 "길어서 나쁜 언어"가 아닙니다. 큰 프로젝트에서 길이가 안전장치가 되는 경우가 많아요.
- Python은 "짧아서 다 좋은 언어"도 아닙니다. 짧은 만큼 구조를 내가 더 잘 잡아야 할 때가 있습니다.
- JavaScript는 화면 개발에서 정말 강력하지만, 자유로운 만큼 실수도 숨어들기 쉽습니다.
- C는 어려운 언어가 맞지만, 컴퓨터가 어떻게 움직이는지 감각을 키워주는 데 정말 강합니다.
## 18-2. 같은 기능을 볼 때 어떤 언어가 더 짧아 보이는가

예를 들어 "사용자 1명을 찾아 DTO처럼 돌려준다"는 감각을 비교해 볼게요.

### Java
```java
public UserDTO getUser(Long userNo) {
    User user = userRepository.findById(userNo)
            .orElseThrow(() -> new RuntimeException("User not found"));
    return entityToDTO(user);
}
```

### Python 느낌
```python
def get_user(user_no):
    user = user_repo.find_by_id(user_no)
    if user is None:
        raise Exception("User not found")
    return to_user_dto(user)
```

### JavaScript 느낌
```javascript
function getUser(userNo) {
  const user = userRepository.findById(userNo);
  if (!user) throw new Error("User not found");
  return toUserDto(user);
}
```

### C 느낌
```c
UserDTO get_user(long user_no) {
    User* user = find_user_by_id(user_no);
    if (user == NULL) {
        error("User not found");
    }
    return to_user_dto(user);
}
```

### 여기서 꼭 봐야 할 포인트
- Python/JavaScript/C 쪽이 더 짧아 보일 수 있습니다.
- 하지만 Java는 반환 타입, 예외 흐름, 객체 구조가 더 선명하게 보일 때가 많습니다.
- 실무에서는 "짧아서 좋다"보다 "오래 읽어도 덜 헷갈리나"도 정말 중요합니다.
## 18-3. TripZone에서는 왜 Java 스타일이 특히 중요할까

TripZone처럼
- 엔티티가 많고
- 역할이 나뉘고
- 프론트/백엔드/DB가 함께 움직이고
- 팀원 여러 명이 같이 작업하는 프로젝트에서는

코드가 조금 길더라도 아래가 중요해집니다.

- 누가 어떤 타입을 쓰는지 바로 보이는가
- DTO와 Entity가 분리되어 있는가
- Controller / Service / Repository 역할이 분명한가
- 실수했을 때 어디서 잘못됐는지 빨리 찾을 수 있는가

그래서 이 프로젝트에서는 Java의 장점이 꽤 크게 드러납니다.
특히 협업, 유지보수, 책임 분리 측면에서요.

