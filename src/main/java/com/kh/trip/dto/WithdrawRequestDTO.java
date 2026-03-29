package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.
// [study] 회원 탈퇴는 화면에서는 버튼 하나처럼 보여도, 백엔드 입장에서는 이유(reason) 같은 입력값을 받아 처리할 수 있다.
// [study] 이런 짧은 DTO를 가볍게 보면 안 되는 이유는, 사용자가 보낸 요청 형식을 가장 먼저 고정해 주는 역할을 하기 때문이다.


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WithdrawRequestDTO {
	// @NotBlank는 jakarta validation이 제공하는 검증 애노테이션이다.
	// 쉽게 말하면 "이 값은 null도 안 되고, 빈칸도 안 된다"는 규칙이다.
	// 회원 탈퇴 사유를 아예 비워서 보내면 안 된다는 뜻으로 읽으면 된다.
	//
	// 초보자는 DTO가 짧으면 별 의미 없어 보인다고 느끼기 쉬운데,
	// 실무에서는 이런 검증 한 줄 빠져서 화면에서는 보내졌는데 서버에서 애매한 데이터가 저장되는 일이 꽤 자주 생긴다.
	@NotBlank
	private String reason;
}
