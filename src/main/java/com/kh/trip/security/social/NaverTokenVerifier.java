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
public class NaverTokenVerifier {
	// NaverTokenVerifier:
	// 네이버 로그인에서 받은 code를 access token으로 교환하고,
	// 다시 사용자 정보 API를 호출해 SocialUserInfo로 정리하는 클래스다.
	//
	// 카카오와 흐름은 비슷하지만,
	// 응답 JSON 구조가 달라서 provider별 전용 처리 클래스가 따로 있다.
	// 초보 때 "왜 다 합치지?" 싶을 수 있는데,
	// 외부 서비스 응답 포맷이 제각각이라 분리해두는 편이 나중에 덜 꼬인다.

	private static final String NAVER_TOKEN_URL = "https://nid.naver.com/oauth2.0/token";
	private static final String NAVER_USER_INFO_URL = "https://openapi.naver.com/v1/nid/me";
	private static final String SOCIAL_EMAIL_DOMAIN = "@social.local";

	@Value("${naver.client-id}")
	private String naverClientId;

	@Value("${naver.client-secret}")
	private String naverClientSecret;

	@Value("${naver.redirect-uri}")
	private String naverRedirectUri;

	public SocialUserInfo verify(String code) {
		// verify(code):
		// 네이버 authorization code를 받아
		// 최종적으로 우리 서비스 공통 형식(SocialUserInfo)으로 바꿔 돌려준다.
		//
		// 입력값:
		// 네이버 로그인 완료 후 프론트가 전달한 code
		//
		// 반환값:
		// providerCode, providerUserId, email, userName이 담긴 SocialUserInfo
		try {
			// RestTemplate은 스프링이 제공하는 HTTP 호출 도구다.
			// 쉽게 말하면 "우리 서버가 다른 서버 API를 호출할 때 쓰는 클라이언트"라고 보면 된다.
			RestTemplate restTemplate = new RestTemplate();

			HttpHeaders tokenHeaders = new HttpHeaders();
			// Content-Type은 "내가 지금 어떤 형식으로 데이터를 보내는지" 알려 주는 HTTP 헤더다.
			// 여기서는 폼 형식(application/x-www-form-urlencoded)으로 토큰 요청을 보낸다.
			tokenHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

			MultiValueMap<String, String> tokenBody = new LinkedMultiValueMap<>();
			// MultiValueMap은 key 하나에 값 여러 개도 담을 수 있는 Map 계열 자료구조다.
			// OAuth 토큰 요청처럼 key=value를 여러 개 붙여 보내는 폼 요청에서 자주 쓴다.
			tokenBody.add("grant_type", "authorization_code");
			tokenBody.add("client_id", naverClientId);
			tokenBody.add("client_secret", naverClientSecret);
			tokenBody.add("redirect_uri", naverRedirectUri);
			tokenBody.add("code", code);

			HttpEntity<MultiValueMap<String, String>> tokenRequest = new HttpEntity<>(tokenBody, tokenHeaders);
			// HttpEntity는 "보낼 본문(body) + 헤더(headers)"를 한 상자에 묶는 객체다.
			// 이런 개념을 이해해 두면 나중에 REST API 연동할 때 훨씬 편하다.

			ResponseEntity<Map<String, Object>> tokenResponse = restTemplate.exchange(NAVER_TOKEN_URL, HttpMethod.POST,
					tokenRequest, (Class<Map<String, Object>>) (Class<?>) Map.class);
			// exchange(...)는 실제 HTTP 요청을 보내는 메서드다.
			// 입력값으로 URL, 메서드(GET/POST), 요청 데이터, 응답 타입을 받고
			// 반환값으로 상태코드/헤더/본문을 담은 ResponseEntity를 돌려준다.

			Map<String, Object> tokenResponseBody = tokenResponse.getBody();
			if (tokenResponseBody == null) {
				throw new RuntimeException("Naver token response not found");
			}
			// getBody():
			// ResponseEntity 안에서 실제 응답 본문(JSON 변환 결과)을 꺼내는 메서드다.
			// HTTP 응답은 상태코드, 헤더, 본문이 따로 있어서
			// 본문이 필요할 땐 이렇게 getBody()로 꺼내 읽는다.

			String accessToken = (String) tokenResponseBody.get("access_token");
			if (accessToken == null || accessToken.isBlank()) {
				throw new RuntimeException("Naver access token not found");
			}

			HttpHeaders userHeaders = new HttpHeaders();
			userHeaders.setBearerAuth(accessToken);
			// setBearerAuth(...)는 Authorization: Bearer <토큰> 헤더를 쉽게 붙여 주는 메서드다.
			// 토큰 인증 API를 부를 때 정말 자주 나온다.

			HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

			ResponseEntity<Map<String, Object>> userResponse = restTemplate.exchange(NAVER_USER_INFO_URL,
					HttpMethod.GET, userRequest, (Class<Map<String, Object>>) (Class<?>) Map.class);

			Map<String, Object> body = userResponse.getBody();
			if (body == null) {
				throw new RuntimeException("Naver user info not found");
			}

			Map<String, Object> response = (Map<String, Object>) body.get("response");
			if (response == null) {
				throw new RuntimeException("Invalid Naver user info");
			}
			// 네이버는 body 바로 밑에 사용자 정보가 있는 게 아니라
			// "response" 안쪽에 다시 한 번 감싸서 보내준다.
			// 이런 차이 때문에 provider별 클래스를 나누는 게 관리하기 편하다.

			String providerUserId = (String) response.get("id");
			String email = (String) response.get("email");
			String userName = (String) response.get("name");

			if (providerUserId == null) {
				throw new RuntimeException("Invalid Naver user info");
			}
			// providerUserId:
			// 네이버 플랫폼 안에서 이 사용자를 식별하는 고유값이다.
			// 결국 우리 서비스는 이 값을 UserAuthProvider.providerUserId에 저장해서
			// "네이버의 이 사람"을 다시 찾아낼 수 있게 된다.

			if (email == null || email.isBlank()) {
				email = "naver_" + providerUserId + SOCIAL_EMAIL_DOMAIN;
				// 이메일이 없더라도 내부 회원 구조를 유지하려면 식별용 값이 필요하다.
				// 그래서 providerUserId를 섞어 임시 이메일을 만든다.
				// 실무에서는 이런 "대체 식별값"을 만들 때 나중에 충돌이 없는지 꼭 신경 써야 한다.
			}

			return SocialUserInfo.builder().providerCode("NAVER").providerUserId(providerUserId).email(email)
					.userName(userName != null ? userName : email).build();

		} catch (Exception e) {
			// 외부 소셜 로그인 연동은 생각보다 실패 지점이 많다.
			// code가 만료됐을 수도 있고, redirect uri가 다를 수도 있고, provider 응답 형식이 바뀔 수도 있다.
			// 그래서 이런 코드는 나중에 로그와 에러 메시지를 더 세분화해 두면 디버깅이 훨씬 쉬워진다.
			throw new RuntimeException("Invalid Naver code");
		}
	}
}
