package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.kh.trip.domain.ReviewImage;

public interface ReviewImageRepository extends JpaRepository<ReviewImage, Long> {
	// ReviewImageRepository:
	// 리뷰 본문과 분리된 리뷰 이미지 테이블을 다루는 창구다.
	// 리뷰 수정/삭제 흐름을 이해할 때 같이 보면 좋은 repository다.

	// findByReview_ReviewNoOrderBySortOrderAsc(...)는
	// "특정 리뷰 번호(reviewNo)에 속한 이미지들을 sortOrder 오름차순으로 조회"하는 메서드다.
	// 입력값은 reviewNo 하나이고,
	// 반환값은 List<ReviewImage>다.
	//
	// 이름이 길어서 처음엔 부담스럽지만,
	// findBy / Review_ReviewNo / OrderBySortOrderAsc
	// 세 덩어리로 끊어 읽으면 훨씬 편하다.
	//
	// 실무에서도 이미지처럼 순서가 중요한 데이터는
	// 이런 정렬 메서드가 빠지면 화면 표시 순서가 뒤죽박죽되어서 꽤 골치 아파진다.
	List<ReviewImage> findByReview_ReviewNoOrderBySortOrderAsc(Long reviewNo);

	// deleteByReview_ReviewNo(...)는
	// 특정 리뷰에 속한 이미지들을 한 번에 삭제하는 메서드다.
	// 입력값은 reviewNo이고, 반환값은 없다.
	//
	// 이런 메서드는 리뷰 수정/삭제 기능에서 자주 연결된다.
	// 예를 들어 리뷰를 통째로 갈아엎을 때 기존 이미지들을 먼저 지우고 다시 저장하는 흐름이 있을 수 있다.
	// deleteBy... 메서드는 "조건에 맞는 행들을 한 번에 지운다"는 뜻으로 읽으면 된다.
	void deleteByReview_ReviewNo(Long reviewNo);
}
