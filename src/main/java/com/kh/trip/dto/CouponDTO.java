package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;

import com.kh.trip.domain.enums.CouponStatus;
import com.kh.trip.domain.enums.DiscountType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponDTO {
	// CouponDTO:
	// 쿠폰 정책을 프론트와 주고받을 때 쓰는 DTO다.
	//
	// Coupon 엔티티와 많이 닮아 보이지만,
	// 화면에서는 "누가 발급했는지", "언제부터 언제까지인지", "활성 상태가 어떤지"를
	// 입력 폼이나 목록에 맞게 다뤄야 해서 DTO가 더 읽기 편한 경우가 많다.
	//
	// 특히 adminUser 같은 필드는
	// 엔티티의 User 전체를 보내는 대신, 화면에 필요한 식별값만 잘라 보낸다는 감각으로 읽으면 된다.
	//
	// 이 DTO를 읽을 때 추천하는 질문:
	// - 이건 원본 쿠폰 정책인가, 사용자 발급본인가?
	// - 지금 화면은 쿠폰 "정책 관리" 화면인가, "내 쿠폰" 화면인가?
	// 이 구분이 잡히면 CouponDTO와 UserCouponDTO를 덜 헷갈리게 된다.

	// couponNo:
	// 쿠폰 정책 번호
	private Long couponNo;
	// adminUser:
	// 이 쿠폰 정책을 등록/관리한 관리자 사용자 번호
	private Long adminUser;
	// couponName:
	// 화면에서 보여줄 쿠폰 이름
	private String couponName;
	// discountType:
	// 정액 할인인지, 정률 할인인지 같은 할인 방식
	private DiscountType discountType;
	// discountValue:
	// 할인 수치. 정액이면 금액, 정률이면 퍼센트처럼 해석될 수 있다.
	private Long discountValue;
	// startDate:
	// 사용 가능 시작 시각
	private LocalDateTime startDate;
	// endDate:
	// 사용 가능 종료 시각
	private LocalDateTime endDate;
	// status:
	// ACTIVE, USED, EXPIRED 같은 상태값
	private CouponStatus status;
	// regDate:
	// 등록 시각
	private LocalDateTime regDate;
	// updDate:
	// 마지막 수정 시각
	private LocalDateTime updDate;
	//
	// 이 DTO를 볼 때 기억하면 좋은 점:
	// "쿠폰 하나"도 실제로는 이름, 할인방식, 할인값, 시작/종료일, 상태가 다 맞아야 의미가 완성된다.
	// 그래서 화면도 보통 이 필드들을 한 세트로 묶어 다루게 된다.
}
