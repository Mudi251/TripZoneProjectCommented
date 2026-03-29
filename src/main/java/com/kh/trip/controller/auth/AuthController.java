package com.kh.trip.controller.auth;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.service.auth.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	// AuthController:
	// 회원가입, 로그인, 로그아웃, 토큰 재발급, 소셜 로그인처럼
	// "인증과 계정 접근 시작점"이 되는 API를 모아둔 컨트롤러다.
	//
	// 프론트 관점:
	// 로그인 페이지나 소셜 로그인 콜백 화면은 이 컨트롤러의 URL로 요청을 보낸다.
	// 예: POST /api/auth/login
	//
	// 인증 컨트롤러는 초보자들이 가장 많이 긴장하는 파일 중 하나다.
	// 로그인, 토큰, 비밀번호, 소셜 로그인 같은 말이 한꺼번에 나오기 때문이다.
	// 그런데 큰 그림은 생각보다 단순하다.
	// "누구인지 확인하고, 그 결과를 토큰이나 사용자 정보로 돌려주는 입구"
	// 라고 먼저 잡아두면 훨씬 덜 무섭다.

	// 인증 관련 비즈니스 로직은 service에게 맡긴다.
	private final AuthService authService;

	@PostMapping("/register")
	public Map<String, String> register(@Valid @RequestBody RegisterRequestDTO request) {
		// [study] 회원가입은 대부분의 서비스에서 "처음 만나는 백엔드 기능"이다.
		// [study] 그래서 이 메서드를 보면 DTO, 검증, 서비스 위임 패턴이 한 번에 다 보인다.
		// 프론트가 회원가입 폼(JSON)을 보내면 request DTO에 값이 바인딩된다.
		// request 안에는 email, password, phone 같은 가입 입력값이 들어 있다.
		// @Valid가 붙어 있다는 것도 중요하다.
		// 이 말은 DTO에 붙은 검증 규칙을 먼저 확인하고,
		// 이상한 값이 오면 서비스까지 보내기 전에 걸러낼 수 있다는 뜻이다.
		// 실무에서는 이런 1차 방어선이 생각보다 큰 차이를 만든다.

		// 회원가입 요청 데이터를 service로 넘긴다.
		authService.register(request);

		// 회원가입 성공 메시지를 응답한다.
		return Map.of("msg", "register success");
	}

	@PatchMapping("/password")
	public Map<String, String> changePassword(@AuthenticationPrincipal AuthUserPrincipal authUser,
			@Valid @RequestBody ChangePasswordRequestDTO request) {
		// 비밀번호 변경은 "누가 바꾸는가?"와 "무엇으로 바꾸는가?"가 둘 다 필요하다.
		// authUser -> 현재 로그인한 사람
		// request  -> 현재 비밀번호/새 비밀번호 같은 입력값
		// 비밀번호 기능은 실수하면 바로 보안 문제로 이어져서, 이런 흐름은 특히 천천히 읽는 게 좋다.
		//
		// 여기서 자주 하는 실수는
		// "프론트가 보내는 userNo를 믿고 비밀번호를 바꾸는" 식으로 짜는 거다.
		// 그런데 비밀번호 같은 기능은 더더욱 현재 로그인한 principal 기준으로 처리하는 편이 안전하다.
		authService.changePassword(authUser.getUserNo(), request);
		return Map.of("result", "SUCCESS");
	}

	@PostMapping("/login")
	public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
		// request:
		// 프론트 로그인 폼에서 보낸 loginId, password를 담고 있다.
		//
		// return LoginResponseDTO:
		// 로그인 성공 시 accessToken, refreshToken, 사용자 기본 정보 등을 내려주는 응답 DTO다.
		// loginId, password를 service로 넘겨 로그인 처리한다.
		// 성공하면 access token, refresh token 등을 응답한다.
		// 프론트는 이 응답을 받고 나서 access token을 저장해 이후 API 호출에 다시 실어 보낸다.
		//
		// 여기서 반환값이 LoginResponseDTO라는 점이 중요하다.
		// 로그인 결과는 단순 성공/실패만 주는 게 아니라,
		// 이후 화면 이동과 API 호출에 필요한 토큰/사용자 정보까지 같이 내려주는 경우가 많기 때문이다.
		return authService.login(request);
	}

	@PostMapping("/logout")
	public Map<String, String> logout(@Valid @RequestBody LogoutRequestDTO request) {
		// 로그아웃도 "그냥 세션 지우기"라고 생각하면 요즘 JWT 구조를 놓치기 쉽다.
		// refresh token 무효화까지 같이 보는 습관이 중요하다.
		// 세션 기반 로그인만 하던 시절 감각으로 보면 logout이 쉬워 보일 수 있는데,
		// 토큰 기반 인증에서는 "어떤 토큰을 더 이상 믿지 않게 만들 것인가"까지 같이 봐야 한다.
		authService.logout(request);
		return Map.of("msg", "logout success");
	}

	@PostMapping("/refresh")
	public TokenRefreshResponseDTO refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
		// access token이 만료되면 프론트는 refresh token을 이 API로 보내고,
		// 서비스는 refresh token이 유효한지 확인한 뒤 새 access token을 발급할 수 있다.
		// refresh token을 service로 넘겨 새 access token 발급을 요청한다.
		// 이 구조를 이해하면 "왜 access token과 refresh token을 둘 다 쓰지?"라는 의문도 훨씬 잘 풀린다.
		// 초보자 때 여기서 감을 못 잡으면,
		// "로그인은 됐는데 조금 지나면 왜 또 401이 나지?" 같은 상황을 이해하기 어렵다.
		// access token 만료와 refresh 흐름은 꼭 한 번 큰 그림으로 잡아두는 게 좋다.
		return authService.refresh(request);
	}

	@PostMapping("/google")
	public LoginResponseDTO googleLogin(@Valid @RequestBody GoogleLoginRequestDTO request) {
		// 프론트 소셜 로그인 화면에서 구글 OAuth 결과를 받아 이 API로 넘기면
		// 서비스가 구글 사용자 식별 정보를 바탕으로 프로젝트 사용자 계정과 연결한다.
		// 소셜 로그인은 겉보기엔 "구글 버튼 하나" 같지만,
		// 실제론 외부 플랫폼 계정과 우리 서비스 계정을 연결하는 흐름이라 생각보다 개념이 많다.
		// 그래서 이 컨트롤러를 읽을 때는 UserAuthProvider 같은 도메인도 같이 보면 이해가 빨라진다.
		return authService.googleLogin(request);
	}

	@PostMapping("/kakao")
	public LoginResponseDTO kakaoLogin(@Valid @RequestBody KakaoLoginRequestDTO request) {
		// 카카오는 여기서 code를 받는다.
		// 프론트는 카카오 로그인 성공 뒤 받은 authorization code를 백엔드에 넘기고,
		// 백엔드는 그 code로 카카오 서버와 다시 통신해 사용자 정보를 확인한다.
		return authService.kakaoLogin(request);
	}

	@PostMapping("/naver")
	public LoginResponseDTO naverLogin(@Valid @RequestBody NaverLoginRequestDTO request) {
		// 네이버도 큰 그림은 비슷하다.
		// "프론트가 외부 로그인 결과를 들고 오고, 백엔드가 다시 검증한다"는 흐름을 계속 기억하면 덜 헷갈린다.
		return authService.naverLogin(request);
	}

}
