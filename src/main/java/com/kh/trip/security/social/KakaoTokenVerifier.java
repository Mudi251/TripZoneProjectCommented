package com.kh.trip.security.social;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.


import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Component
public class KakaoTokenVerifier {
	// KakaoTokenVerifier:
	// 카카오 OAuth 로그인에서 전달받은 authorization code를 실제 사용자 정보로 바꾸는 클래스다.
	//
	// 구글과 다른 점:
	// 구글은 idToken 자체를 검증하는 흐름이 흔하지만,
	// 카카오는 보통 "인가 코드(code) -> access token -> 사용자 정보" 순서로 간다.
	//
	// 그래서 이 클래스는 한 번의 검증이 아니라
	// 1. code로 access token 발급
	// 2. access token으로 사용자 정보 조회
	// 두 단계를 거친다.

	private static final String KAKAO_TOKEN_URL = "https://kauth.kakao.com/oauth/token";
	private static final String KAKAO_USER_INFO_URL = "https://kapi.kakao.com/v2/user/me";
	private static final String SOCIAL_EMAIL_DOMAIN = "@social.local";

	@Value("${kakao.client-id}")
	private String kakaoClientId;

	@Value("${kakao.client-secret}")
	private String kakaoClientSecret;

	@Value("${kakao.redirect-uri}")
	private String kakaoRedirectUri;

	public SocialUserInfo verify(String code) {
		// 입력값 code:
		// 카카오 로그인 완료 후 프론트가 넘겨주는 인가 코드다.
		//
		// 반환값:
		// 우리 서비스가 공통으로 쓰는 SocialUserInfo
		//
		// 왜 이렇게 통일하나?
		// 구글/카카오/네이버가 응답 형식은 달라도,
		// 서비스 내부에서는 "providerCode, providerUserId, email, userName" 정도만 있으면
		// 회원가입/로그인 흐름을 공통화하기 쉬워진다.
		try {
			// RestTemplate은 스프링이 제공하는 HTTP 호출 도구다.
			// 쉽게 말하면 "우리 서버가 카카오 서버에게 다시 요청을 보내는 클라이언트"라고 생각하면 된다.
			RestTemplate restTemplate = new RestTemplate();

			HttpHeaders tokenHeaders = new HttpHeaders();
			tokenHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			// Content-Type: application/x-www-form-urlencoded
			// 카카오 토큰 발급 API는 JSON이 아니라 form 방식 파라미터를 기대한다.
			// 이런 차이를 모르고 무조건 JSON으로 보내면 외부 연동에서 자주 막힌다.

			MultiValueMap<String, String> tokenBody = new LinkedMultiValueMap<>();
			// MultiValueMap:
			// key 하나에 값 여러 개도 넣을 수 있는 Map 구조다.
			// 스프링에서는 폼 전송 본문 만들 때 자주 쓴다.
			tokenBody.add("grant_type", "authorization_code");
			tokenBody.add("client_id", kakaoClientId);
			tokenBody.add("redirect_uri", kakaoRedirectUri);
			tokenBody.add("code", code);

			if (kakaoClientSecret != null && !kakaoClientSecret.isBlank()) {
				tokenBody.add("client_secret", kakaoClientSecret);
			}

			HttpEntity<MultiValueMap<String, String>> tokenRequest = new HttpEntity<>(tokenBody, tokenHeaders);
			// HttpEntity(본문, 헤더):
			// HTTP 요청 하나를 자바 객체로 감싼다.
			// 쉽게 말하면 "이 헤더와 이 바디를 가지고 요청 보낼게"라고 묶어주는 상자다.

			ResponseEntity<Map<String, Object>> tokenResponse = restTemplate.exchange(KAKAO_TOKEN_URL, HttpMethod.POST,
					tokenRequest, (Class<Map<String, Object>>) (Class<?>) Map.class);
			// exchange(...):
			// RestTemplate의 더 범용적인 메서드다.
			// GET/POST/PUT처럼 HTTP 메서드까지 직접 지정할 수 있다.
			//
			// 반환값 ResponseEntity:
			// 상태코드, 헤더, 본문(body)을 함께 담은 응답 객체
			//
			// 초보 때 자주 헷갈리는 포인트:
			// body만 필요한 상황도 많지만,
			// 외부 연동에서는 상태코드나 헤더를 같이 보고 싶을 때가 있어서 ResponseEntity를 자주 쓴다.

			Map<String, Object> tokenResponseBody = tokenResponse.getBody();
			if (tokenResponseBody == null) {
				throw new RuntimeException("Kakao token response not found");
			}

			String accessToken = (String) tokenResponseBody.get("access_token");
			if (accessToken == null || accessToken.isBlank()) {
				throw new RuntimeException("Kakao access token not found");
			}
			// 여기서 code와 access token을 구분하는 감각이 중요하다.
			// code는 교환권에 가깝고, access token은 실제 사용자 정보 API를 부를 때 쓰는 출입증에 가깝다.

			HttpHeaders userHeaders = new HttpHeaders();
			userHeaders.setBearerAuth(accessToken);
			// setBearerAuth(token):
			// Authorization: Bearer {token}
			// 헤더를 자동으로 만들어 주는 메서드다.
			// 실무에서 오타가 많이 나는 부분이라 이렇게 helper 메서드를 쓰면 실수를 줄이기 좋다.

			HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

			ResponseEntity<Map<String, Object>> userResponse = restTemplate.exchange(KAKAO_USER_INFO_URL,
					HttpMethod.GET, userRequest, (Class<Map<String, Object>>) (Class<?>) Map.class);

			Map<String, Object> body = userResponse.getBody();
			if (body == null) {
				throw new RuntimeException("Kakao user info not found");
			}

			Object id = body.get("id");
			Map<String, Object> kakaoAccount = (Map<String, Object>) body.get("kakao_account");
			Map<String, Object> profile = kakaoAccount != null ? (Map<String, Object>) kakaoAccount.get("profile")
					: null;
			// 카카오는 사용자 정보가 body 바로 밑이 아니라
			// kakao_account, profile 같은 중첩 구조 안에 들어 있다.
			// 이런 걸 보면 provider마다 응답 JSON 구조가 제각각이라
			// verifier 클래스를 따로 두는 이유가 더 잘 보인다.

			String providerUserId = id != null ? String.valueOf(id) : null;
			String email = kakaoAccount != null ? (String) kakaoAccount.get("email") : null;
			String userName = profile != null ? (String) profile.get("nickname") : null;

			if (providerUserId == null) {
				throw new RuntimeException("Invalid Kakao user info");
			}

			if (email == null || email.isBlank()) {
				email = "kakao_" + providerUserId + SOCIAL_EMAIL_DOMAIN;
				// 카카오는 이메일 제공 동의를 안 한 사용자도 있을 수 있다.
				// 이런 경우 email이 비면 회원 시스템이 꼬일 수 있어서
				// 임시 내부용 이메일을 만들어 구조를 유지한다.
			}

			return SocialUserInfo.builder().providerCode("KAKAO").providerUserId(providerUserId).email(email)
					.userName(userName != null ? userName : email).build();

		} catch (Exception e) {
			// 소셜 로그인은 실패 지점이 생각보다 많다.
			// code 만료, redirect-uri 불일치, 동의 항목 부족, provider 응답 구조 변경 등으로 쉽게 깨질 수 있다.
			// 그래서 실무에서는 이런 catch 구간에 로그를 더 세밀하게 남겨 두는 편이 디버깅에 훨씬 유리하다.
			throw new RuntimeException("Invalid Kakao code");
		}
	}
}
