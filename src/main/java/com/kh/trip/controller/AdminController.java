package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.
// [study] 지금 이 클래스는 아직 비어 있지만, 그래서 오히려 구조 공부용으로는 중요하다.
// [study] 왜냐하면 "컨트롤러 자리를 먼저 잡아두고, 나중에 기능을 채워 넣는 방식"이 실무에서도 자주 나오기 때문이다.
// [study] 초보자는 빈 클래스를 보면 "이건 쓸모없는 파일인가?" 하고 지나치기 쉬운데, 사실은 URL 입구를 어떤 책임으로 묶을지 미리 정해 둔 흔적일 수 있다.


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
	// @RestController는
	// "이 클래스는 HTTP 요청을 받고, 주로 JSON 응답을 돌려주는 컨트롤러다"
	// 라고 스프링에게 알려주는 애노테이션이다.
	//
	// @RequestMapping("/api/v1/admin")은
	// 이 컨트롤러 아래 메서드들이 기본적으로 /api/v1/admin 경로 아래에 매달린다는 뜻이다.
	// 나중에 관리자 회원목록, 승인, 통계 같은 API가 생기면
	// 이 클래스가 그 공통 입구 역할을 맡게 된다.
	//
	// @RequiredArgsConstructor는
	// final 필드가 생겼을 때 생성자를 자동으로 만들어 주입받게 도와준다.
	// 지금은 필드가 없어서 체감이 약하지만,
	// 나중에 AdminService를 붙이면 왜 필요한지 바로 감이 올 거다.
	//
	// 이 파일은 지금 메서드가 없어서 허전해 보일 수 있다.
	// 그런데 초보자 때 여기서 하나 꼭 기억해 두면 좋다.
	// 실무에서는 "기능이 아직 안 들어왔더라도 URL 책임을 먼저 묶어 두는" 경우가 정말 많다.
	//
	// 예를 들어 나중에
	// - 관리자 회원목록 조회
	// - 호스트 승인/거절
	// - 운영 통계
	// - 이벤트 관리
	// 같은 기능이 들어오면,
	// 전부 제각각 흩뿌리는 대신 /api/v1/admin 아래로 묶는 편이 구조를 읽기 훨씬 쉽다.
	//
	// 즉 이 빈 클래스는 "아직 덜 만든 파일"이기도 하지만,
	// 동시에 "관리자 API를 어디서부터 어디까지 묶을지 설계한 흔적"이기도 하다.
	// 초보자는 빈 파일을 보면 쓸모없다고 지나치기 쉬운데,
	// 실제 협업에서는 이런 자리 잡기가 나중에 꽤 큰 차이를 만든다.

}
