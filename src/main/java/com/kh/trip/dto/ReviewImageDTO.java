package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewImageDTO {
	// ReviewImageDTO:
	// 리뷰에 딸린 이미지 한 장 정보를 프론트에 보내기 위한 DTO다.
	//
	// 초보자가 자주 헷갈리는 부분:
	// "이미지는 그냥 리뷰 DTO 안에 문자열 몇 개 넣으면 되지 않나?"
	// 처음엔 그렇게 보여도,
	// 나중에 이미지 번호, 정렬 순서, 등록일 같은 정보가 필요해지면
	// 별도 DTO가 훨씬 덜 꼬인다.

	// reviewImageNo:
	// 리뷰 이미지 식별 번호
	private Long reviewImageNo;
	// imageUrl:
	// 실제 파일 자체가 아니라, 브라우저가 요청할 수 있는 경로나 URL
	private String imageUrl;
	// sortOrder:
	// 여러 장일 때 어떤 순서로 보여줄지 정하는 값
	private Integer sortOrder;
	// regDate:
	// 등록 시각. 운영 추적이나 정렬 기준으로 활용될 수 있다.
	private LocalDateTime regDate;

}
