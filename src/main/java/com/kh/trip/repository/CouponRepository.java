package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Coupon;
import com.kh.trip.domain.enums.CouponStatus;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
	// CouponRepository:
	// 쿠폰 원본 정책 데이터를 다루는 창구다.
	// 쿠폰은 "이름/할인값"만 있는 게 아니라, 기간이 지나면 상태도 바뀌어야 하므로 배치성 업데이트가 자주 붙는다.
	//
	// 쿠폰 시스템에서 자주 생기는 실수 중 하나가
	// 화면에만 만료라고 표시하고, DB 상태는 안 바꾸는 경우다.
	// 그러면 다른 기능에서 여전히 사용 가능 쿠폰처럼 보일 수 있어서 정합성이 깨진다.

	@Modifying
	@Query("update Coupon c set c.status = :after where c.endDate <= :today and c.status = :before")
	// @Modifying:
	// select 조회가 아니라 update/delete처럼 실제 DB 값을 바꾸는 쿼리라는 뜻이다.
	// 초보 때 이걸 빼먹으면 실행은 했는데 값이 안 바뀌는 상황을 만나기 쉽다.
	//
	// updateStatusForEndDate():
	// 쿠폰 만료일이 지난 것들을 ACTIVE -> EXPIRED 같은 상태로 한꺼번에 바꾸는 용도다.
	// 보통 스케줄러와 같이 묶어서 읽으면 이해가 잘 된다.
	//
	// 입력값:
	// - today: 현재 시각
	// - after: 바꿀 이후 상태
	// - before: 바꾸기 전 상태
	//
	// 반환값:
	// 없음(void)
	// 실제 효과는 DB 행 여러 개가 갱신되는 것이다.
	void updateStatusForEndDate(@Param("today") LocalDateTime today, @Param("after") CouponStatus expired,
			@Param("before") CouponStatus active);

}
