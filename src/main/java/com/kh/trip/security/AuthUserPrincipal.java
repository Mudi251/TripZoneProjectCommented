package com.kh.trip.security;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.


import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthUserPrincipal implements UserDetails {
	// AuthUserPrincipal:
	// 스프링 시큐리티가 "현재 로그인한 사용자"를 표현할 때 쓰는 핵심 객체다.
	//
	// 왜 User 엔티티를 그대로 안 쓰고 별도 Principal을 만들까?
	// 1. 시큐리티가 요구하는 UserDetails 인터페이스를 구현해야 하고
	// 2. 권한 목록, 로그인 아이디, 활성 여부 같은 인증 전용 정보를 함께 들고 있어야 하기 때문이다.
	//
	// 전체 흐름:
	// DB(User/UserAuthProvider/UserRole) 조회 -> AuthUserPrincipal 생성
	// -> JWT 생성 또는 SecurityContext 저장
	// -> Controller에서 @AuthenticationPrincipal AuthUserPrincipal principal 로 받기

	private static final long serialVersionUID = 1L;
	// serialVersionUID:
	// 자바 직렬화(Serialization) 버전 식별값이다.
	// 처음 공부할 때는 "왜 갑자기 숫자가 있지?" 싶을 수 있는데,
	// UserDetails 같은 시큐리티 객체도 내부적으로 직렬화 문맥에서 다뤄질 수 있어서
	// 버전을 맞춰두는 관습이라고 가볍게 이해해도 괜찮다.

	// userNo는 이 프로젝트에서 가장 자주 쓰는 사용자 식별값이다.
	private Long userNo;
	// loginId는 일반 로그인 시 사용자가 입력하는 아이디다.
	private String loginId;
	// password는 시큐리티 내부 비교용 비밀번호 해시값이다.
	private String password;
	private String userName;
	private String email;
	private String phone;
	// USERS.ENABLED 컬럼 값을 문자열 그대로 들고 있다가 isEnabled()에서 boolean으로 바꿔 쓴다.
	private String enabled;
	// ROLE_USER, ROLE_ADMIN 같은 권한 문자열 목록이다.
	private List<String> roleNames;

	public String getUserName() {
		// Lombok @Getter가 있어도 메서드를 직접 둔 이유는
		// 의도를 더 분명하게 보여주거나, 추후 커스텀 로직을 넣기 쉽기 때문이다.
		//
		// 입력값:
		// 없음
		//
		// 반환값:
		// 이 사용자의 화면 표시용 이름(String)
		//
		// 어디로 이어지나:
		// Controller, DTO 변환, 로그인 응답 생성 과정에서 현재 사용자 이름이 필요할 때 쓴다.
	    return userName;
	}
	// JWT 생성 시 사용할 사용자 정보를 claims 형태로 반환한다.
	public Map<String, Object> getClaims() {
		// claims:
		// JWT payload에 담을 사용자 정보 모음이다.
		// 나중에 JwtProvider가 이 Map 또는 개별 값을 바탕으로 토큰을 만든다.
		Map<String, Object> claims = new HashMap<>();
		claims.put("userNo", userNo);
		claims.put("loginId", loginId);
		claims.put("userName", userName);
		claims.put("email", email);
		claims.put("roleNames", roleNames);
		// 여기서 만든 Map은 나중에 JwtProvider 쪽에서 토큰 payload 재료로 쓰인다.
		// 초보 때 자주 하는 실수 중 하나가 "왜 User를 그대로 토큰에 안 넣지?"인데,
		// 실무에서는 토큰 안에 필요한 정보만 골라 넣어야 크기도 덜 커지고,
		// 민감한 정보가 괜히 섞여 들어갈 위험도 줄어든다.
		return claims;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// 권한 문자열을 시큐리티 권한 객체로 변환한다.
		// Spring Security는 String 자체보다 GrantedAuthority 타입을 더 직접적으로 사용한다.
		//
		// 예:
		// ["ROLE_USER", "ROLE_ADMIN"] -> [SimpleGrantedAuthority("ROLE_USER"), ...]
		// 이렇게 바뀌어야 @PreAuthorize("hasRole('USER')") 같은 검사가 가능해진다.
		//
		// 누가 제공하는 메서드인가?
		// UserDetails 인터페이스가 요구하는 메서드다.
		//
		// 입력값:
		// 없음. 대신 이 객체 안에 이미 들어 있는 roleNames를 사용한다.
		//
		// 반환값:
		// Collection<? extends GrantedAuthority>
		// 즉, 스프링 시큐리티가 이해할 수 있는 "권한 객체 목록"이다.
		//
		// 왜 여기서 중요하나?
		// 이게 비어 있거나 잘못 만들어지면 로그인은 된 것처럼 보여도
		// 관리자 API에서 403(Forbidden)이 나와서 초보자가 엄청 헤맬 수 있다.
		return roleNames.stream().map(SimpleGrantedAuthority::new).toList();
	}

	@Override
	public String getPassword() {
		// 시큐리티가 비밀번호 비교에 사용할 값이다.
		// 여기 들어 있는 건 원문 비밀번호가 아니라 password hash(해시값)다.
		// 실무에서는 원문 비밀번호를 저장하면 큰 보안 사고로 이어질 수 있어서
		// 반드시 해시값으로만 비교한다.
		return password;
	}

	@Override
	public String getUsername() {
		// UserDetails의 username 자리에는 이 프로젝트의 loginId를 넣어 사용한다.
		// 스프링 시큐리티는 내부적으로 username/password 구조를 기본 가정하기 때문에
		// 이 메서드는 "로그인 식별자"를 돌려주는 표준 통로라고 이해하면 된다.
		//
		// 쉽게 말하면:
		// "현재 로그인한 사람을 시큐리티가 어떤 문자열로 기억할 거냐?"를 정하는 자리다.
		return loginId;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		// DB의 "1"/"0" 값을 시큐리티가 이해하는 true/false로 바꾸는 곳이다.
		// 결과가 false이면 로그인 성공 후에도 비활성 계정으로 판단될 수 있다.
		//
		// 여기 대충 넘기면 자주 생기는 문제:
		// DB에는 회원이 살아 있는데도 시큐리티는 "비활성 사용자"라고 보고 로그인 차단할 수 있다.
		// 이런 문제는 화면에서는 "로그인 안 됨"으로만 보여서 원인 찾기가 생각보다 까다롭다.
		return "1".equals(enabled);
	}
}
