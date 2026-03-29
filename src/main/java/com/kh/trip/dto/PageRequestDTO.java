package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PageRequestDTO {
	// PageRequestDTO:
	// 목록 화면에서 "몇 페이지를 볼지", "한 페이지에 몇 개를 볼지"를 담는 공통 요청 DTO다.
	//
	// 초보자 입장에서 여기서 중요한 감각:
	// 이 DTO는 "검색 결과 그 자체"가 아니라
	// "결과를 어떤 방식으로 잘라서 보고 싶은지"를 서버에 알려주는 요청 정보다.
	//
	// 예:
	// page = 1, size = 10
	// -> 첫 번째 페이지에서 10개 보여달라는 뜻
	//
	// 이 DTO는 보통
	// Controller 매개변수 -> Service -> PageRequest.of(...)
	// 흐름으로 이어진다.
	//
	// 초보자는 "이 정도는 그냥 int 두 개로 받아도 되지 않나?" 싶을 수 있다.
	// 맞는 말 같지만, 목록 API가 많아질수록 페이지/크기 규칙을 공통 DTO 하나로 맞추는 편이 훨씬 덜 헷갈린다.
	// 이런 공통 DTO가 있으면 컨트롤러와 서비스 코드도 더 일정한 모양으로 읽힌다.
	@Builder.Default
	private int page = 1;
	@Builder.Default
	private int size = 10;
}
