package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewUpdateDTO {
	// ReviewUpdateDTO:
	// 사용자가 이미 작성한 리뷰를 수정할 때 프론트가 보내는 요청 DTO다.
	//
	// 이 DTO가 중요한 이유:
	// 리뷰 수정은 "리뷰 원본 Entity를 통째로 갈아끼우는 작업"이 아니다.
	// 보통은
	// - 평점 변경
	// - 내용 변경
	// - 이미지 목록 변경
	// 같은 일부 항목만 수정한다.
	// 그래서 수정용 DTO를 따로 두면 의도가 훨씬 분명해진다.

	// rating:
	// 수정 후 적용할 평점 값
	private Integer rating;
	// content:
	// 수정 후 적용할 리뷰 본문
	private String content;
	// imageUrls:
	// 수정 후 유지/적용할 이미지 URL 목록
	// 실무에서는 여기서 기존 이미지 유지/삭제 정책이 같이 꼬이기 쉬워서
	// 서비스에서 한 번 더 차분히 처리해 주는 편이 좋다.
	private List<String> imageUrls;
}
