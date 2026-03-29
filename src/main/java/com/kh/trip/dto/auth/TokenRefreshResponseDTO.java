package com.kh.trip.dto.auth;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TokenRefreshResponseDTO {
	// TokenRefreshResponseDTO:
	// refresh token 검증이 성공했을 때,
	// 백엔드가 새 access token을 담아 보내는 응답 DTO다.
	//
	// 초보자 포인트:
	// refresh API는 보통 refresh token 자체를 다시 주는 게 아니라,
	// "새 access token"을 주는 용도로 많이 사용된다.
	// 즉 프론트는 이 응답을 받고 기존 저장소의 access token만 교체한 뒤,
	// 다시 원래 API 요청을 이어갈 수 있다.

	private String grantType;
	// grantType:
	// 보통 "Bearer"가 들어간다.
	// Authorization 헤더를 만들 때 `Bearer <토큰>` 형태로 쓰기 때문에 같이 내려주는 경우가 많다.
	private String accessToken;
	// accessToken:
	// 새로 발급된 API 호출용 토큰
	// 이후 프론트는 이 문자열을 Authorization 헤더에 실어 다시 보호된 API를 호출한다.
	private Long accessTokenExpiresIn;
	// accessTokenExpiresIn:
	// 이 토큰이 몇 초 동안 유효한지 알려주는 값
	// 프론트가 만료 시점을 계산하거나, 미리 재발급 전략을 세울 때 도움이 된다.
}
