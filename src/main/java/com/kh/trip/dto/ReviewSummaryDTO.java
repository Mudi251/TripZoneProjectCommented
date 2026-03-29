package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewSummaryDTO {
	// ReviewSummaryDTO:
	// 리뷰 조회 응답용 DTO다.
	//
	// 이름 그대로 "화면에 보여줄 리뷰 요약/상세 정보"를 담는다.
	// create 요청에서 쓰는 ReviewCreateDTO와 역할이 다르다는 점이 중요하다.
	// 요청 DTO와 응답 DTO를 나누면 프론트가 보내야 할 값과 받아야 할 값을 더 깔끔하게 분리할 수 있다.
	//
	// 초보자 포인트:
	// "리뷰 DTO 하나면 되는 거 아닌가?" 싶을 수 있는데,
	// 생성용 DTO와 조회용 DTO를 나누는 이유는 정말 자주 생긴다.
	// 보내는 값과 보여줘야 하는 값이 다르기 때문이다.

	private Long reviewNo; // 리뷰 번호
	private Long bookingNo; // 어떤 예약에 대한 리뷰인지 보여주는 연결값
	private Long userNo; // 작성 회원 번호
	private Long lodgingNo; // 어떤 숙소 리뷰인지 식별하는 값
	private Integer rating; // 평점
	private String content; // 리뷰 내용
	private LocalDateTime regDate; // 작성일
	private LocalDateTime updDate; // 수정일
	// images:
	// ReviewImage 엔티티 여러 건을 화면 친화적으로 다시 담은 DTO 목록이다.
	// 프론트는 이 목록을 바로 반복 렌더링해서 리뷰 이미지 갤러리를 만들 수 있다.
	private List<ReviewImageDTO> images; // 리뷰 이미지 목록

}
