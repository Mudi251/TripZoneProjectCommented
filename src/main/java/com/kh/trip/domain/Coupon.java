package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] Coupon은 할인 정책을 실제 데이터로 표현하는 엔티티다.
// [study] 화면에서는 "쿠폰 이름, 할인값, 기간, 상태" 정도로 보이지만, 백엔드에서는 결제/예약 로직과 꽤 강하게 연결된다.
// [study] 초보자는 쿠폰을 그냥 숫자 깎아 주는 값 정도로 보기 쉬운데, 시작일/종료일/상태/할인 방식이 모두 맞아야 제대로 동작한다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.CouponStatus;
import com.kh.trip.domain.enums.DiscountType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 이 클래스가 JPA 엔티티라는 뜻이다.
@Entity
// @Table(name = "COUPONS"):
// 실제 DB 테이블 이름을 COUPONS로 쓰겠다는 의미다.
// 여기서 name = ... 은 "이 애노테이션에 전달하는 설정값 이름"이라고 생각하면 된다.
@Table(name = "COUPONS")
// @Getter:
// 필드들의 getter 메서드를 Lombok이 자동 생성한다.
@Getter
// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// 기본 생성자를 자동 생성하되, 접근 수준(access)을 protected로 두겠다는 뜻이다.
// 여기서
// - access = : 생성자를 어느 범위까지 열어둘지 정하는 옵션
// - AccessLevel.PROTECTED : protected 접근제한자로 만들겠다는 값
//
// 왜 이렇게 하냐면,
// JPA는 기본 생성자가 필요하지만 public으로 완전히 열어두면 아무 데서나 무분별하게 생성하기 쉬워지기 때문이다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 자동 생성한다.
@AllArgsConstructor
// @Builder:
// builder 패턴으로 객체를 만들 수 있게 해 준다.
@Builder
public class Coupon extends BaseTimeEntity {
	// couponNo는 쿠폰 자체를 구분하는 기본 키다.
	@Id
	// @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_coupons"):
	// 기본 키를 어떤 방식으로 자동 생성할지 정한다.
	// 여기서
	// - strategy = GenerationType.SEQUENCE : DB 시퀀스를 쓰겠다는 뜻
	// - generator = "seq_coupons" : 아래 @SequenceGenerator의 이름을 참조하겠다는 뜻
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_coupons")
	// @SequenceGenerator:
	// 시퀀스 생성 규칙을 자세히 적는 애노테이션이다.
	// - name = "seq_coupons" : JPA 코드 안에서 부를 내부 이름
	// - sequenceName = "SEQ_COUPONS" : 실제 DB에 존재하는 시퀀스 이름
	// - allocationSize = 1 : 번호를 1개씩 가져오겠다는 뜻
	@SequenceGenerator(name = "seq_coupons", sequenceName = "SEQ_COUPONS", allocationSize = 1)
	// @Column(name = "COUPON_NO"):
	// 이 필드가 DB의 COUPON_NO 컬럼과 연결된다는 뜻이다.
	@Column(name = "COUPON_NO")
	private Long couponNo;

	// user는 "이 쿠폰을 발급한 사용자"와 연결된다.
	// 주석만 보면 단순 FK처럼 보이지만, 실제로는 운영자/관리자/호스트 같은 발급 주체 흐름과 연결될 수 있다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 다대일 관계라는 뜻이다.
	// 여기서
	// - fetch = FetchType.LAZY : 지금 당장 user를 다 읽지 말고, 필요할 때 나중에 읽자는 옵션이다.
	// 초보자는 이걸 그냥 외우기 쉬운데, 실무에서는 무심코 eager로 두면 쿼리가 너무 많이 나갈 수 있다.
	@ManyToOne(fetch = FetchType.LAZY)
	// @JoinColumn(name = "ISSUED_BY_USER_NO", nullable = false):
	// 외래키 컬럼을 어떻게 연결할지 정한다.
	// - name = "ISSUED_BY_USER_NO" : DB 컬럼 이름
	// - nullable = false : null이면 안 된다는 뜻
	@JoinColumn(name = "ISSUED_BY_USER_NO", nullable = false)
	private User user;
	
	// couponName은 화면에 보여 줄 이름이자, 운영자가 구분하는 대표 이름이다.
	// @Column(...):
	// 컬럼 세부 옵션을 적는 곳이다.
	// - name = "COUPON_NAME" : DB 컬럼 이름
	// - length = 100 : 최대 길이 100
	// - unique = true : 중복 불가
	// - nullable = false : null 불가
	@Column(name = "COUPON_NAME", length = 100, unique = true, nullable = false)
	private String couponName;

	// discountType은 "정액 할인인지, 정률 할인인지"를 구분한다.
	// 이 값은 DiscountType enum과 연결되고, 실제 계산 로직에서 꽤 중요하다.
	@Column(name = "DISCOUNT_TYPE", nullable = false)
	// @Enumerated(EnumType.STRING):
	// enum 값을 DB에 저장할 때 문자열 이름으로 저장하겠다는 뜻이다.
	// 즉 ACTIVE, USED 같은 글자가 들어간다고 보면 된다.
	// 반대로 ORDINAL을 쓰면 숫자로 저장되는데, enum 순서가 바뀌면 위험해질 수 있어 STRING을 더 자주 쓴다.
	@Enumerated(EnumType.STRING)
	private DiscountType discountType;

	// discountValue는 실제 할인 수치다.
	// 예를 들어 정액이면 5000원, 정률이면 10% 같은 식으로 해석될 수 있다.
	@Column(name = "DISCOUNT_VALUE", nullable = false)
	@Positive
	private Long discountValue;

	// 쿠폰도 기간이 있다.
	// 날짜가 어긋나면 "보이는데 못 쓰는 쿠폰" 같은 문제가 생기기 쉬워서 검증이 중요하다.
	@Column(name = "START_DATE", nullable = false)
	private LocalDateTime startDate;

	@Column(name = "END_DATE", nullable = false)
	private LocalDateTime endDate;

	// status는 CouponStatus enum을 쓴다.
	// ACTIVE, USED, EXPIRED 같은 상태에 따라 화면 노출과 적용 가능 여부가 달라질 수 있다.
	@Enumerated(EnumType.STRING)
	@Column(name = "STATUS", nullable = false)
	// @Builder.Default:
	// builder 생성 시 status를 안 넣으면 기본값 INACTIVE를 유지한다.
	// 쿠폰은 처음 만들자마자 바로 활성화하지 않고, 검수 후 오픈하는 흐름도 많아서 이런 기본값이 나름 중요하다.
	@Builder.Default
	private CouponStatus status = CouponStatus.INACTIVE; // active, inactive, delete, expiration

	public void changeCouponName(String couponName) {
		// changeCouponName(couponName):
		// 쿠폰 표시 이름을 바꾼다.
		// 운영자가 이벤트 문구를 조정할 때 호출될 수 있다.
		this.couponName = couponName;
	}
	
	public void changeDiscountType(DiscountType discountType) {
		// 정액 할인인지, 정률 할인인지 바꾼다.
		// 이 값을 바꾸면 결제 계산 방식 자체가 달라지기 때문에 실제 운영에서는 조심해서 다뤄야 한다.
		this.discountType = discountType;
	}
	
	public void changeDiscountValue(Long discountValue) {
		// 할인 수치를 바꾼다.
		// 예: 3000원 -> 5000원, 10% -> 15%
		this.discountValue = discountValue;
	}
	
	public void changeStartDate(LocalDateTime startDate) {
		// 쿠폰 사용 가능 시작 시점을 바꾼다.
		this.startDate = startDate;
	}
	
	public void changeEndDate(LocalDateTime endDate) {
		// 쿠폰 사용 종료 시점을 바꾼다.
		// 운영 중 날짜를 바꿀 땐 이미 발급된 사용자쿠폰과 충돌하지 않는지도 같이 봐야 한다.
		this.endDate = endDate;
	}
	
	public void changeStatus(CouponStatus status) {
		// 쿠폰 활성/비활성/만료 상태를 바꾼다.
		this.status = status;
	}
	
	@PrePersist
	@PreUpdate
	public void validateDates() {
		// 쿠폰도 이벤트와 마찬가지로 날짜 검증이 중요하다.
		// 만약 종료일이 시작일보다 빠르면,
		// 화면에서는 쿠폰이 떠도 실제 적용에서는 말이 안 되는 상태가 만들어질 수 있다.
		// 이런 건 나중에 결제 쪽 버그처럼 보이기도 해서, 초기에 막는 게 훨씬 낫다.
		if (startDate != null && endDate != null) {
			// endDate가 startDate와 같거나 그보다 이전이면 에러 발생
			if (!endDate.isAfter(startDate)) {
				throw new IllegalStateException("종료 일시는 시작 일시보다 최소 1초 이상 뒤여야 합니다.");
			}
		}
	}

}
