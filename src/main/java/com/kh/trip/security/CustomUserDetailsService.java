package com.kh.trip.security;

// [study] 이 파일은 Security/JWT 인증 흐름과 관련된 파일이다.
// [study] 로그인한 사용자를 식별하고, 토큰을 검증하고, 현재 요청의 인증 정보를 스프링 시큐리티에 연결하는 역할을 한다.
// [study] 프론트가 Authorization 헤더로 토큰을 보내면 이 계층이 먼저 동작한 뒤 Controller로 요청이 넘어간다.


import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.kh.trip.domain.User;
import com.kh.trip.domain.UserAuthProvider;
import com.kh.trip.domain.UserRole;
import com.kh.trip.repository.UserAuthProviderRepository;
import com.kh.trip.repository.UserRepository;
import com.kh.trip.repository.UserRoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
	// CustomUserDetailsService:
	// "로그인 시도한 사용자" 또는 "토큰 안의 사용자 번호"를 실제 DB에서 조회해서
	// 스프링 시큐리티가 이해할 수 있는 AuthUserPrincipal로 바꿔주는 서비스다.
	//
	// 인증 흐름에서 이 클래스가 필요한 이유:
	// 1. 로그인 폼 요청 시 loginId/password 비교를 위해 사용자 정보를 읽어야 하고
	// 2. JWT 토큰 검증 후에도 최신 사용자 정보를 다시 읽어 principal을 만들어야 하기 때문이다.

	// USER_AUTH_PROVIDERS 테이블 조회용: 로그인 아이디, providerCode, 비밀번호 해시를 읽는다.
	private final UserAuthProviderRepository userAuthProviderRepository;
	// USERS 테이블 조회용: 이름/이메일/전화번호/활성 여부를 읽는다.
	private final UserRepository userRepository;
	// USER_ROLES 테이블 조회용: 권한 목록을 읽는다.
	private final UserRoleRepository userRoleRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// 이 메서드는 "일반 로그인" 흐름에서 가장 표준적으로 호출되는 메서드다.
		// username 자리에는 사용자가 로그인 폼에 입력한 loginId 또는 email이 들어올 수 있다.
		//
		// 누가 이 메서드를 부르나?
		// 스프링 시큐리티 로그인 흐름이 부른다.
		// 그래서 컨트롤러에서 직접 호출하지 않아도,
		// 로그인 설정이 연결돼 있으면 내부적으로 이 메서드가 작동한다.
		//
		// 초보자가 여기서 자주 헷갈리는 포인트:
		// "나는 이 메서드를 직접 호출한 적이 없는데 왜 동작하지?"
		// 시큐리티는 이런 표준 메서드를 약속처럼 찾아서 호출한다는 감각을 잡아두면 훨씬 덜 무섭다.

		// 일반 로그인용: loginId 또는 email -> LOCAL 계정 조회
		Optional<UserAuthProvider> authProviderOpt = userAuthProviderRepository.findByLoginId(username);
		// findByLoginId(...):
		// Repository가 제공하는 조회 메서드다.
		// 입력값: 사용자가 로그인 폼에 입력한 아이디 문자열
		// 반환값: Optional<UserAuthProvider>
		// 즉 "있을 수도 있고 없을 수도 있는 로그인 정보 한 건"이라고 보면 된다.

		if (authProviderOpt.isEmpty()) {
			// loginId로 못 찾은 경우, username 자리에 email을 넣어 로그인했을 가능성까지 확인한다.
			User userByEmail = userRepository.findByEmail(username)
					.orElseThrow(() -> new UsernameNotFoundException("LoginId Or Email Not Found"));

			// USERS를 찾았더라도 실제 로컬 로그인 계정(USER_AUTH_PROVIDERS)을 다시 찾아야 한다.
			authProviderOpt = userAuthProviderRepository.findByUserNoAndProviderCode(userByEmail.getUserNo(), "LOCAL");
		}

		UserAuthProvider authProvider = authProviderOpt
				.orElseThrow(() -> new UsernameNotFoundException("Local Auth Provider Not Found"));
		// 여기까지 왔다는 뜻:
		// "이 로그인 시도는 실제 LOCAL 계정 정보가 존재한다"는 뜻이다.
		// 아직 비밀번호 일치 여부는 PasswordEncoder 비교 단계에서 판단된다.

		User user = userRepository.findById(authProvider.getUserNo())
				.orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

		List<UserRole> userRoles = userRoleRepository.findByUserNo(user.getUserNo());
		List<String> roleNames = userRoles.stream().map(UserRole::getRoleCode).toList();
		// roleNames는 나중에 JWT claim에도 들어가고,
		// Controller 접근 제어(@PreAuthorize)에도 영향을 줄 수 있는 정보다.
		//
		// 여기서 권한을 빼먹으면 어떤 일이 생기나?
		// 로그인은 되는 것처럼 보여도 관리자 화면이나 보호된 API에서
		// 403이 떨어져서 "왜 안 되지?" 하고 꽤 오래 헤맬 수 있다.

		// 최종적으로 스프링 시큐리티가 사용할 사용자 객체를 조립해 반환한다.
		return new AuthUserPrincipal(user.getUserNo(), authProvider.getLoginId(), authProvider.getPasswordHash(),
				user.getUserName(), user.getEmail(), user.getPhone(), user.getEnabled(), roleNames);
	}

	public AuthUserPrincipal loadUserByUserNo(Long userNo) {
		// 이 메서드는 JwtAuthenticationFilter가 특히 자주 사용한다.
		// 토큰 안에 들어 있는 userNo를 받아서
		// "현재 요청의 진짜 로그인 사용자" principal을 다시 만드는 흐름이다.
		//
		// 왜 토큰 안의 정보만 바로 안 쓰고 DB를 다시 읽을까?
		// 1. 사용자 상태(enabled) 변경이 반영될 수 있고
		// 2. 권한 변경(roleNames) 같은 최신 정보도 다시 반영할 수 있기 때문이다.
		//
		// 이건 실무에서 꽤 중요하다.
		// 토큰이 발급된 뒤에 사용자가 정지되거나 권한이 바뀌었는데
		// 토큰 정보만 100% 믿어버리면 보안 구멍이 생길 수 있다.
		// 그래서 조금 번거로워 보여도 "토큰 -> userNo -> DB 재조회 -> principal 재생성" 흐름을 많이 쓴다.

		// 이 메서드는 로그인 폼 인증보다 "JWT 토큰 재인증" 흐름에서 더 자주 사용된다.
		// 토큰 안에서 꺼낸 userNo로 최신 사용자 정보를 다시 읽어 principal을 만든다.
		User user = userRepository.findById(userNo).orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

		List<UserRole> userRoles = userRoleRepository.findByUserNo(userNo);
		List<String> roleNames = userRoles.stream().map(UserRole::getRoleCode).toList();

		// JWT 재인증용: loginId가 없을 수도 있으니 있으면 쓰고, 없으면 email 사용
		Optional<UserAuthProvider> authProviderOpt = userAuthProviderRepository.findByUserNo(userNo).stream()
				.findFirst();
		// stream().findFirst():
		// 조회 결과 목록이 여러 건일 수 있을 때 첫 번째 값 하나만 Optional로 꺼내는 패턴이다.
		// 여기서는 "대표 로그인 정보 하나" 정도로 읽으면 된다.

		String loginId = authProviderOpt.map(UserAuthProvider::getLoginId)
				.filter(value -> value != null && !value.isBlank()).orElse(user.getEmail());
		// map(...):
		// Optional 안에 값이 있으면 그 안의 loginId만 꺼내 가공하는 메서드다.
		// filter(...):
		// 그 값이 비어 있지 않은지 한 번 더 거른다.
		// orElse(...):
		// 없으면 대체값으로 email을 쓰라는 뜻이다.
		// Optional 체인은 처음엔 낯설지만,
		// "있으면 이렇게, 없으면 저렇게"를 비교적 안전하게 쓰는 문법이라고 생각하면 편하다.
		// 소셜 로그인 사용자는 loginId가 없을 수도 있으므로
		// fallback으로 email을 사용해 principal의 username 자리를 채운다.
		// 이런 fallback을 안 두면,
		// 일반 로그인만 가정한 코드가 소셜 로그인 들어오는 순간 깨지기 쉬워진다.

		// 소셜 로그인 사용자는 passwordHash가 없을 수 있으므로 빈 문자열로 안전 처리한다.
		String passwordHash = authProviderOpt.map(UserAuthProvider::getPasswordHash).orElse("");

		return new AuthUserPrincipal(user.getUserNo(), loginId, passwordHash, user.getUserName(), user.getEmail(),
				user.getPhone(), user.getEnabled(), roleNames);
	}

}
