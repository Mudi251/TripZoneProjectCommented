package com.kh.trip.security;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.


import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtProvider {
	// JwtProvider:
	// 이 클래스는 JWT를 전담하는 작은 공방 같은 곳이라고 생각하면 편하다.
	// 여기서 하는 일은 크게 3가지다.
	// 1) 토큰 만들기(generate)
	// 2) 토큰이 멀쩡한지 확인하기(validate)
	// 3) 토큰 안에 들어 있는 값 꺼내기(parse)
	//
	// 프론트와의 연결도 같이 떠올려 보자.
	// 1. 로그인 성공 시 백엔드가 access token / refresh token을 만든다.
	// 2. 프론트는 그 토큰 문자열을 저장한다.
	// 3. 이후 API 요청 때 Authorization: Bearer <token> 헤더에 담아 다시 보낸다.
	// 4. JwtAuthenticationFilter가 이 토큰을 읽고, JwtProvider에게 "이거 믿어도 돼?" 하고 묻는다.
	//
	// [study] 전체 그림으로 보면, JwtProvider는 "토큰 세계"를 전담하는 도구 상자에 가깝다.
	// [study] 정보처리기사 보안 개념으로 보면 토큰 기반 인증, 사용자 식별, 무결성 검증, 만료시간 검증이 여기에서 실제 코드가 된다.
	// [study] 비개발자도 이 부분을 이해하면 "로그인했는데 왜 매 요청마다 인증이 또 필요하지?" 같은 질문에 훨씬 덜 막히게 된다.

	// JWT 서명에 사용할 비밀키
	private final SecretKey secretKey;

	// access token 만료 시간(ms)
	private final long accessTokenExpiration;

	// refresh token 만료 시간(ms)
	private final long refreshTokenExpiration;

	public JwtProvider(@Value("${jwt.secret}") String secret,
			@Value("${jwt.access-token-expiration}") long accessTokenExpiration,
			@Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration) {
		// @Value:
		// 스프링이 application.properties 같은 설정 파일에서 값을 꺼내 여기 넣어 준다.
		// 이 방식이 중요한 이유는, 비밀키나 만료 시간을 코드에 박아 넣지 않고 바깥으로 분리할 수 있기 때문이다.
		// 실무에서는 이런 습관이 보안과 운영 둘 다에 정말 중요하다.
		// 자격증 개념으로도 설정 관리, 유지보수성, 보안 기본기와 연결해서 보면 좋다.
		// application.properties에 적힌 값을 스프링이 꺼내서 매개변수로 주입해 준다.
		// 즉, secret/만료시간은 코드에 하드코딩하지 않고 설정 파일에서 관리한다.

		// properties에서 읽은 secret 문자열을 JWT 서명용 key 객체로 만든다.
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

		// properties의 초 단위 값을 ms로 바꿔서 저장한다.
		this.accessTokenExpiration = accessTokenExpiration * 1000;
		this.refreshTokenExpiration = refreshTokenExpiration * 1000;
	}

	public String generateAccessToken(AuthUserPrincipal authUser) {
		// access token:
		// 실제 API 호출 인증에 쓰는 짧은 수명 토큰이다.
		// 보통 프론트가 API 요청마다 Authorization 헤더에 담아 보낸다.
		Date now = new Date();
		Date expireDate = new Date(now.getTime() + accessTokenExpiration);

		// builder()는 JJWT 라이브러리에서 제공하는 메서드다.
		// 이 메서드를 초보자 기준으로 아주 풀어서 읽어보면:
		// - 누가 제공하나: JWT 라이브러리
		// - 입력값은 있는가: 없다
		// - 반환값은 무엇인가: "토큰을 차근차근 조립할 수 있는 빌더 객체"
		// - 왜 쓰나: 토큰 안에 넣을 값들을 한 단계씩 채우기 위해
		// 쉽게 말하면 "빈 도시락 통을 하나 꺼내는 단계"라고 생각하면 이해가 쉽다.
		//
		// setSubject(...):
		// JWT 표준 필드 subject를 채운다.
		// 이 프로젝트에서는 보통 loginId를 넣어서 "누구 토큰인지"를 나타내는 데 쓴다.
		//
		// claim(...):
		// 이 메서드는 JWT payload 안에 우리가 직접 넣고 싶은 데이터를 넣는다.
		// 입력값은 2개다.
		// - 첫 번째: key 이름
		// - 두 번째: 실제 값
		// 예를 들어 claim("userNo", 3L) 이면 토큰 안에 userNo=3 이 저장된다.
		// 나중에 getClaims(token)으로 다시 꺼낼 수 있다.
		//
		// signWith(secretKey):
		// 이 메서드는 "이 토큰이 진짜 우리 서버가 만든 것 맞아"를 확인할 수 있게 서명을 붙인다.
		// 입력값은 secretKey이고, 반환값은 다시 빌더 자신이라서 뒤에 메서드를 이어서 더 붙일 수 있다.
		//
		// access token에는 사용자 기본 정보와 권한 정보를 담는다.
		return Jwts.builder().setSubject(authUser.getLoginId()).claim("userNo", authUser.getUserNo())
				.claim("userName", authUser.getUserName()).claim("roleNames", authUser.getRoleNames())
				.claim("tokenType", "ACCESS").setIssuedAt(now).setExpiration(expireDate).signWith(secretKey).compact();
		// compact():
		// 이 메서드는 지금까지 조립해 둔 토큰 재료를 최종 JWT 문자열로 완성해서 반환한다.
		// 입력값은 없다.
		// 반환값은 String, 즉 토큰 문자열이다.
		// 프론트는 바로 이 문자열을 저장했다가 다음 요청 때 헤더에 붙인다.
		// 즉 여기서 만들어진 문자열이 브라우저 저장소 -> appClient -> Authorization 헤더 -> 필터로 이어지는 흐름의 출발점이다.
	}

	public String generateRefreshToken(AuthUserPrincipal authUser) {
		// refresh token:
		// access token이 만료됐을 때 새 access token을 발급받는 용도다.
		// 보안상 access token보다 덜 자주 사용되며, payload도 더 단순하게 유지하는 편이다.
		// 실무에서 여기 욕심내서 정보를 너무 많이 넣기 시작하면
		// 토큰이 커지고, 관리 포인트도 늘고, 나중에 보안상 설명해야 할 것도 많아진다.
		// 그래서 "정말 필요한 최소 정보만 넣자"는 감각이 중요하다.
		Date now = new Date();
		Date expireDate = new Date(now.getTime() + refreshTokenExpiration);

		// refresh token은 access token 재발급 용도라 필요한 최소 정보만 담는다.
		return Jwts.builder().setSubject(authUser.getLoginId()).claim("userNo", authUser.getUserNo())
				.claim("tokenType", "REFRESH").setIssuedAt(now).setExpiration(expireDate).signWith(secretKey).compact();
	}

	public Claims getClaims(String token) {
		// parseClaimsJws() 호출 시
		// 1. secretKey로 서명 검증
		// 2. 만료 시간 검증
		// 을 통과해야 Claims(payload)를 받을 수 있다.
		//
		// Claims는 JWT payload에 들어 있던 key-value 데이터 모음이다.
		// 예: userNo, userName, roleNames, tokenType
		// 자바스크립트나 파이썬을 먼저 본 사람이라면 "토큰 안의 객체 데이터" 정도로 생각해도 괜찮다.
		// 즉 getClaims(token)은 "토큰 안에 뭐가 들었는지 펼쳐서 보여줘"라고 요청하는 메서드라고 보면 된다.
		//
		// 다만 여기서 한 가지 조심할 점:
		// Claims를 꺼낼 수 있다고 해서 그 안의 값을 무조건 다 믿고 아무 데나 뿌리면 안 된다.
		// 토큰은 인증 재료이지, 화면 응답 DTO를 대신하는 만능 상자는 아니다.
		return Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();
	}

	public boolean validateToken(String token) {
		// 토큰이 정상인지 빠르게 true/false로 확인할 때 쓰는 메서드다.
		// JwtAuthenticationFilter가 가장 먼저 호출하는 대표 메서드라서, 인증 흐름의 1차 관문이라고 생각하면 된다.
		//
		// 초보 때 자주 하는 실수:
		// validateToken()이 true면 "그럼 모든 게 끝났네?"라고 생각하는 경우가 많다.
		// 실제로는 그다음에 tokenType 확인, userNo 추출, DB 재조회, principal 생성이 이어져야
		// 비로소 컨트롤러에서 안전하게 현재 사용자를 쓸 수 있다.
		try {
			getClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public String getLoginId(String token) {
		// subject에 저장한 loginId를 꺼낸다.
		// subject는 JWT 표준 필드이고,
		// 이 프로젝트에서는 주로 loginId를 넣는 데 사용한다.
		return getClaims(token).getSubject();
	}

	public Long getUserNo(String token) {
		// claim에 저장한 userNo를 꺼낸다.
		return getClaims(token).get("userNo", Long.class);
	}

	public String getTokenType(String token) {
		// ACCESS / REFRESH 구분용 claim을 꺼낸다.
		// access token과 refresh token을 구분 안 하면,
		// 재발급 전용 토큰으로 일반 API를 호출하려는 잘못된 흐름을 막기 어려워진다.
		return getClaims(token).get("tokenType", String.class);
	}
}

