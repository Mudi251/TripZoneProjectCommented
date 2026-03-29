package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;

import com.kh.trip.dto.ReviewDTO;
import com.kh.trip.dto.ReviewStatsDTO;

public interface ReviewService {
	// ReviewService:
	// 리뷰 기능이 무엇을 할 수 있는지 보여주는 "계약서"다.
	//
	// 컨트롤러는 이 인터페이스만 알고 있으면 되고,
	// 실제 구현 세부사항은 ReviewServiceImpl에 숨긴다.
	// 이런 분리를 해 두면 테스트, 리팩터링, 역할 구분이 훨씬 편해진다.

	ReviewDTO createReview(Long loginUserNo, ReviewDTO reviewDTO);
	// createReview(...):
	// 로그인한 사용자 번호와 리뷰 입력 DTO를 받아 새 리뷰를 만든다.
	// 여기서 loginUserNo를 따로 받는 이유는
	// "누가 쓰는가"를 프론트가 보내는 userNo가 아니라
	// 인증된 현재 사용자 기준으로 판단하기 위해서다.

	ReviewDTO updateReview(Long loginUserNo, Long reviewNo, ReviewDTO reviewDTO);
	// updateReview(...):
	// 어떤 리뷰를(reviewNo), 누가(loginUserNo), 무엇으로(reviewDTO) 바꿀지 한 번에 받는다.

	void deleteReview(Long loginUserNo, Long reviewNo);
	// deleteReview(...):
	// 본인 리뷰인지 확인한 뒤 삭제하는 흐름과 연결된다.

	List<ReviewDTO> getReviewsByLodging(Long lodgingNo);
	// getReviewsByLodging(...):
	// 숙소 상세 화면용 리뷰 목록 조회

	ReviewStatsDTO getReviewStatsByLodging(Long lodgingNo);
	// getReviewStatsByLodging(...):
	// 평균 평점, 별점 분포처럼 "집계된 결과"를 돌려준다.

}
