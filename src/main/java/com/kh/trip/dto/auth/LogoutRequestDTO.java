package com.kh.trip.dto.auth;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.
// [study] 로그아웃도 그냥 버튼 하나처럼 보이지만, 토큰 기반 인증에서는 어떤 refresh token을 무효화할지 서버가 알아야 할 때가 많다.
// [study] 그래서 이런 짧은 요청 DTO도 인증 흐름 전체에서는 꽤 중요한 조각이다.


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogoutRequestDTO {

	// refreshToken은 로그인 연장이나 재발급에 쓰이는 토큰이다.
	// 로그아웃할 때 이 값을 서버에 보내서 "이 토큰은 더 이상 쓰지 못하게 해 달라"는 의미로 사용될 수 있다.
	//
	// message 속성에 들어 있는 문구는 검증 실패 시 사용자/프론트에 보여 줄 기본 메시지다.
	// @NotBlank:
	// null도 안 되고, 빈 문자열도 안 되고, 공백만 있는 문자열도 안 된다는 뜻이다.
	// 이런 기본 검증이 있어야 서비스 안에서 "값이 비었나?"를 또 반복해서 검사하는 부담이 줄어든다.
	@NotBlank(message = "refreshToken is required")
	private String refreshToken;
}
