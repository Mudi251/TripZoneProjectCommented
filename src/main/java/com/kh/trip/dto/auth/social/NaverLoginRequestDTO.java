package com.kh.trip.dto.auth.social;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NaverLoginRequestDTO {
	// NaverLoginRequestDTO:
	// 네이버 로그인 후 프론트가 백엔드에 넘기는 요청 DTO다.
	//
	// 카카오와 비슷하게, 여기서는 authorization code를 받는다.
	// 즉 이 DTO는 "최종 사용자 정보"가 아니라
	// "사용자 정보를 얻기 위해 교환할 임시 코드"를 담는 상자에 가깝다.
	// 여기 감각을 놓치면
	// "왜 프론트가 이름/이메일을 안 보내고 code만 보내지?"에서 자주 막히게 된다.

	@NotBlank(message = "code is required")
	private String code;
}
