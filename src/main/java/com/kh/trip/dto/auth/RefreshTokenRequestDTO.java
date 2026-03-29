package com.kh.trip.dto.auth;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.
// [study] access token이 만료됐다고 해서 사용자를 바로 로그아웃시키지 않으려면,
// [study] refresh token으로 새 access token을 받는 흐름이 필요할 수 있다.
// [study] 이 DTO는 바로 그 "토큰 재발급 요청"의 입력 상자다.


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenRequestDTO {
	// 여기서 refreshToken 필드는
	// 프론트가 저장해 둔 refresh token 문자열을 담는다.
	// 이 값이 서버로 들어오면,
	// 서버는 "이 토큰이 진짜 맞는지, 아직 유효한지, DB에 저장된 값과 맞는지" 등을 확인하고
	// 새 access token을 줄지 판단한다.
	//
	// 초보자는 이 흐름을 자주 헷갈린다.
	// access token과 refresh token 둘 다 토큰이라 비슷해 보이기 때문이다.
	// 그런데 access token은 "API 호출용",
	// refresh token은 "새 access token 재발급용"
	// 이라는 차이를 계속 기억해 두면 훨씬 덜 꼬인다.

	@NotBlank(message = "refreshToken is required")
	private String refreshToken;
}
