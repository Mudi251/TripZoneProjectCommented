package com.kh.trip.config;

// [study] 이 파일은 설정(Configuration) 계층이다.
// [study] 스프링 부트가 실행될 때 필요한 Bean, 보안 규칙, 공통 설정값을 등록하는 역할을 한다.
// [study] 직접 화면 데이터를 만들기보다는, 다른 클래스들이 올바르게 동작하도록 기반을 세팅한다.


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.kh.trip.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class CustomSecurityConfig {
	// @Configuration:
	// 이 클래스가 "설정 파일 역할"을 하는 스프링 빈이라는 뜻이다.
	// 즉, 실행 시점에 스프링이 이 클래스를 읽어서 Security 관련 객체를 등록한다.
	//
	// @RequiredArgsConstructor:
	// final 필드를 매개변수로 받는 생성자를 롬복이 자동 생성한다.
	// 그래서 아래 jwtAuthenticationFilter를 따로 new 하지 않아도 스프링이 주입해 준다.

	// JwtAuthenticationFilter는 요청 헤더의 Bearer 토큰을 읽고,
	// "현재 요청의 로그인 사용자"를 SecurityContext에 넣어주는 핵심 필터다.
	private final JwtAuthenticationFilter jwtAuthenticationFilter;

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		// SecurityFilterChain:
		// "어떤 요청을 어떻게 보호할지" 규칙을 담는 객체다.
		// 브라우저/프론트에서 API 요청이 들어오면 이 규칙을 먼저 통과한 뒤 컨트롤러로 간다.
		//
		// HttpSecurity:
		// 스프링 시큐리티가 제공하는 보안 설정 빌더 객체다.
		// 여기에서 csrf, 세션, URL 권한, 필터 순서를 한 줄씩 조립한다.
		http
				// CORS는 Cross-Origin Resource Sharing의 줄임말이다.
				// 이름이 길어서 겁먹을 수 있는데, 쉽게 말하면
				// "다른 출처(Origin)의 프론트 화면이 이 서버 API를 호출해도 되는지" 정하는 규칙이다.
				//
				// 여기서 Origin(오리진)은 보통
				// "프로토콜 + 도메인 + 포트 조합"
				// 정도로 생각하면 된다.
				// 예를 들어 React 개발 서버가 http://localhost:5173 이고,
				// Spring Boot 서버가 http://localhost:8080 이면
				// 둘은 포트가 다르기 때문에 브라우저 입장에서는 "다른 출처"다.
				//
				// 그래서 프론트는 분명 같은 내 프로젝트인데도,
				// 브라우저는 보안상 "정말 호출해도 되는지" 먼저 확인하려고 한다.
				// 그때 이 CORS 설정이 없으면 브라우저가 요청을 막아 버릴 수 있다.
				//
				// 여기서는 JWT(JSON Web Token) 기반 API 인증을 쓰고 있어서
				// React 프론트엔드가 Authorization 헤더를 들고 API를 호출하는 흐름이 중요하다.
				// 그래서 CORS를 켜 두고, 프론트-백엔드가 정상적으로 대화할 수 있게 길을 열어둔다.
				.cors(cors -> {
				})
				// CSRF는 Cross-Site Request Forgery의 줄임말이다.
				// 이것도 이름이 어렵지만, 쉽게 말하면
				// "로그인된 사용자를 속여서 원하지 않는 요청을 보내게 만드는 공격"이다.
				//
				// 전통적인 세션/쿠키 기반 웹에서는 CSRF 방어가 특히 중요하다.
				// 하지만 지금 프로젝트는 세션 로그인 대신 JWT 토큰을 헤더에 담아 보내는 방식이라
				// CSRF 기본 설정을 꺼 두는 편이 흔하다.
				//
				// 단, "CSRF는 안 써도 된다"가 아니라
				// "인증 방식이 달라서 기본 대응 방식이 달라진다" 정도로 이해하면 훨씬 정확하다.
				.csrf(csrf -> csrf.disable())
				// 세션을 사용하지 않고 요청마다 토큰으로 인증한다.
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						// requestMatchers는 URL별 접근 규칙을 정한다.
						// 현재는 "/**"가 포함되어 있어서 사실상 전체 요청이 열려 있다.
						// 실무에서는 보통 기능 개발 후 URL별로 더 세밀하게 잠근다.
						.requestMatchers("/**", "/", "/error","/api/auth/register", "/api/auth/login", "/api/auth/logout")
						.permitAll()
						// JWT 필터 적용 전이므로 현재는 전체 요청을 임시 허용한다.
						.anyRequest().authenticated())
				// JWT 필터를 기본 로그인 필터보다 먼저 실행해 토큰 인증을 먼저 처리한다.
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		// build()를 호출하면 위에서 조립한 규칙들이 실제 SecurityFilterChain 객체로 완성된다.
		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		// PasswordEncoder는 회원가입/로그인 때 비밀번호를 안전하게 처리하기 위한 타입이다.
		// BCrypt는 같은 비밀번호라도 매번 다른 해시를 만들 수 있어 보안에 유리하다.
		// 그래서 DB에는 원문 비밀번호가 아니라 "암호화된 결과"만 저장한다.
		return new BCryptPasswordEncoder();
	}
}
