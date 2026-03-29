package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewStatsDTO {
	// ReviewStatsDTO:
	// 리뷰 목록 화면이나 숙소 상세 화면에서
	// "리뷰가 전체적으로 어떤 분포를 보이는지" 한눈에 보여주기 위한 요약 DTO다.
	//
	// 이런 DTO가 왜 필요할까?
	// 리뷰 원본을 하나하나 다 내려주면
	// 프론트가 다시 평균을 계산하고, 5점 몇 개인지 세고, 1점 몇 개인지 세야 한다.
	// 그런데 이런 집계는 보통 백엔드/DB가 더 잘한다.
	// 그래서 서비스가 미리 요약 통계를 만들어 화면에 바로 주는 편이 훨씬 실용적이다.
	//
	// 이 DTO는 보통
	// - ReviewRepository 집계 결과
	// - ReviewServiceImpl 가공
	// - ReviewController 응답
	// 흐름으로 이어진다.

	// totalReviewCount:
	// 전체 리뷰 개수
	// 프론트는 이 값으로 "리뷰 128개" 같은 문구를 바로 그릴 수 있다.
	private Long totalReviewCount;
	// averageRating:
	// 평균 평점
	// 별점 평균을 소수점 한 자리로 보여줄지 같은 표현은 프론트에서 할 수 있지만,
	// 원본 평균 계산 자체는 보통 백엔드/DB가 하는 편이 효율적이다.
	private Double averageRating;
	// rating5Count:
	// 5점 리뷰 개수
	private Long rating5Count;
	// rating4Count:
	// 4점 리뷰 개수
	private Long rating4Count;
	// rating3Count:
	// 3점 리뷰 개수
	private Long rating3Count;
	// rating2Count:
	// 2점 리뷰 개수
	private Long rating2Count;
	// rating1Count:
	// 1점 리뷰 개수
	private Long rating1Count;
	//
	// 이런 통계 DTO가 따로 있다는 건 좋은 신호다.
	// 왜냐하면 프론트가 리뷰 목록 수백 건을 다 받아서 다시 세지 않아도 되기 때문이다.
	// 즉 "집계는 백엔드/DB가, 화면 표현은 프론트가" 맡는 구조라고 보면 된다.

}
