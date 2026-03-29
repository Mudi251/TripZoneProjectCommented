package com.kh.trip.security.social;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * 구글에서 발급한 ID Token을 검증하고 사용자 정보를 추출하는 클래스
 * 
 * - 프론트엔드에서 전달한 구글 로그인용 idToken을 검증 - 구글 tokeninfo API를 호출하여 payload 정보 확인 -
 * 사용자 식별값(sub), 이메일, 이름을 추출하여 GoogleUserInfo로 반환
 */
@Component
public class GoogleTokenVerifier {
	// GoogleTokenVerifier:
	// 프론트가 구글 로그인 후 전달한 idToken이 진짜인지 확인하고,
	// 우리 서비스가 회원가입/로그인에 필요한 최소 정보만 뽑아내는 보조 클래스다.
	//
	// 전체 흐름:
	// React에서 구글 로그인 -> idToken 전달
	// -> AuthController/Service
	// -> GoogleTokenVerifier.verify(idToken)
	// -> 구글 tokeninfo API 호출
	// -> 응답 검증
	// -> SocialUserInfo로 정리
	// -> User/UserAuthProvider 저장 또는 조회

	/**
	 * 구글 ID Token 검증용 API 주소 id_token을 쿼리 파라미터로 전달하여 토큰의 유효성을 확인한다.
	 */
	private static final String GOOGLE_TOKEN_INFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token=";
	@Value("${google.client-id}")
	private String googleClientId;
	// @Value("${google.client-id}"):
	// application.properties 같은 설정 파일에서 구글 클라이언트 ID를 읽어와 주입한다.
	// 초보 때 자주 놓치는 포인트인데,
	// 소셜 로그인은 코드만 맞다고 끝나는 게 아니라
	// "설정값이 현재 앱과 일치하느냐"가 진짜 중요하다.

	/**
	 * 전달받은 Google ID Token을 검증하고 사용자 정보를 반환한다.
	 * 
	 * @param idToken 프론트엔드에서 전달받은 Google ID Token
	 * @return 검증 완료된 Google 사용자 정보 객체
	 * @throws RuntimeException 토큰이 유효하지 않거나 사용자 정보 추출에 실패한 경우
	 */
	public SocialUserInfo verify(String idToken) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			// RestTemplate:
			// 스프링이 제공하는 HTTP 호출 도구다.
			// 쉽게 말하면 "자바 코드 안에서 다른 서버 API를 호출하는 클라이언트"다.
			//
			// 여기서는 우리 서버가 구글 서버에 직접 요청을 보내
			// "이 idToken 진짜 맞아?"를 확인하는 데 쓴다.

			GoogleTokenInfoResponse response = restTemplate.getForObject(GOOGLE_TOKEN_INFO_URL + idToken,
					GoogleTokenInfoResponse.class);
			// getForObject(url, 타입):
			// RestTemplate 메서드다.
			//
			// 입력값:
			// 1. 호출할 URL
			// 2. 응답 JSON을 어떤 자바 클래스로 바꿀지
			//
			// 반환값:
			// GoogleTokenInfoResponse 객체
			//
			// 여기서 중요한 이유:
			// 토큰을 검증한다고 해도, 결국 외부 서버가 준 응답을
			// 자바 코드가 읽을 수 있는 객체로 바꿔야 다음 검증을 진행할 수 있다.

			if (response == null) {
				throw new RuntimeException("Google token verification failed");
			}

			if (response.getAud() == null || !response.getAud().equals(googleClientId)) {
				// aud(audience) 검증:
				// "이 토큰이 정말 우리 앱을 위해 발급된 토큰이 맞냐?"를 보는 단계다.
				// 이걸 빼먹으면 다른 앱용 토큰을 받아들이는 보안 구멍이 생길 수 있다.
				throw new RuntimeException("Invalid Google token audience");
			}

			String providerUserId = response.getSub();
			String email = response.getEmail();
			String userName = response.getName();

			if (providerUserId == null || email == null) {
				throw new RuntimeException("Invalid Google user info");
			}

			return SocialUserInfo.builder().providerCode("GOOGLE").providerUserId(providerUserId).email(email)
					.userName(userName != null ? userName : email).build();
			// builder():
			// Lombok @Builder가 만든 정적 메서드다.
			// SocialUserInfo 객체를 단계적으로 조립할 때 쓴다.
			//
			// 왜 new로 바로 안 만들까?
			// 필드가 여러 개일 때 builder가 더 읽기 쉽고,
			// 나중에 어떤 값을 넣었는지 코드가 눈에 잘 들어온다.

		} catch (Exception e) {
			throw new RuntimeException("Invalid Google idToken");
		}
	}
}
