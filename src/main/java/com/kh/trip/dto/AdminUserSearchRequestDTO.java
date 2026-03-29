package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class AdminUserSearchRequestDTO extends PageRequestDTO {
	// AdminUserSearchRequestDTO:
	// 관리자 회원 목록 화면에서 백엔드로 보내는 검색 조건 DTO다.
	//
	// 이 DTO는 PageRequestDTO를 상속하므로
	// page, size 같은 페이징 정보도 함께 가진다.
	//
	// 즉 이 객체 하나에
	// - 어떤 조건으로 검색할지(type, keyword, enabled)
	// - 몇 페이지를 볼지(page, size)
	// 가 같이 담긴다.
	//
	// 이런 DTO가 좋은 이유:
	// 관리자 화면은 보통 "검색 + 필터 + 페이징"이 같이 움직인다.
	// 이걸 각각 따로 받으면 컨트롤러 매개변수가 지저분해지기 쉬워서,
	// 한 DTO에 묶어 두는 편이 훨씬 읽기 편하고 확장하기도 쉽다.
	private String type; // name, email, all
	private String keyword; // 검색어
	// 회원 상태 필터: "1"(활성), "0"(탈퇴), "all"(전체)
	private String enabled;
}
