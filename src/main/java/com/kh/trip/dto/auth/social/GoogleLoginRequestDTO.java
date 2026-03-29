package com.kh.trip.dto.auth.social;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GoogleLoginRequestDTO {
	// GoogleLoginRequestDTO:
	// 프론트가 구글 로그인 성공 후 백엔드에 보내는 요청 DTO다.
	//
	// 구글은 여기서 보통 idToken을 전달한다.
	// 백엔드는 이 토큰을 바로 믿지 않고,
	// GoogleTokenVerifier를 통해 다시 검증한 뒤 사용자 정보를 꺼낸다.

	// @NotBlank:
	// 검증(Validation) 애노테이션이다.
	// 빈 문자열이거나 아예 값이 없으면 요청을 잘못된 것으로 본다.
	// 이런 기본 검증을 빼먹으면 나중에 서비스 안쪽에서 null 처리 지옥이 시작되기 쉽다.
	@NotBlank(message = "idToken is required")
	private String idToken;
}
