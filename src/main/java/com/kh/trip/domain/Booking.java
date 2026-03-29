package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.BookingStatus;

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
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 이 클래스가 BOOKINGS 테이블과 연결되는 JPA 엔티티라는 뜻이다.
@Entity
// @Table(name = "BOOKINGS"):
// 실제 DB 테이블 이름을 BOOKINGS로 지정한다.
@Table(name = "BOOKINGS")
// @Getter:
// getter 메서드를 Lombok이 자동 생성한다.
@Getter
// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// 기본 생성자는 JPA 때문에 필요하지만, public으로 너무 열어두지 않으려는 의도가 담겨 있다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 자동 생성한다.
@AllArgsConstructor
// @Builder:
// 빌더 패턴으로 객체를 만들 수 있게 해 준다.
@Builder
public class Booking extends BaseTimeEntity {
	// Booking 엔티티:
	// 사용자가 실제로 예약을 생성하면 저장되는 핵심 데이터다.
	// "누가(User) 어떤 객실(Room)을 언제부터 언제까지 예약했는가?"를 담는다.
	//
	// 프로젝트 흐름에서 매우 중요하다:
	// 프론트 예약 페이지 -> Controller -> Service -> Booking save()
	// 이후 결제(Payment), 마이페이지 예약 내역, 쿠폰 사용 여부까지 이 예약을 기준으로 연결된다.

	// @Id:
	// BOOKING_NO를 기본 키로 사용한다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_bookings")
	@SequenceGenerator(name = "seq_bookings", sequenceName = "SEQ_BOOKINGS", allocationSize = 1)
	@Column(name = "BOOKING_NO")
	private Long bookingNo;

	// @ManyToOne(fetch = FetchType.LAZY):
	// Booking 여러 건이 User 한 명에 연결될 수 있다는 뜻이다.
	// fetch = FetchType.LAZY 는 지금 당장 user를 다 읽지 말고 필요할 때 읽겠다는 옵션이다.
	@ManyToOne(fetch = FetchType.LAZY)
	// @JoinColumn(name = "USER_NO", nullable = false):
	// USER_NO라는 외래키 컬럼으로 연결하고, null은 허용하지 않겠다는 뜻이다.
	@JoinColumn(name = "USER_NO", nullable = false)
	// user:
	// 이 예약을 한 회원이다.
	private User user;

	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 예약이 같은 객실 타입(Room)에 연결될 수 있으니 다대일 관계다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ROOM_NO", nullable = false)
	// room:
	// 예약 대상 객실이다.
	// room을 통해 다시 lodging까지 접근할 수 있으므로 숙소명/객실명/가격 표시가 가능하다.
	private Room room;

	// userCoupon은 optional 관계라서 nullable을 명시하지 않았다.
	// 즉 쿠폰 없이 예약하는 흐름도 허용된다고 이해하면 된다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USER_COUPON_NO")
	// userCoupon:
	// 예약 시 사용한 쿠폰이 있으면 연결된다.
	// 쿠폰을 쓰지 않은 예약이라면 null일 수 있다.
	private UserCoupon userCoupon;

	@Column(name = "CHECK_IN_DATE", nullable = false)
	// checkInDate, checkOutDate:
	// 실제 숙박 기간을 의미한다.
	// 예약 중복 검사, n박 계산, 마이페이지 표시 등에 사용된다.
	private LocalDateTime checkInDate;

	@Column(name = "CHECK_OUT_DATE", nullable = false)
	private LocalDateTime checkOutDate;

	@Column(name = "GUEST_COUNT", nullable = false)
	// @Positive:
	// 1보다 큰 양수만 허용한다.
	// 인원수나 가격 같은 값에 0 이하가 들어가면 예약 의미가 무너져서 이런 검증을 붙여 둔다.
	@Positive
	private Long guestCount;

	@Column(name = "PRICE_PER_NIGHT", nullable = false)
	@Positive
	private Long pricePerNight;

	// @Builder.Default:
	// builder를 쓸 때도 기본값 0L을 유지하게 해 주는 옵션이다.
	@Builder.Default
	@Column(name = "DISCOUNT_AMOUNT", nullable = false)
	@Min(0)
	private Long discountAmount = 0L;

	@Column(name = "TOTAL_PRICE", nullable = false)
	@Min(0)
	private Long totalPrice;

	// @Enumerated(EnumType.STRING):
	// enum 값을 DB에 숫자가 아니라 문자열 이름으로 저장하겠다는 뜻이다.
	@Enumerated(EnumType.STRING)
	@Column(name = "STATUS", nullable = false)
	@Builder.Default
	// status:
	// 예약의 현재 상태다.
	// PENDING(대기), CONFIRMED(확정), CANCELED(취소), COMPLETED(완료) 같은 흐름으로 바뀐다.
	private BookingStatus status = BookingStatus.PENDING; // pending, confirmed, canceled, completed

	@Column(name = "REQUEST_MESSAGE", length = 500)
	// requestMessage:
	// 사용자가 예약 시 남긴 추가 요청사항이다.
	private String requestMessage;

	@PrePersist
	public void validateNewBooking() {
		// 엔티티가 DB에 insert되기 직전에 마지막 안전검사를 한다.
		// Service에서도 검증하지만, Entity 차원에서도 최소 규칙을 지켜 데이터 무결성을 보조한다.
		// 1. 체크아웃 > 체크인 검증
		if (checkInDate == null || checkOutDate == null) {
			throw new IllegalStateException("체크인/체크아웃 날짜는 필수입니다.");
		}
		// 체크아웃이 체크인보다 이전이거나 같으면 안됨
		if (!checkOutDate.isAfter(checkInDate)) {
			throw new IllegalStateException("체크아웃 날짜는 체크인 날짜보다 이후여야 합니다.");
		}
		// 2. 과거 날짜 예약 방지
		if (checkInDate.isBefore(LocalDateTime.now())) {
			throw new IllegalStateException("과거 날짜로는 예약할 수 없습니다.");
		}
	}

	public void cancel() {
		// cancel():
		// 예약 상태를 취소로 바꾸는 도메인 메서드다.
		// 동시에 연관 쿠폰이 있으면 restore()를 호출해 쿠폰을 다시 사용 가능 상태로 되돌린다.
		// 이런 식으로 연관 엔티티까지 함께 건드리는 메서드는 편리하지만,
		// 어디까지가 Booking 책임인지 경계가 흐려질 수 있어서 실무에선 서비스 로직과 역할 분리를 늘 같이 점검해야 한다.
		this.status = BookingStatus.CANCELED;

		// 연관된 쿠폰이 있다면 복구
		if (this.userCoupon != null) {
			this.userCoupon.restore(); // status를 ACTIVE로 바꾸는 메서드
		}
	}

	public void complete() {
		// 숙박 완료 처리
		// 이 메서드 하나가 끝이 아니라, 실무에선 보통 마일리지 적립이나 회원 등급 재평가가 뒤따르기도 한다.
		this.status = BookingStatus.COMPLETED;
	}

	public void confirm() {
		// 예약 확정 처리
		// 결제 성공 직후 이 상태로 바뀌는 흐름을 많이 떠올리면 이해가 쉽다.
		this.status = BookingStatus.CONFIRMED;
	}
}
