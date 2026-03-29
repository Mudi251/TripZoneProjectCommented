package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class MypageDTO {
	// MypageDTO:
	// 마이페이지와 관련된 "응답 DTO / 요청 DTO"를 한 파일에 모아둔 클래스다.
	//
	// 왜 이렇게 내부 static class로 많이 나눴을까?
	// - 마이페이지 기능은 홈, 프로필, 예약, 쿠폰, 마일리지, 결제, 위시리스트, 문의 등 응답 종류가 많다.
	// - 하지만 전부 "마이페이지"라는 같은 기능 묶음이므로 파일을 하나로 모아 관리하면 찾기 쉽다.
	//
	// 매우 중요한 관점:
	// 이 파일의 클래스들은 DB 테이블이 아니다.
	// 즉 User, Booking, Payment 같은 Entity를 그대로 보내지 않고,
	// 프론트 화면이 쓰기 좋은 모양으로 다시 포장한 "응답 전용 그릇"이다.
	//
	// 데이터 흐름:
	// Entity(User, Booking, Payment, WishList 등)
	// -> MypageServiceImpl 이 필요한 값만 꺼내 가공
	// -> MypageDTO.* 에 담기
	// -> Controller return
	// -> JSON 응답
	// -> 프론트 mypageService.js 가 받아 화면 렌더링
	//
	// DTO를 이해할 때 마이페이지는 정말 좋은 예시다.
	// 왜냐하면 한 화면 안에 User, Booking, Payment, Coupon, WishList처럼 여러 도메인 정보가 섞이기 때문이다.
	// 이럴 때 엔티티 하나를 그대로 보내는 방식으로는 화면 요구사항을 맞추기 어렵다.
	// 그래서 서비스가 여러 엔티티에서 필요한 조각만 꺼내 "화면 중심"으로 다시 조립하는데,
	// 그 결과물이 바로 이 MypageDTO 안의 클래스들이라고 보면 된다.
	// 초보자에게 이 파일이 중요한 이유는,
	// "DTO가 왜 이렇게 많아지는지"를 가장 잘 보여주기 때문이다.
	// 화면이 많아지고, 화면마다 필요한 데이터 모양이 달라질수록 DTO도 자연스럽게 세분화된다.

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class HomeResponse {
		// HomeResponse:
		// /api/mypage/home 응답 전체 모양이다.
		// 프론트 홈 화면은 이 DTO 하나만 받으면
		// 상단 프로필 요약 + overview 카드 + 메뉴 목록을 한 번에 그릴 수 있다.
		private ProfileSummary profileSummary;
		private Overview overview;
		private List<MenuItem> menus;
		// 이 필드 셋을 보면 홈 화면이 실제로
		// "프로필 영역 + 숫자 요약 영역 + 메뉴 영역"으로 나뉜다는 걸 거꾸로 읽을 수도 있다.
		// DTO는 화면 구조를 거꾸로 이해하는 좋은 단서가 되기도 한다.
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Overview {
		// Overview:
		// 홈 화면에서 숫자 카드 형태로 보여줄 요약 데이터다.
		// 예: 다가오는 예약 수, 위시리스트 수, 사용 가능한 쿠폰 수, 결제 완료 수
		private long upcomingBookingCount;
		private long wishlistCount;
		private long availableCouponCount;
		private long paidCount;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class MenuItem {
		// MenuItem:
		// 마이페이지 홈에서 "예약 내역", "위시리스트", "쿠폰" 같은
		// 바로가기 메뉴 카드 하나를 표현한다.
		private String title;
		private String subtitle;
		private String href;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ProfileResponse {
		// ProfileResponse:
		// 프로필 화면 전체 응답이다.
		// summary는 상단 핵심 정보,
		// details는 아래쪽 상세 행 목록이라고 이해하면 쉽다.
		private ProfileSummary summary;
		private List<ProfileDetail> details;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ProfileSummary {
		// ProfileSummary:
		// User, MemberGrade, UserAuthProvider 등에서 가져온 정보를
		// 프로필 상단 카드에 맞게 단순화한 DTO다.
		private String name;
		private String grade;
		private String gradeHint;
		private String status;
		private String joinedAt;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ProfileDetail {
		// label / value:
		// 화면에서 "이름 : 홍길동", "이메일 : abc@..."처럼 세로 정보행을 만들기 좋게 단순화한 구조다.
		private String label;
		private String value;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class BookingResponse {
		// BookingResponse:
		// 예약 화면의 전체 응답 구조다.
		// summary는 카운트 요약, items는 실제 예약 카드 목록이다.
		private BookingSummary summary;
		private List<BookingItem> items;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class BookingSummary {
		private long totalCount;
		private long upcomingCount;
		private long completedCount;
		private long canceledCount;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class BookingItem {
		// BookingItem:
		// 프론트 예약 카드 하나를 그리기 위한 필드 묶음이다.
		// 실제 값 출처:
		// - bookingId, checkInDate, status 등은 Booking 엔티티
		// - lodgingName 은 Booking -> Room -> Lodging 경로
		// - canViewPayment 는 PaymentRepository로 조회한 결제 존재 여부
		private String bookingId;
		private Long lodgingId;
		private String lodgingName;
		private String name;
		private Long roomId;
		private String roomName;
		private String checkInDate;
		private String checkOutDate;
		private String stay;
		private long guestCount;
		private String status;
		private String bookingStatus;
		private String bookingStatusLabel;
		private long bookingAmount;
		private String price;
		private boolean canCancel;
		private boolean canReview;
		private boolean canViewPayment;
		// 이런 boolean 필드는 처음엔 단순해 보여도 꽤 중요하다.
		// 프론트는 이 값 하나로 버튼을 보여줄지 말지 결정할 수 있기 때문이다.
		// 즉 DTO는 데이터만 전달하는 게 아니라 화면 행동까지 일부 결정하는 힌트를 주기도 한다.
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class BookingCreateRequest {
		// BookingCreateRequest:
		// 프론트가 예약 생성 시 백엔드로 보내는 요청 DTO다.
		//
		// 프론트 입력 -> 이 DTO -> Service에서 Room/쿠폰/날짜 검증 -> Booking 엔티티 생성
		@NotNull
		private Long roomNo;
		private Long userCouponNo;
		@NotNull
		private LocalDateTime checkInDate;
		@NotNull
		private LocalDateTime checkOutDate;
		@NotNull
		@Positive
		private Long guestCount;
		private String requestMessage;
		// @NotNull, @Positive 같은 검증 애노테이션도 그냥 장식이 아니다.
		// 입력값이 애초에 말이 안 되면 service까지 내려가기 전에 걸러 주는 첫 방어선 역할을 한다.
		// 실무에서는 프론트 검증만 믿지 않고 이런 백엔드 검증도 같이 두는 습관이 중요하다.
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class BookingCreatedResponse {
		// BookingCreatedResponse:
		// 예약 생성 성공 후 프론트가 바로 사용할 결과 DTO다.
		// Booking 엔티티 저장 결과(savedBooking)에서 bookingNo, 상태, 금액 등을 꺼내 채운다.
		private Long bookingNo;
		private String bookingId;
		private String bookingStatus;
		private String bookingStatusLabel;
		private long totalPrice;
		private String amount;
		private LocalDateTime createdAt;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CouponResponse {
		// CouponResponse:
		// 쿠폰 화면 전체 응답
		private CouponSummary summary;
		private List<CouponItem> items;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CouponSummary {
		private long availableCount;
		private long expiringSoonCount;
		private long usedCount;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CouponItem {
		// CouponItem:
		// UserCoupon 엔티티와 Coupon 엔티티를 합쳐서 프론트 쿠폰 카드에 맞춘 데이터다.
		private Long id;
		private Long userCouponId;
		private String couponName;
		private String name;
		private String couponType;
		private long discountValue;
		private String discountLabel;
		private String status;
		private String statusLabel;
		private String expire;
		private String expiredAt;
		private String target;
		private String appliesTo;
		private boolean isUsable;
		private String issuedAt;
		// CouponItem은 UserCoupon 하나만 복사한 게 아니다.
		// 실제론 UserCoupon(사용자 보유 이력) + Coupon(원본 정책)에서 필요한 조각을 합친 화면용 DTO다.
		// 이런 설명을 자꾸 떠올려야 "DTO는 부분 조립 결과"라는 감각이 남는다.
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class MileageResponse {
		// MileageResponse:
		// 현재 마일리지 잔액 + 월간 요약 + 이력 목록을 함께 전달한다.
		private MileageSummary summary;
		private List<MileageItem> items;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class MileageSummary {
		private long balance;
		private long earnedThisMonth;
		private long usedThisMonth;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class MileageItem {
		private String label;
		private String amount;
		private String time;
		private String type;
		// amount를 long이 아니라 String으로 둔 이유는
		// 화면에서 바로 "1,000P" 같은 표시용 문자열로 쓰기 좋게 하려는 의도일 수 있다.
		// 이런 것도 DTO가 화면 친화적으로 변형된 결과라는 좋은 예다.
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class PaymentResponse {
		// PaymentResponse:
		// 결제 화면 전체 응답
		// PaymentSummary는 숫자 요약,
		// PaymentItem은 결제 내역 행/카드 하나라고 생각하면 된다.
		private PaymentSummary summary;
		private List<PaymentItem> items;
		// 결제 화면도 결국 "요약 + 목록" 구조라는 점이 여기서 그대로 보인다.
		// DTO를 보면 화면 구조가 거꾸로 읽힌다는 감각을 계속 가져가면 좋다.
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class PaymentSummary {
		private long paymentCount;
		private long paidAmountTotal;
		private long refundAmountTotal;
		private long paidCount;
		private long refundedCount;
		private String recentPaidAmount;
		private String recentRefundedAmount;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class PaymentItem {
		// PaymentItem:
		// Payment 엔티티를 그대로 보내는 대신,
		// 숙소명/객실명/상태 라벨/결제수단 라벨/표시용 문자열 금액까지 합쳐서 만든 DTO다.
		// 즉 프론트가 "추가 계산 없이 바로 표시"할 수 있게 설계된 응답이다.
		private String paymentId;
		private String bookingId;
		private String bookingNo;
		private String lodgingName;
		private String roomName;
		private long paymentAmount;
		private long refundAmount;
		private String amount;
		private String status;
		private String paymentStatus;
		private String paymentStatusLabel;
		private String paymentMethod;
		private String paymentMethodLabel;
		private String paidAt;
		private String detail;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class WishlistResponse {
		// WishlistResponse:
		// 위시리스트 화면은 현재 summary 없이 items만 내려주는 구조다.
		private List<WishlistItem> items;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class WishlistItem {
		// WishlistItem:
		// WishList 엔티티 자체는 user, lodging만 연결하지만,
		// 프론트 화면은 숙소 이름/메타 텍스트/상태 문자열이 필요하므로
		// Service에서 Lodging 정보를 읽어 이 DTO로 가공한다.
		private Long lodgingId;
		private String name;
		private String meta;
		private String price;
		private String status;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class InquiryResponse {
		// InquiryResponse:
		// 문의 목록 화면의 전체 응답 구조
		private InquirySummary summary;
		private List<InquiryItem> items;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class InquirySummary {
		private long openCount;
		private long answeredCount;
		private long closedCount;
	}

	@Getter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class InquiryItem {
		// InquiryItem:
		// 문의 엔티티 한 건을 화면용으로 바꾼 값이다.
		// 상태는 DB enum 그대로보다 OPEN/ANSWERED/CLOSED 같은 프론트 친화 값으로 바꿔 내려준다.
		private Long id;
		private String title;
		private String type;
		private String status;
		private String actor;
		private String lodging;
		private String bookingNo;
		private String updatedAt;
		private String preview;
	}

}
