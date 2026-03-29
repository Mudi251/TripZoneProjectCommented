package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
public class ReviewDTO {
	// ReviewDTO:
	// 리뷰 작성 요청과 리뷰 조회 응답에 모두 쓰이는 DTO다.
	//
	// 이 DTO가 중요한 이유:
	// 리뷰는 단순 글 하나가 아니라
	// - 어떤 예약에 대한 글인지
	// - 누가 쓴 글인지
	// - 어떤 숙소에 대한 글인지
	// - 평점은 몇 점인지
	// - 이미지가 몇 장인지
	// 를 같이 알아야 화면과 정책이 제대로 움직인다.
	//
	// 즉 이 DTO는 "리뷰 화면이 실제로 필요로 하는 재료"를 한 상자에 담은 셈이다.

	private Long reviewNo;
	// reviewNo:
	// 리뷰 자체의 식별 번호
	// 수정/삭제/상세 동작에서 기준이 된다.
	private Long bookingNo;
	// bookingNo:
	// 어떤 예약에 대한 리뷰인지 알려주는 값
	// 리뷰 작성 자격 검증에서 굉장히 중요하다.
	private Long userNo;
	// userNo:
	// 누가 쓴 리뷰인지 알려주는 값
	private Long lodgingNo;
	// lodgingNo:
	// 어떤 숙소 리뷰인지 알려주는 값
	// 프론트 숙소 상세 화면과 연결될 때 자주 쓰인다.
	private Integer rating;
	// rating:
	// 평점. 보통 1~5 범위를 가진다.
	// 리뷰 통계(평균, 별점 분포) 계산의 핵심 재료다.
	private String content;
	// content:
	// 사용자가 남긴 리뷰 본문
	private LocalDateTime regDate;
	// regDate:
	// 작성 시각
	private LocalDateTime updDate;
	// updDate:
	// 수정 시각

	// 리뷰 이미지 URL 목록
	@Builder.Default
	private List<String> imageUrls = new ArrayList<>();
	// @Builder.Default:
	// builder로 객체를 만들 때도 기본값을 유지하겠다는 뜻이다.
	// 이걸 안 붙이면 builder 사용 시 imageUrls가 null이 되어,
	// 나중에 반복문이나 화면 렌더링에서 생각보다 자주 터질 수 있다.
}
