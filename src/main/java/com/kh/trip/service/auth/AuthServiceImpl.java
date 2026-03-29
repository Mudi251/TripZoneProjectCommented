package com.kh.trip.service.auth;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.trip.domain.User;
import com.kh.trip.domain.UserAuthProvider;
import com.kh.trip.domain.UserRefreshToken;
import com.kh.trip.domain.UserRole;
import com.kh.trip.dto.auth.ChangePasswordRequestDTO;
import com.kh.trip.dto.auth.LoginRequestDTO;
import com.kh.trip.dto.auth.LoginResponseDTO;
import com.kh.trip.dto.auth.LogoutRequestDTO;
import com.kh.trip.dto.auth.RefreshTokenRequestDTO;
import com.kh.trip.dto.auth.RegisterRequestDTO;
import com.kh.trip.dto.auth.TokenRefreshResponseDTO;
import com.kh.trip.dto.auth.social.GoogleLoginRequestDTO;
import com.kh.trip.dto.auth.social.KakaoLoginRequestDTO;
import com.kh.trip.dto.auth.social.NaverLoginRequestDTO;
import com.kh.trip.repository.UserAuthProviderRepository;
import com.kh.trip.repository.UserRefreshTokenRepository;
import com.kh.trip.repository.UserRepository;
import com.kh.trip.repository.UserRoleRepository;
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.security.CustomUserDetailsService;
import com.kh.trip.security.JwtProvider;
import com.kh.trip.security.social.GoogleTokenVerifier;
import com.kh.trip.security.social.KakaoTokenVerifier;
import com.kh.trip.security.social.NaverTokenVerifier;
import com.kh.trip.security.social.SocialUserInfo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
	// AuthServiceImpl:
	// 회원가입, 로그인, 로그아웃, 토큰 재발급, 소셜 로그인, 비밀번호 변경까지
	// "인증/인가 주변 업무 규칙"을 실제로 처리하는 구현체다.
	//
	// 왜 이 클래스가 길어질까?
	// 인증은 생각보다 여러 테이블과 규칙이 동시에 필요하기 때문이다.
	// - User                : 회원 기본 정보
	// - UserAuthProvider    : loginId / passwordHash / providerCode
	// - UserRole            : 권한 목록
	// - UserRefreshToken    : refresh token 저장/폐기
	// - JwtProvider         : 토큰 생성/검증
	//
	// 즉 "로그인 하나"처럼 보여도 실제로는 여러 도메인을 같이 다루는 실무형 서비스다.
	// [study] 초보자에게 이 클래스가 중요한 이유는, 인증이 단순 if문 하나가 아니라 여러 테이블/규칙/보안 개념이 묶인 기능이라는 걸 보여주기 때문이다.
	// [study] 정보처리기사 관점으로는 보안, 객체지향 설계, 데이터베이스 관계, 트랜잭션이 한곳에 모여 있는 좋은 예시다.
	// [study] 풀스택 관점에서는 로그인 화면에서 시작한 요청이 결국 어떤 데이터와 어떤 토큰 흐름으로 이어지는지 보여주는 핵심 서비스다.

	// 회원 기본정보를 저장하는 repository
	private final UserRepository userRepository;

	// 로그인 정보(loginId, passwordHash)를 저장하는 repository
	private final UserAuthProviderRepository userAuthProviderRepository;

	// 회원 권한 정보를 저장하는 repository
	private final UserRoleRepository userRoleRepository;

	// loginId로 사용자 인증 정보를 조회하는 서비스
	private final CustomUserDetailsService customUserDetailsService;

	// 비밀번호 암호화 / 비밀번호 비교를 위한 객체
	private final PasswordEncoder passwordEncoder;

	// access token, refresh token 생성과 검증을 담당하는 객체
	private final JwtProvider jwtProvider;

	// refresh token을 DB에 저장/조회하는 repository
	private final UserRefreshTokenRepository userRefreshTokenRepository;

	private final GoogleTokenVerifier googleTokenVerifier;

	private final KakaoTokenVerifier kakaoTokenVerifier;

	private final NaverTokenVerifier naverTokenVerifier;

	// refresh token 만료 시간(초)
	@Value("${jwt.refresh-token-expiration}")
	private long refreshTokenExpiration;

	// access token 만료 시간(초)
	@Value("${jwt.access-token-expiration}")
	private long accessTokenExpiration;

	@Override
	@Transactional
	public void register(RegisterRequestDTO request) {
		// register():
		// [study] 회원가입은 프론트 폼 입력 -> Controller -> AuthServiceImpl -> User/UserAuthProvider/UserRole 저장 흐름으로 이어진다.
		// [study] 한 번에 보면 단순 폼 제출 같지만, 실제로는 계정 정보, 인증 정보, 권한 정보가 나뉘어 저장되는 실무형 구조다.
		// register():
		// 프론트 회원가입 폼에서 보낸 RegisterRequestDTO를 받아
		// 1) 중복 체크
		// 2) User 저장
		// 3) UserAuthProvider 저장
		// 4) UserRole 저장
		// 을 한 트랜잭션으로 처리한다.

		// 이미 사용 중인 loginId면 회원가입 불가
		if (userAuthProviderRepository.existsByLoginId(request.getLoginId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
		}

		// 이미 사용 중인 email이면 회원가입 불가
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
		}

		// USERS 테이블에 저장할 회원 기본정보 생성
		// request DTO의 값이 여기서 Entity(User)로 바뀐다.
		User user = User.builder().userName(request.getUserName()).email(request.getEmail()).phone(request.getPhone())
				.enabled("1").build();

		// 회원 기본정보 저장
		User savedUser = userRepository.save(user);
		// save 후에는 DB가 발급한 userNo가 생기므로,
		// 그 뒤에 UserAuthProvider와 UserRole을 연결할 수 있게 된다.

		// USER_AUTH_PROVIDERS 테이블에 저장할 로그인 정보 생성
		// 비밀번호는 평문이 아니라 암호화해서 저장한다.
		// 즉 사용자가 입력한 password는 DB에 그대로 저장되지 않고
		// passwordEncoder.encode(...) 결과인 hash 문자열로 저장된다.
		UserAuthProvider authProvider = UserAuthProvider.builder().userNo(savedUser.getUserNo()).providerCode("LOCAL")
				.loginId(request.getLoginId()).passwordHash(passwordEncoder.encode(request.getPassword())).build();

		// 로그인 정보 저장
		userAuthProviderRepository.save(authProvider);

		// USER_ROLES 테이블에 기본 권한 ROLE_USER 저장
		// 회원가입 직후 기본 권한을 주지 않으면 이후 인증/인가 흐름에서 권한이 비어 있을 수 있다.
		UserRole userRole = UserRole.builder().userNo(savedUser.getUserNo()).roleCode("ROLE_USER").build();

		userRoleRepository.save(userRole);
		// 이런 식으로 회원가입 하나가 실제론 여러 테이블 insert로 나뉜다는 점이 중요하다.
		// 그래서 회원가입도 트랜잭션으로 보는 감각이 필요하다.
	}

	@Override
	public LoginResponseDTO login(LoginRequestDTO request) {
		// login():
		// [study] 로그인은 자격증 문제로 보면 인증(Authentication) 대표 예시이고, 실무로 보면 보안 + 세션 대체 구조 + 토큰 설계가 만나는 지점이다.
		// [study] 프론트 LoginPage에서 들어온 loginId/password가 여기까지 내려오고, 여기서 다시 accessToken/refreshToken 응답으로 바뀌어 프론트로 돌아간다.
		// login():
		// 사용자가 프론트 로그인 화면에서 보낸 loginId/password를 받아
		// 인증 성공 시 LoginResponseDTO를 반환한다.
		//
		// 응답 DTO 안에는 보통 다음이 들어간다.
		// - accessToken
		// - refreshToken
		// - 만료시간
		// - 로그인 사용자 기본 정보

		// 사용자가 입력한 loginId로 인증 정보를 조회한다.
		AuthUserPrincipal authUser;

		try {
			authUser = (AuthUserPrincipal) customUserDetailsService.loadUserByUsername(request.getLoginId());
		} catch (UsernameNotFoundException e) {
			throw new BadCredentialsException("아이디 또는 비밀번호가 올바르지 않습니다.");
		}

		// 입력한 비밀번호와 DB에 저장된 암호화 비밀번호를 비교한다.
		// matches(평문, 해시값) 구조라는 점이 중요하다.
		// 즉 요청 비밀번호를 다시 encode해서 단순 문자열 비교하는 방식이 아니다.
		if (!passwordEncoder.matches(request.getPassword(), authUser.getPassword())) {
			throw new BadCredentialsException("아이디 또는 비밀번호가 올바르지 않습니다.");
		}
		// matches(평문, 해시값) 순서를 자주 헷갈리는데,
		// 이 부분을 잘못 이해하면 비밀번호 비교 로직을 거꾸로 짜는 실수를 하기 쉽다.

		// 로그인 성공 시 access token과 refresh token을 생성한다.
		String accessToken = jwtProvider.generateAccessToken(authUser);
		String refreshToken = jwtProvider.generateRefreshToken(authUser);

		// refresh token을 DB에 저장하기 위한 객체 생성
		UserRefreshToken userRefreshToken = UserRefreshToken.builder().userNo(authUser.getUserNo())
				.tokenValue(refreshToken).expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration)).build();

		// refresh token 저장
		// 왜 DB에도 저장할까?
		// 서버가 refresh token을 추적/폐기/revoke 하기 위해서다.
		userRefreshTokenRepository.save(userRefreshToken);
		// 왜 refresh token을 DB에 따로 저장하느냐는 질문을 정말 많이 받는데,
		// 그래야 로그아웃, 강제 만료, 탈취 대응 같은 서버 통제가 가능해진다.

		// 로그인 성공 응답 데이터 반환
		return LoginResponseDTO.builder().grantType("Bearer").accessToken(accessToken).refreshToken(refreshToken)
				.accessTokenExpiresIn(accessTokenExpiration).refreshTokenExpiresIn(refreshTokenExpiration)
				.userNo(authUser.getUserNo()).loginId(authUser.getLoginId()).userName(authUser.getUserName())
				.roleNames(authUser.getRoleNames()).build();
	}

	@Override
	public TokenRefreshResponseDTO refresh(RefreshTokenRequestDTO request) {
		// refresh():
		// [study] 이 메서드는 "왜 access token과 refresh token을 둘 다 두는가"를 이해하기 좋은 지점이다.
		// [study] 보안에서는 짧게 사는 토큰(access)과 다시 발급받는 토큰(refresh)을 분리해 위험을 줄이는 전략을 많이 쓴다.
		// refresh():
		// access token이 만료됐을 때 refresh token으로 새 access token을 발급한다.
		//
		// 프론트 흐름:
		// 만료 감지 -> /api/auth/refresh 호출 -> 새 access token 수신 -> 이후 API에 다시 사용

		String refreshToken = request.getRefreshToken();

		if (!jwtProvider.validateToken(refreshToken)) {
			throw new RuntimeException("Invalid refresh token");
		}

		UserRefreshToken savedToken = userRefreshTokenRepository.findByTokenValue(refreshToken)
				.orElseThrow(() -> new RuntimeException("Refresh token not found"));

		if ("1".equals(savedToken.getRevokedYn())) {
			throw new RuntimeException("Refresh token revoked");
		}

		if (savedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("Refresh token expired");
		}

		Long userNo = jwtProvider.getUserNo(refreshToken);
		// refresh token 안에 저장된 userNo를 꺼내
		// 그 사용자의 최신 principal을 다시 만든다.
		// 즉 토큰만 믿고 끝내지 않고,
		// 다시 현재 사용자 상태를 읽어 최신 권한/활성 상태를 반영하는 구조라고 보면 된다.

		AuthUserPrincipal authUser = customUserDetailsService.loadUserByUserNo(userNo);

		String newAccessToken = jwtProvider.generateAccessToken(authUser);

		return TokenRefreshResponseDTO.builder().grantType("Bearer").accessToken(newAccessToken)
				.accessTokenExpiresIn(accessTokenExpiration).build();
	}

	@Override
	public void logout(LogoutRequestDTO request) {
		// logout():
		// access token을 "삭제"하는 게 아니라,
		// refresh token을 폐기(revoke)해서 이후 재발급을 막는 방식에 가깝다.
		// 요청에서 refresh token 추출
		String refreshToken = request.getRefreshToken();
		// refresh token 형식이 올바른지 먼저 확인
		if (!jwtProvider.validateToken(refreshToken)) {
			throw new RuntimeException("Invalid refresh token");
		}
		// DB에 저장된 refresh token 조회
		UserRefreshToken savedToken = userRefreshTokenRepository.findByTokenValue(refreshToken)
				.orElseThrow(() -> new RuntimeException("Refresh token not found"));
		// 토큰 안의 사용자 번호와 DB 저장 사용자가 다르면 처리하지 않음
		if (!savedToken.getUserNo().equals(jwtProvider.getUserNo(refreshToken))) {
			throw new RuntimeException("Refresh token owner mismatch");
		}
		// 이런 소유자 비교는 귀찮아 보여도 꼭 필요하다.
		// 인증 쪽은 "대충 맞겠지" 하고 넘어간 순간 나중에 보안 구멍이 되기 쉽다.
		// 특히 토큰은 문자열이라 눈으로 보기엔 그럴듯해 보여서 더 조심해야 한다.
		// 이미 폐기된 토큰이면 다시 처리하지 않음
		if ("1".equals(savedToken.getRevokedYn())) {
			throw new RuntimeException("Refresh token already revoked");
		}
		// refresh token 폐기 처리
		savedToken.revoke();
		// revoke() 후 DB 저장을 해야 실제 폐기 상태가 반영된다.
		// 이런 흐름을 이해하면 "로그아웃이 access token 문자열 삭제만은 아니다"라는 감각이 잡힌다.

		// 변경 내용 저장
		userRefreshTokenRepository.save(savedToken);
	}

	private LoginResponseDTO socialLogin(SocialUserInfo socialUser) {
		// socialLogin():
		// [study] 소셜 로그인은 공급자(구글/카카오/네이버)는 달라도, 우리 서비스 안에서는 결국 User/UserRole/AuthProvider 구조에 맞게 정리돼야 한다.
		// [study] 즉 외부 플랫폼 인증 결과를 우리 서비스의 사용자 모델로 번역하는 단계라고 보면 이해가 쉽다.
		// socialLogin():
		// 구글/카카오/네이버 로그인 공통 로직을 한 군데로 모은 메서드다.
		// provider별 차이는 "토큰 검증해 SocialUserInfo를 만드는 부분"까지만 두고,
		// 그 이후 회원 생성/기존 회원 로그인 처리는 공통화했다.
		// 실무에서는 이런 공통화가 정말 중요하다.
		// 공급자별로 전부 따로 짜기 시작하면 나중에 수정 포인트가 세 배로 늘어난다.

		Optional<UserAuthProvider> authProviderOpt = userAuthProviderRepository
				.findByProviderCodeAndProviderUserId(socialUser.getProviderCode(), socialUser.getProviderUserId());
		// providerCode + providerUserId 조합:
		// "어느 플랫폼의 누구냐"를 식별하는 핵심 키다.
		// 예를 들어 같은 숫자 id라도 구글의 123과 카카오의 123은 전혀 다른 사용자일 수 있다.

		Long userNo;

		if (authProviderOpt.isPresent()) {
			// 이미 가입된 소셜 계정이면 기존 userNo 사용
			userNo = authProviderOpt.get().getUserNo();
		} else {
			if (userRepository.existsByEmail(socialUser.getEmail())) {
				throw new RuntimeException("Email already exists");
			}
			// 이메일 중복을 다시 보는 이유:
			// 소셜 로그인은 편해 보여도 기존 로컬 계정과 충돌할 수 있다.
			// 이걸 가볍게 보면 "왜 내 계정이 갑자기 소셜 계정이랑 엮였지?" 같은 큰 문제로 번질 수 있다.

			// 첫 소셜 로그인이라면 User / UserAuthProvider / UserRole을 새로 만든다.
			User newUser = User.builder().userName(socialUser.getUserName()).email(socialUser.getEmail())
					.phone("SOCIAL").enabled("1").build();

			User savedUser = userRepository.save(newUser);

			UserAuthProvider authProvider = UserAuthProvider.builder().userNo(savedUser.getUserNo())
					.providerCode(socialUser.getProviderCode()).providerUserId(socialUser.getProviderUserId()).build();

			userAuthProviderRepository.save(authProvider);

			UserRole userRole = UserRole.builder().userNo(savedUser.getUserNo()).roleCode("ROLE_USER").build();

			userRoleRepository.save(userRole);

			userNo = savedUser.getUserNo();
		}

		User user = userRepository.findById(userNo).orElseThrow(() -> new RuntimeException("User not found"));

		List<UserRole> roles = userRoleRepository.findByUserNo(userNo);
		List<String> roleNames = roles.stream().map(UserRole::getRoleCode).toList();
		// toList():
		// stream()으로 흘려보낸 결과를 List로 모아 주는 메서드다.
		// 여기서는 UserRole 엔티티 목록을 "ROLE_USER" 같은 문자열 목록으로 바꾸고 있다.

		AuthUserPrincipal authUser = new AuthUserPrincipal(user.getUserNo(), user.getEmail(), "", user.getUserName(),
				user.getEmail(), user.getPhone(), user.getEnabled(), roleNames);
		// 소셜 로그인은 일반적으로 로컬 비밀번호가 없으므로 password 자리에 빈 문자열을 넣는다.
		// 즉 principal은 "현재 로그인한 사용자를 표현하는 공통 형식"이라고 보면 된다.
		// 로그인 방식이 LOCAL이든 SOCIAL이든, 이후 JWT 생성은 같은 principal 구조를 쓰는 편이 훨씬 관리하기 쉽다.

		String accessToken = jwtProvider.generateAccessToken(authUser);
		String refreshToken = jwtProvider.generateRefreshToken(authUser);

		UserRefreshToken userRefreshToken = UserRefreshToken.builder().userNo(authUser.getUserNo())
				.tokenValue(refreshToken).expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration)).build();

		userRefreshTokenRepository.save(userRefreshToken);

		return LoginResponseDTO.builder().grantType("Bearer").accessToken(accessToken).refreshToken(refreshToken)
				.accessTokenExpiresIn(accessTokenExpiration).refreshTokenExpiresIn(refreshTokenExpiration)
				.userNo(authUser.getUserNo()).loginId(authUser.getLoginId()).userName(authUser.getUserName())
				.roleNames(authUser.getRoleNames()).build();
	}

	@Override
	@Transactional
	public LoginResponseDTO googleLogin(GoogleLoginRequestDTO request) {
		// 구글은 여기서 idToken을 사용한다.
		// idToken은 "구글이 이 사용자 인증이 성공했다고 서명해 준 토큰" 정도로 이해하면 편하다.
		// 백엔드는 그 토큰을 바로 믿는 게 아니라, verifier를 통해 다시 확인한다.
		SocialUserInfo socialUser = googleTokenVerifier.verify(request.getIdToken());
		return socialLogin(socialUser);
	}

	@Override
	@Transactional
	public LoginResponseDTO kakaoLogin(KakaoLoginRequestDTO request) {
		// 카카오는 authorization code 기반이다.
		// code는 사용자 정보 그 자체가 아니라, 카카오 서버와 다시 교환하기 위한 일종의 교환권이라고 보면 된다.
		SocialUserInfo socialUser = kakaoTokenVerifier.verify(request.getCode());
		return socialLogin(socialUser);
	}

	@Override
	@Transactional
	public LoginResponseDTO naverLogin(NaverLoginRequestDTO request) {
		// 네이버도 큰 그림은 카카오와 비슷하다.
		// 즉 프론트가 외부 로그인 성공 결과를 백엔드로 보내고,
		// 백엔드는 그 결과를 다시 검증해서 우리 서비스 사용자로 연결한다.
		SocialUserInfo socialUser = naverTokenVerifier.verify(request.getCode());
		return socialLogin(socialUser);
	}

	@Override
	@Transactional
	public void changePassword(Long userNo, ChangePasswordRequestDTO request) {
		// changePassword():
		// 현재 로그인 사용자 번호(userNo)와 비밀번호 변경 요청 DTO를 받아
		// 로컬 계정의 비밀번호 해시를 새 값으로 바꾼다.
		//
		// 여기서 userNo는 보통 Controller가 @AuthenticationPrincipal 에서 꺼내 넘긴 값이다.
		UserAuthProvider authProvider = userAuthProviderRepository.findByUserNoAndProviderCode(userNo, "LOCAL")
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "로컬 로그인 계정만 비밀번호를 변경할 수 있습니다."));
		// providerCode가 LOCAL인지 다시 확인하는 이유:
		// 소셜 로그인 사용자는 비밀번호를 우리 서비스가 직접 관리하지 않기 때문이다.
		// 즉 구글/카카오/네이버 로그인 사용자의 비밀번호 변경 책임은 외부 공급자 쪽에 있다.
		if (!request.getNewPassword().equals(request.getNewPasswordConfirm())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "새 비밀번호와 비밀번호 확인이 일치하지 않습니다.");
		}
		authProvider.changePasswordHash(passwordEncoder.encode(request.getNewPassword()));
		// encode(...):
		// PasswordEncoder가 제공하는 메서드다.
		// 입력값: 사용자가 새로 입력한 평문 비밀번호
		// 반환값: DB에 저장할 해시 문자열
		// 이 부분은 정말 중요하다.
		// 비밀번호를 평문 그대로 저장하면 보안 사고가 나면 그대로 다 드러나기 때문이다.
		userAuthProviderRepository.save(authProvider);
	}
}

