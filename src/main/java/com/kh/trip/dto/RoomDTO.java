package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.util.ArrayList;
import java.util.List;

import com.kh.trip.domain.enums.RoomStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomDTO {
	// RoomDTO:
	// 객실 등록/수정/조회용 DTO다.
	//
	// Room 엔티티와 많이 닮았지만,
	// 프론트가 숙소 상세 화면에서 객실 정보를 바로 렌더링하기 쉽게 조금 더 응답 친화적으로 쓰기 좋다.
	// 예를 들어 imageUrls 같은 필드는 Room 엔티티 원본보다 화면 요구사항에 더 가까운 표현이다.
	//
	// 객실 DTO를 볼 때 좋은 질문:
	// - 이 값은 객실 자체 정보인가?
	// - 아니면 화면 표시 편의 때문에 붙인 값인가?
	// 이 둘을 구분해서 읽으면 Entity와 DTO 차이가 훨씬 빨리 잡힌다.
	
	private Long roomNo; // 객실 번호
	private Long lodgingNo; // 어떤 숙소에 속한 객실인지 보여주기 위해 추가
	private String roomName; // 객실 이름
	private String roomType; // 객실 타입
	private String roomDescription; // 객실 설명
	private Integer maxGuestCount; // 최대 수용 인원
	private Integer pricePerNight; // 1박 가격
	private Integer roomCount; // 객실 개수
	private RoomStatus status; // 객실 상태

	// 이미지 URL 목록
	// imageUrls:
	// RoomImage 엔티티 여러 건을 화면에 바로 보여주기 쉬운 형태(List<String>)로 다시 포장한 값이라고 보면 된다.
	// 즉 DTO는 "화면이 쓰기 쉬운 모양"을 우선할 수 있다는 대표 예시다.
	// 초보자는 여기서 "왜 RoomImage 엔티티 목록을 그대로 안 주지?" 하고 궁금해질 수 있는데,
	// 프론트 입장에선 이미지 URL 문자열 목록만 있어도 렌더링이 훨씬 간단해질 때가 많다.
	@Builder.Default
	private List<String> imageUrls = new ArrayList<>();

}
