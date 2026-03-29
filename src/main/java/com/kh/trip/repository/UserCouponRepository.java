package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.UserCoupon;

public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {
	// UserCouponRepository:
	// 실제 사용자에게 발급된 쿠폰(UserCoupon)을 다루는 창구다.
	// 원본 쿠폰 정책(Coupon)과 달리, "누가 언제 받았는가"가 핵심이다.
	//
	// 여기서 초보자가 자주 놓치는 포인트:
	// Coupon은 정책 원본이고, UserCoupon은 "실제 발급본"이라는 점이다.
	// 이 구분이 안 잡히면 서비스 코드에서 왜 둘 다 필요한지 계속 헷갈리게 된다.

	@Query("select count(uc) > 0 from UserCoupon uc where uc.user.userNo = :userNo and uc.coupon.couponNo = :couponNo and uc.status != 'INACTIVE'")
	// existenceCheck():
	// 이미 같은 사용자가 같은 쿠폰을 들고 있는지 확인한다.
	// count(...) > 0처럼 boolean을 바로 돌려주는 JPQL도 가능하다는 예제다.
	// 이런 체크를 안 하고 무작정 발급하면 중복 쿠폰 지급 사고가 날 수 있다.
	Boolean existenceCheck(@Param("userNo") Long userNo, @Param("couponNo") Long couponNo);

	@Query("select uc from UserCoupon uc left join fetch uc.coupon c where uc.user.userNo = :userNo")
	// left join fetch:
	// UserCoupon을 읽으면서 연결된 Coupon도 함께 채워 넣는다.
	// 마이페이지 쿠폰 화면에서 쿠폰 이름/할인값을 바로 쓰려면 이런 방식이 편하다.
	//
	// Pageable:
	// "몇 페이지를 몇 개씩 볼지"를 담은 요청 정보다.
	// 초보자는 Page와 List가 헷갈리기 쉬운데,
	// Page는 데이터 목록 + 전체 개수/페이지 정보까지 함께 들고 있는 더 큰 상자라고 생각하면 된다.
	Page<UserCoupon> findByUser(Long userNo, Pageable pageable);

	@Query("select uc from UserCoupon uc left join fetch uc.coupon c where uc.user.userNo = :userNo order by uc.issuedAt desc")
	// issuedAt 내림차순이 아니라 desc 정렬을 직접 줘서 최신 발급 쿠폰부터 보려는 흐름이다.
	// 마이페이지에서 "최근 받은 쿠폰부터" 보여주는 UX와 바로 연결된다.
	java.util.List<UserCoupon> findMypageCoupons(@Param("userNo") Long userNo);
}
