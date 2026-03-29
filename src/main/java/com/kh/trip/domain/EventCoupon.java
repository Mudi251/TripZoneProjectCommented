package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] EventCoupon은 이벤트와 쿠폰을 연결하는 중간 엔티티다.
// [study] 쉽게 말하면 "이 이벤트를 통해 어떤 쿠폰이 발급되거나 연결되는가?"를 표현하는 매핑 테이블 느낌이다.
// [study] 이런 중간 엔티티는 초보자에게 낯설 수 있는데, N:M(다대다) 관계를 실무에서 풀어낼 때 자주 등장한다.


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 이벤트와 쿠폰 연결 기록을 엔티티로 다루겠다는 표시다.
@Entity

// @Table(name = "EVENT_COUPONS"):
// 실제 테이블 이름은 EVENT_COUPONS다.
@Table(name = "EVENT_COUPONS")

// @Getter:
// getter 자동 생성
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자 자동 생성
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드 생성자 자동 생성
@AllArgsConstructor

// @Builder:
// builder 생성 지원
@Builder
public class EventCoupon {
	// eventCouponNo는 연결 기록 한 건의 번호다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_EVENT_COUPONS")
	@SequenceGenerator(name = "SEQ_EVENT_COUPONS", sequenceName = "SEQ_EVENT_COUPONS", allocationSize = 1)
	@Column(name = "EVENT_COUPON_NO")
	private Long eventCouponNo;
	
	// event는 어떤 이벤트와 연결됐는지 나타낸다.
	// 예를 들어 특정 프로모션 이벤트에서 전용 쿠폰을 발급하는 흐름을 떠올리면 이해가 쉽다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EVENT_NO", nullable = false)
	private Event event;

	// coupon은 어떤 쿠폰과 연결됐는지 나타낸다.
	// 이벤트 하나가 쿠폰 하나 이상과 연결될 수도 있고,
	// 같은 쿠폰이 여러 이벤트 정책과 엮일 여지도 있어서 이런 중간 구조가 필요해질 수 있다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "COUPON_NO", nullable = false)
	private Coupon coupon;
	//
	// 이런 중간 엔티티를 보면 좋은 감각:
	// "다대다 관계를 그냥 바로 테이블 하나로 끝내지 않고,
	// 연결 자체를 별도 데이터처럼 다루기도 하는구나"
	// 실무에서는 연결에 추가 속성(우선순위, 발급 조건, 노출 기간 등)이 붙기 시작하면
	// 이런 구조가 훨씬 더 자주 쓰인다.
}
