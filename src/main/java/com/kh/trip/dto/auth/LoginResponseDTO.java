package com.kh.trip.dto.auth;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponseDTO {
	// LoginResponseDTO:
	// 로그인 성공 후 백엔드가 프론트로 돌려주는 응답 DTO다.
	//
	// 어디서 만들어지나?
	// - AuthServiceImpl.login()
	// - AuthServiceImpl.socialLogin()
	//
	// 프론트는 이 DTO를 받아
	// accessToken / refreshToken / 사용자 정보 를 세션 저장소 등에 보관한다.
	//
	// 이 DTO가 중요한 이유:
	// 로그인은 단순히 "성공했습니다" 한 줄로 끝나면 안 된다.
	// 성공한 뒤에 프론트가 앞으로 인증이 필요한 API를 호출할 수 있어야 하기 때문에
	// 토큰과 현재 로그인 사용자 정보가 함께 내려가야 한다.

	// grantType:
	// 보통 "Bearer" 문자열이 들어간다.
	// 프론트는 이후 Authorization 헤더를 만들 때 참고할 수 있다.
	private String grantType;
	// accessToken:
	// 실제 API 호출 인증용 토큰
	private String accessToken;
	// refreshToken:
	// access token 만료 시 재발급 요청용 토큰
	private String refreshToken;
	private Long accessTokenExpiresIn;
	private Long refreshTokenExpiresIn;

	// 아래 값들은 "지금 로그인한 사람이 누구인가?"를 프론트가 알 수 있게 도와주는 정보다.
	private Long userNo;
	private String loginId;
	private String userName;
	private List<String> roleNames;
}
