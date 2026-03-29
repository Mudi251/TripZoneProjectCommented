package com.kh.trip.dto.auth.social;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KakaoLoginRequestDTO {
	// KakaoLoginRequestDTO:
	// 프론트가 카카오 로그인 후 백엔드에 전달하는 요청 DTO다.
	//
	// 여기서 보내는 값은 access token이 아니라 authorization code다.
	// 백엔드는 이 code를 가지고 카카오 서버에 다시 요청해서
	// access token을 발급받고, 그다음 사용자 정보를 조회한다.
	// 이 차이를 놓치면 구글/카카오 흐름이 왜 다른지 계속 헷갈릴 수 있다.
	// 즉 이 DTO는 "사용자 프로필"을 담는 상자가 아니라
	// "카카오와 다시 통신하기 위한 출발 재료"를 담는 상자라고 보면 이해가 훨씬 쉽다.

	@NotBlank(message = "code is required")
	private String code;
}
