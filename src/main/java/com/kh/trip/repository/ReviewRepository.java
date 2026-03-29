package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
	// ReviewRepository:
	// 리뷰 데이터를 읽고 쓰는 창구다.
	// 후기 목록, 후기 중복 방지, 통계 계산에 필요한 메서드들이 모여 있다.

	// 특정 숙소 번호의 리뷰 목록을 최신순(리뷰번호 내림차순)으로 조회
	// 최신 리뷰부터 보여주고 싶을 때 흔히 쓰는 정렬 패턴이다.
	List<Review> findByLodging_LodgingNoOrderByReviewNoDesc(Long lodgingNo);

	// 같은 예약번호로 이미 리뷰가 있는지 확인
	// 예약당 1리뷰 제한 같은 규칙을 구현할 때 핵심이다.
	boolean existsByBooking_BookingNo(Long bookingNo);

	// 리뷰 번호로 단건 조회
	// reviewNo가 PK이긴 하지만, 이렇게 의미 있는 이름의 조회 메서드로 한 번 더 드러내는 팀도 많다.
	Optional<Review> findByReviewNo(Long reviewNo);

	// 특정 숙소의 전체 리뷰 개수
	// 통계 카드나 총 리뷰 수 표시에 바로 쓸 수 있다.
	long countByLodging_LodgingNo(Long lodgingNo);

	// 특정 숙소의 특정 별점 개수
	// 별점 5개 몇 건, 4개 몇 건 같은 분포를 만들 때 유용하다.
	long countByLodging_LodgingNoAndRating(Long lodgingNo, Integer rating);

	// 특정 숙소의 리뷰 전체 조회 (평균 계산용)
	// 평균 평점 계산처럼 합계를 직접 내고 싶을 때 사용한다.
	List<Review> findByLodging_LodgingNo(Long lodgingNo);
}
