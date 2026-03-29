package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;

import com.kh.trip.domain.enums.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDTO {
	// BookingDTO:
	// 예약 데이터를 화면/API 용도로 옮길 때 쓰는 DTO다.
	//
	// 초보자가 꼭 잡아야 하는 감각:
	// 이 클래스는 Booking 엔티티 자체가 아니다.
	// 필요에 따라 "예약 생성 요청용"으로도 쓰이고,
	// "예약 목록 응답용"으로도 쓰일 수 있다.
	//
	// 그래서 lodgingName, roomName 같은 필드가 보이면
	// "아, 이건 Booking 테이블 컬럼이라기보다 화면 표시 편의를 위해 추가된 값이구나"
	// 하고 읽는 습관이 중요하다.
	//
	// 실무에서는 예약 DTO 하나가 생각보다 많은 걸 품는다.
	// 왜냐하면 사용자는 "예약 번호"만 보고 싶어 하는 게 아니라
	// 숙소명, 객실명, 날짜, 인원, 가격, 상태까지 한 번에 보고 싶어하기 때문이다.
	// 그래서 예약 화면은 종종 Booking + Room + Lodging + Coupon 결과가 한데 모인 DTO가 된다.

	// bookingNo:
	// 예약 식별 번호
	private Long bookingNo;
	// userNo:
	// 예약한 사용자 번호
	private Long userNo;
	// roomNo:
	// 예약한 객실 번호
	private Long roomNo;
	// userCouponNo:
	// 적용한 사용자 쿠폰 번호. 쿠폰을 안 썼다면 null일 수 있다.
	private Long userCouponNo;
	// checkInDate:
	// 체크인 일시
	private LocalDateTime checkInDate;
	// checkOutDate:
	// 체크아웃 일시
	private LocalDateTime checkOutDate;
	// guestCount:
	// 예약 인원 수
	private Long guestCount;
	// pricePerNight:
	// 1박 기준 가격
	private Long pricePerNight;
	// discountAmount:
	// 쿠폰 등으로 할인된 금액
	private Long discountAmount;
	// totalPrice:
	// 최종 결제 대상 금액
	private Long totalPrice;
	// status:
	// 예약 상태
	private BookingStatus status;
	// requestMessage:
	// 사용자가 예약 시 남긴 요청사항
	private String requestMessage;
	// regDate:
	// 예약 등록 시각
	private LocalDateTime regDate;
	// lodgingName, roomName:
	// 예약 카드 화면에서 바로 보여주기 위한 표시용 값이다.
	// 보통 Booking -> Room -> Lodging 연관관계를 따라 서비스가 꺼내서 DTO에 넣는다.
	private String lodgingName;
	private String roomName;
}
