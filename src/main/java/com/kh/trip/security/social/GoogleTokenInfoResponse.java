package com.kh.trip.security.social;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GoogleTokenInfoResponse {
	// GoogleTokenInfoResponse:
	// 구글 tokeninfo API가 응답으로 보내주는 JSON을 자바 객체로 받아 담는 DTO다.
	//
	// 왜 이런 클래스가 따로 필요할까?
	// 구글은 JSON 문자열로 응답을 보내고,
	// RestTemplate은 "이 JSON을 어떤 자바 타입으로 바꿔야 하는지" 알아야 한다.
	// 그때 이 클래스가 일종의 번역 틀이 된다.
	//
	// 쉽게 말하면:
	// "구글 응답을 자바가 읽기 편한 형태로 옮겨 담는 상자"라고 생각하면 된다.

	// sub:
	// subject의 줄임말이다.
	// 구글이 이 사용자를 식별하는 고유값이다.
	// 일반적으로 providerUserId로 쓰기 좋다.
	private String sub;
	// email:
	// 구글 계정 이메일
	private String email;
	// name:
	// 구글 프로필 이름
	private String name;
	// aud:
	// audience의 줄임말이다.
	// "이 토큰이 어떤 클라이언트 앱을 대상으로 발급됐는가?"를 뜻한다.
	// 이 값을 우리 서비스의 client-id와 비교해야
	// 남이 발급받은 토큰을 잘못 받아들이는 실수를 줄일 수 있다.
	private String aud;
}
