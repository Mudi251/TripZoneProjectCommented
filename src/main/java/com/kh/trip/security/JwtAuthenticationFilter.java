package com.kh.trip.security;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.
// [study] 풀스택 큰그림으로 보면 React/appClient -> HTTP 헤더 -> JwtAuthenticationFilter -> SecurityContext -> Controller 흐름이다.
// [study] 정보처리기사/보안 개념으로 연결하면 인증(Authentication), 접근제어, 토큰 기반 보안, HTTP 헤더 개념이 여기에서 실제 코드로 나타난다.


import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	// @Component:
	// 이 필터를 스프링이 직접 관리하는 객체(빈)로 등록한다.
	//
	// OncePerRequestFilter:
	// 한 HTTP 요청에 대해 필터가 여러 번 돌지 않게 보장해 주는 스프링 제공 클래스다.
	// JWT 인증처럼 "요청마다 한 번만" 수행하면 되는 작업에 자주 쓴다.

	// JWT(JSON Web Token) 토큰 생성/검증/claim 조회를 담당하는 객체다.
	// 여기서 초보자가 자주 하는 실수는
	// "필터 안에서 토큰 문자열을 다 직접 해석하려는 것"이다.
	// 그런데 그렇게 가면 인증 규칙이 여러 파일에 흩어져서 나중에 수정할 때 훨씬 힘들어진다.
	// 그래서 이 필터는 "토큰을 어디서 읽을지"에 집중하고,
	// 실제 검증/파싱은 전담 객체인 JwtProvider에 맡기는 구조로 나누어 둔다.
	private final JwtProvider jwtProvider;

	// 토큰 안의 사용자 번호로 실제 사용자 정보를 다시 조회하는 서비스다.
	// 왜 다시 조회하냐면, 토큰 문자열만 보고 끝내면 현재 사용자 권한/상태를 반영하기 어렵기 때문이다.
	// 실무에서도 "토큰에 userNo는 있지만, 최신 사용자 상태는 DB나 서비스에서 다시 확인"하는 식으로 가는 경우가 많다.
	private final CustomUserDetailsService customUserDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// 매개변수 흐름:
		// request  -> 프론트/브라우저가 보낸 실제 HTTP 요청
		// response -> 서버가 브라우저로 돌려줄 응답
		// filterChain -> "내 필터 다음에 실행될 다음 필터/컨트롤러"로 요청을 넘기는 통로

		// 이 필터는 "요청 1번당 1번" 실행된다.
		// 컨트롤러에 도착하기 전에 토큰을 읽어서 로그인 사용자인지 먼저 판정한다.

		// request.getHeader("Authorization")는
		// HttpServletRequest가 제공하는 메서드다.
		// 입력값은 "꺼내고 싶은 헤더 이름"이고,
		// 반환값은 그 헤더에 들어 있는 문자열이다.
		//
		// 여기서는 Authorization 헤더를 꺼내서
		// 프론트가 보낸 Bearer 토큰이 실제로 들어왔는지 확인한다.
		// 이걸 놓치면 "로그인했는데도 인증이 안 된다"는 문제를 아주 오래 잡고 있을 수 있다.
		String authorizationHeader = request.getHeader("Authorization");

		// Authorization 헤더가 있고 Bearer 토큰 형식이면 JWT를 꺼낸다.
		if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
			// substring(7)은 자바 String 클래스가 제공하는 메서드다.
			// 입력값은 "몇 번째 글자부터 잘라낼지"를 뜻하는 숫자다.
			// 반환값은 그 위치부터 끝까지의 새 문자열이다.
			//
			// 여기서는 "Bearer "가 7글자이기 때문에,
			// 앞부분을 떼고 진짜 토큰 문자열만 꺼내려는 것이다.
			// 초보자는 여기서 숫자 7이 갑자기 왜 나오나 싶을 수 있는데,
			// 이런 하드코딩 숫자는 항상 "무슨 길이를 자르는지" 같이 확인하는 습관을 들이면 좋다.
			String token = authorizationHeader.substring(7);

			// 토큰 서명/만료 여부를 먼저 검증한다.
			if (jwtProvider.validateToken(token)) {
				// validateToken()이 true라는 뜻은
				// 1) 토큰 형식이 정상이고
				// 2) secret key 서명이 맞고
				// 3) 만료 시간이 지나지 않았다는 뜻이다.

				// 이 토큰이 ACCESS 토큰인지 REFRESH 토큰인지 구분한다.
				String tokenType = jwtProvider.getTokenType(token);

				// 실제 API 인증에는 ACCESS 토큰만 사용한다.
				if ("ACCESS".equals(tokenType)) {

					// 토큰 안에 저장된 사용자 번호를 꺼낸다.
					// 소셜 로그인/일반 로그인 모두 공통으로 처리하기 위해 userNo 기준으로 조회한다.
					Long userNo = jwtProvider.getUserNo(token);

					// userNo로 실제 사용자 정보를 다시 조회해서 인증 객체를 만든다.
					AuthUserPrincipal authUser = customUserDetailsService.loadUserByUserNo(userNo);

					// 스프링 시큐리티가 사용할 인증 객체 생성
					// principal에는 사용자 정보(authUser),
					// authorities에는 ROLE_USER 같은 권한 목록이 들어간다.
					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
							authUser, null, authUser.getAuthorities());

					// 현재 요청의 부가 정보(IP, 세션 정보 등)를 인증 객체에 저장
					authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					// SecurityContext에 넣는 순간부터 컨트롤러는
					// @AuthenticationPrincipal로 현재 사용자를 받을 수 있다.
					//
					// 이 지점은 실무에서도 꽤 중요하다.
					// 왜냐하면 인증이 여기서 끝나야,
					// 이후 Controller/Service는 "누가 로그인했는지"를 매번 다시 해석하지 않고
					// 본업인 업무 로직에 집중할 수 있기 때문이다.
					//
					// 반대로 이 흐름이 꼬이면 어떤 일이 생기냐면,
					// 토큰은 있는데 principal이 null 이거나,
					// 로그인은 된 줄 알았는데 권한 체크에서 계속 막히는 상황이 나온다.
					// 초보자가 정말 많이 막히는 구간이니,
					// "프론트 Bearer 토큰 -> 필터 -> SecurityContext -> principal" 이 흐름은 꼭 몸에 익혀 두는 게 좋다.
					SecurityContextHolder.getContext().setAuthentication(authentication);
					//
					// 여기까지 오면 이후 컨트롤러에서는
					// "지금 로그인한 사람은 누구인가?"를 직접 토큰 파싱하지 않고도
					// AuthUserPrincipal principal 형태로 바로 받을 수 있다.
				}
			}
		}

		// 현재 필터 작업이 끝났으므로 다음 필터로 요청을 넘긴다.
		// 이 줄이 없으면 요청이 여기서 멈추고 컨트롤러까지 도달하지 않는다.
		filterChain.doFilter(request, response);
	}
}

