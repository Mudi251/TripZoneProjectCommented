package com.kh.trip.service.auth;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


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

public interface AuthService {
	// AuthService 인터페이스:
	// 인증 기능의 "기능 목록 계약서" 역할을 한다.
	//
	// 왜 interface를 두는가?
	// 1. Controller는 "무엇을 할 수 있는지"만 알면 되고
	// 2. 실제 구현 방식은 AuthServiceImpl에 숨길 수 있기 때문이다.
	// 3. 나중에 테스트 대역(Mock)이나 다른 구현체로 교체하기도 쉬워진다.
	//
	// 즉 실무에서는
	// Controller -> 인터페이스(AuthService) 의존
	// 실제 동작 -> 구현체(AuthServiceImpl)
	// 구조를 자주 사용한다.

	// 회원가입 요청 DTO를 받아 회원/로그인정보/권한을 생성한다.
	void register(RegisterRequestDTO request);

	// 로그인 요청 DTO를 받아 access token / refresh token이 담긴 응답 DTO를 반환한다.
	LoginResponseDTO login(LoginRequestDTO request);

	// 로그아웃 시 refresh token 폐기 처리
	void logout(LogoutRequestDTO request);

	// 현재 사용자(userNo)의 비밀번호 변경
	void changePassword(Long userNo, ChangePasswordRequestDTO request);

	// refresh token으로 새 access token 발급
	TokenRefreshResponseDTO refresh(RefreshTokenRequestDTO request);

	// 소셜 로그인 흐름들
	// 여기서 request DTO가 공급자별로 나뉘는 이유:
	// 구글은 idToken을 보내고,
	// 카카오/네이버는 authorization code를 보내는 식으로 입력 구조가 조금씩 다르기 때문이다.
	// 즉 "소셜 로그인"이라는 큰 그림은 같아도,
	// 실제 프론트가 들고 오는 값은 공급자마다 다를 수 있다.
	LoginResponseDTO googleLogin(GoogleLoginRequestDTO request);

	LoginResponseDTO kakaoLogin(KakaoLoginRequestDTO request);

	LoginResponseDTO naverLogin(NaverLoginRequestDTO request);
}
