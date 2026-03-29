package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] UserCoupon은 "쿠폰 정책(Coupon)"이 실제로 "어느 사용자(User)에게 발급되었는가"를 표현하는 엔티티다.
// [study] 이걸 따로 두는 이유는 간단하다. 쿠폰 원본 정책과, 사용자가 실제로 가진 쿠폰 인스턴스는 의미가 다르기 때문이다.
// [study] 실무에서도 템플릿(정책)과 발급본(사용자 소유분)을 분리하는 경우가 많다. 그래야 같은 쿠폰 정책을 여러 사용자에게 나눠 줄 수 있다.

import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.CouponStatus;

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
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 사용자에게 발급된 쿠폰 한 장을 DB 엔티티로 다루겠다는 뜻이다.
@Entity

// @Table(name = "USER_COUPONS"):
// 실제 DB 테이블 이름을 USER_COUPONS로 지정한다.
@Table(name = "USER_COUPONS")

// @Getter:
// getter 메서드를 자동 생성한다.
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA가 사용할 기본 생성자를 자동 생성한다.
// protected 제한을 둬서 아무 데서나 빈 객체를 막 만들지 못하게 한다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 생성한다.
@AllArgsConstructor

// @Builder:
// builder 방식 생성 지원
@Builder
public class UserCoupon extends BaseTimeEntity{
	// userCouponNo는 "사용자에게 발급된 쿠폰 한 장"의 번호다.
	// 원본 쿠폰 번호와는 다르다. 쿠폰 정책 하나가 여러 사람에게 발급될 수 있기 때문이다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_user_coupons")
	@SequenceGenerator(name = "seq_user_coupons", sequenceName = "SEQ_USER_COUPONS", allocationSize = 1)
	@Column(name = "USER_COUPON_NO")
	private Long userCouponNo;

	// user는 이 쿠폰을 실제로 가진 사용자다.
	// 마이페이지 "내 쿠폰 목록"은 결국 이 연관관계를 기준으로 조회하게 된다.
	// fetch = FetchType.LAZY 는 쿠폰 목록을 읽는 순간 user 전체를 즉시 읽지 않게 하려는 선택이다.
	@ManyToOne(fetch = FetchType.LAZY)
	// nullable = false 이므로 사용자 없는 사용자쿠폰은 허용하지 않는다.
	@JoinColumn(name = "USER_NO", nullable = false)
	private User user;

	// coupon은 어떤 쿠폰 정책에서 이 사용자 쿠폰이 만들어졌는지 가리킨다.
	// 예를 들어 "봄맞이 10% 할인 쿠폰"이라는 원본 정책이 있고, 그게 여러 사용자에게 발급되는 구조를 떠올리면 된다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "COUPON_NO", nullable = false)
	private Coupon coupon;

	// issuedAt은 언제 발급됐는지 기록한다.
	// 사용자에게 "언제 받은 쿠폰인가"를 보여주거나 운영 추적을 할 때 중요해진다.
	@Column(name = "ISSUED_AT", nullable = false)
	private LocalDateTime issuedAt;

	// usedAt은 언제 사용했는지 기록한다.
	// 이 값이 null이 아니면 "이미 사용된 쿠폰"으로 판단하기 쉬워진다.
	// 실무에서는 사용 여부를 단순 boolean 하나보다, 실제 시각까지 남기는 편이 훨씬 유용하다.
	@Column(name = "USED_AT")
	private LocalDateTime usedAt;

	// status는 이 사용자 쿠폰이 현재 활성인지, 사용완료인지, 만료인지 같은 상태를 뜻한다.
	// 원본 Coupon의 상태와도 연결되지만, 사용자 발급본 자체의 상태도 따로 관리해야 하는 경우가 많다.
	// @Enumerated(EnumType.STRING):
	// 쿠폰 상태를 문자열로 저장한다.
	@Enumerated(EnumType.STRING)
	@Column(name = "STATUS", nullable = false)

	// @Builder.Default:
	// builder 생성 시 기본 상태를 ACTIVE로 유지하기 위한 표시다.
	@Builder.Default
	private CouponStatus status = CouponStatus.ACTIVE; // active,expired, used

	public void changeStatus(CouponStatus status) {
		// 상태 변경은 단순해 보여도 중요하다.
		// 쿠폰은 화면에서는 "사용 가능"으로 보여야 하는데 실제 결제에선 막히거나, 반대로 써야 하는 쿠폰이 안 보이는 문제가 생기면 사용자 경험이 크게 나빠진다.
		this.status = status;
	}
	
	public void changeUsedAt(LocalDateTime usedAt) {
		// 사용 시각을 기록하는 메서드다.
		// 나중에 "언제 사용했는지"가 문의 대응이나 환불 로직에서 꽤 중요한 근거가 될 수 있다.
		this.usedAt = usedAt;
	}
	
	public CouponStatus determineFinalStatus() {
	    // determineFinalStatus()는 이름 그대로 "최종 상태를 다시 판단"하는 메서드다.
	    // 이런 메서드는 실무에서 꽤 중요하다.
	    // 왜냐하면 쿠폰 상태는 한 필드만 보는 게 아니라
	    // - 사용했는지
	    // - 원본 쿠폰이 비활성인지
	    // - 기간이 지났는지
	    // 를 함께 봐야 하기 때문이다.
	    //
	    // 초보자는 종종 "status 필드 하나 바꾸면 끝 아닌가?" 하고 생각하기 쉬운데,
	    // 실제로는 이런 재판단 로직이 있어야 상태가 덜 꼬인다.
	    // 이미 사용 기록(날짜)이 있다면 USED
	    if (this.usedAt != null) {
	        this.status = CouponStatus.USED;
	        return this.status; 
	    }
	    
	    // 이미 USED 상태라면 그대로 유지(Enum == 비교 사용)
	    if (this.status == CouponStatus.USED) {
	        return this.status;
	    }

	    // 기간 및 원본 쿠폰 상태 확인 로직
	    LocalDateTime now = LocalDateTime.now();
	    if (this.coupon != null && this.coupon.getEndDate().isBefore(now)) {
	        this.status = CouponStatus.EXPIRED;
	    } else if (this.coupon != null && this.coupon.getStatus() == CouponStatus.INACTIVE) {
	        this.status = CouponStatus.INACTIVE;
	    } else {
	    	//기본값설정
	        this.status = CouponStatus.ACTIVE;
	    }
	    // 최종 결정된 상태
	    return this.status; 
	}
	
	public void restore() {
		// restore()는 "이미 사용 처리했던 사용자 쿠폰을 다시 되돌리는 흐름"으로 볼 수 있다.
		// 예를 들어 결제 취소나 예약 취소로 쿠폰을 복구해야 할 때 이런 동작이 필요할 수 있다.
		//
		// 사용 일시 초기화
		this.usedAt = null; 
		// 원본 쿠폰의 상태 따라감.
		determineFinalStatus();
	}
}
