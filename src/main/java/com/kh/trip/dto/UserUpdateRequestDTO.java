package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequestDTO {
	// UserUpdateRequestDTO:
	// 회원 정보 수정 화면에서 프론트가 백엔드로 보내는 요청 DTO다.
	//
	// 지금은 phone만 담고 있지만,
	// 구조상 나중에 이름, 이메일, 마케팅 수신 여부 같은 필드도 확장할 수 있다.
	//
	// 흐름:
	// 프론트 수정 폼 -> UserController.update(...)
	// -> UserServiceImpl.update(...)
	// -> User 엔티티 상태 변경
	//
	// 여기서 DTO가 따로 필요한 이유:
	// 회원 수정 화면이 User 엔티티 전체를 다 바꾸는 건 아니기 때문이다.
	// 보통은 이름, 전화번호, 이메일처럼 일부 필드만 바꾸고 싶을 때가 많다.
	// 그래서 "수정에 필요한 값만 담은 전용 상자"를 두는 편이 훨씬 안전하다.

	private String phone;
	// phone:
	// 지금은 이 필드 하나만 열어두고 있지만,
	// 나중에 요구사항이 커지면 address, marketingAgree 같은 값을 추가하는 식으로 확장할 수 있다.
}
