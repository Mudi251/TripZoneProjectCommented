package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WishListDTO {
	// WishListDTO:
	// 찜 데이터를 화면/API 용도로 옮길 때 쓰는 DTO다.
	//
	// WishList 엔티티는 구조가 비교적 단순해서
	// "사용자 번호 + 숙소 번호만 있으면 되는 거 아냐?" 싶을 수 있다.
	// 그런데 실제 프론트 화면은 찜 목록에서 숙소 정보까지 바로 그리고 싶어 한다.
	// 그래서 연관 Lodging 정보를 함께 담기 위해 DTO가 더 유용해진다.
	private Long wishListNo;
	// wishListNo:
	// 위시리스트 항목 자체의 식별자다.
	// 나중에 삭제/상세 동작을 걸 때 필요할 수 있다.
	private Long userNo;
	// userNo:
	// 어떤 사용자의 찜인지 알려주는 값
	private Long lodgingNo;
	// lodgingNo:
	// 어떤 숙소를 찜했는지 알려주는 값
	// lodgingDTO:
	// 찜 대상 숙소의 이름, 이미지, 가격 같은 정보를 더 풍부하게 담기 위한 중첩 DTO다.
	// 이런 식으로 DTO 안에 다른 DTO가 들어가면 프론트는 추가 API 호출 없이도 화면을 더 편하게 그릴 수 있다.
	// 초보자 때는 "왜 그냥 번호만 안 주지?" 싶을 수 있는데,
	// 화면 개발을 해보면 결국 카드에 표시할 숙소 정보가 더 필요해진다.
	// 그래서 이런 중첩 DTO 구조가 실전에서 꽤 자주 나온다.
	private LodgingDTO lodgingDTO;
}
