package com.kh.trip.security.social;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.


import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SocialUserInfo {
	// SocialUserInfo:
	// 구글/카카오/네이버처럼 서로 다른 소셜 로그인 응답을
	// 우리 서비스 안에서 공통 형식으로 맞춰 담는 DTO다.
	//
	// 왜 중요한가?
	// provider마다 응답 JSON 구조가 다르더라도
	// service 입장에서는 "누구인지 식별할 값, 이메일, 이름, 공급자 코드" 정도만 있으면
	// 회원 생성/조회 로직을 통일해서 처리할 수 있다.
	//
	// 쉽게 말하면:
	// "소셜 로그인용 통역 결과물"이라고 생각하면 된다.

	// providerCode:
	// GOOGLE, KAKAO, NAVER 같은 공급자 구분값
	private String providerCode;
	// providerUserId:
	// 해당 소셜 서비스 안에서의 고유 사용자 번호
	private String providerUserId;
	// email:
	// 서비스 계정 연결이나 기본 프로필 생성에 자주 쓰이는 값
	private String email;
	// userName:
	// 화면에 보여줄 표시 이름 후보
	private String userName;
}
