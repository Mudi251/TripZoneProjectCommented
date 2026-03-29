package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Coupon;
import com.kh.trip.domain.EventCoupon;

public interface EventCouponRepository extends JpaRepository<EventCoupon, Long> {
	// EventCouponRepository:
	// 이벤트와 쿠폰의 연결 중간 테이블(EventCoupon)을 다루는 창구다.
	// 다대다 관계를 실무에서는 그냥 바로 엮기보다 이런 중간 엔티티로 푸는 경우가 많다.
	
	@Query("select c from EventCoupon ec left join ec.coupon c where ec.event.eventNo = :eventNo")
	// @Query(...):
	// JPA 메서드 이름만으로 표현하기 애매한 조회를 직접 JPQL로 적은 것이다.
	// 입력값
	// - eventNo: 어떤 이벤트에 연결된 쿠폰을 찾을지
	// 반환값
	// - List<Coupon>: 그 이벤트에 연결된 쿠폰 목록
	//
	// left join ec.coupon c 는 EventCoupon 중간 엔티티를 거쳐 실제 Coupon 엔티티를 꺼내오겠다는 뜻이다.
	// 쉽게 말하면 "이 이벤트에 매달린 쿠폰들만 뽑아와"라는 요청이다.
	List<Coupon> findCouponsByEventNo(@Param("eventNo") Long eventNo);
	
}
