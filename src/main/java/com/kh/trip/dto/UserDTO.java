package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import com.kh.trip.domain.enums.MemberGradeName;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
	// UserDTO:
	// 회원 정보를 화면/응답 용도로 내보낼 때 사용하는 DTO다.
	// 아주 쉽게 말하면, User 엔티티 원본에서 화면이 필요한 부분만 잘라 담은 회원용 포장 상자다.
	//
	// 어디서 만들어지나?
	// - UserServiceImpl.entityToDTO(User user)
	//
	// 어디로 가나?
	// - UserController.getMyInfo()
	// - UserController.getUserDetail()
	// - 관리자 회원 목록 응답(PageResponseDTO<UserDTO>)
	//
	// 즉 User 엔티티 원본을 프론트에 직접 보내지 않고,
	// 화면에 필요한 값만 담아 전달하는 회원 응답 모델이다.
	//
	// 왜 굳이 이렇게 나눌까?
	// User 엔티티는 DB 구조와 더 가깝고, 연관관계나 내부용 필드가 섞일 수 있다.
	// 반면 프론트는 보통 "회원 목록에 필요한 값", "상세에 필요한 값"처럼 필요한 조각만 원한다.
	// DTO를 쓰면 필요한 값만 안전하게 꺼내 보낼 수 있어서 화면/API 설계가 훨씬 안정적이다.
	private Long userNo;
	private String userName;
	private String email;
	private String phone;
	private MemberGradeName gradeName;
	private Long mileage;
	// enabled:
	// "1"이면 활성 회원, "0"이면 탈퇴/비활성 회원으로 보는 상태값이다.
	// 관리자 화면에서 활성/탈퇴 구분에 사용된다.
	private String enabled;

}
