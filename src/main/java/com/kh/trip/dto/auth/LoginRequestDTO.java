package com.kh.trip.dto.auth;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO {
	// LoginRequestDTO:
	// 로그인 화면에서 프론트가 백엔드 `/api/auth/login` 으로 보내는 요청 DTO다.
	//
	// 어디서 쓰이나?
	// - 프론트 로그인 폼 입력값
	// -> AuthController.login(@RequestBody LoginRequestDTO request)
	// -> AuthServiceImpl.login(request)
	//
	// 즉 사용자가 폼에 입력한 값을 처음 받아 담는 "로그인 입력 상자"라고 보면 된다.
	@NotBlank(message = "loginId is required")
	// loginId:
	// 사용자가 로그인 화면에서 입력한 아이디
	// @NotBlank:
	// null, 빈 문자열, 공백만 있는 문자열을 모두 막는다.
	// 로그인은 아주 기본 기능처럼 보여도,
	// 이런 1차 검증을 빼먹으면 서비스 안에서 예외 처리가 지저분해지기 쉽다.
	private String loginId;

	@NotBlank(message = "password is required")
	// password:
	// 사용자가 입력한 비밀번호 평문
	// 이 값은 DB에 그대로 저장하지 않고, 로그인 비교에만 사용된다.
	// 여기서 초보자들이 자주 헷갈리는 포인트:
	// "프론트가 password를 보내니까 백엔드도 password 문자열을 들고 있네?"
	// 맞다. 다만 그건 비교를 위한 순간값이고,
	// DB에는 PasswordEncoder로 해시한 값만 저장하는 게 핵심이다.
	private String password;
}
