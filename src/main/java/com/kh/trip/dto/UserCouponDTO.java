package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;

import com.kh.trip.domain.enums.CouponStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCouponDTO {
	// UserCouponDTO:
	// "사용자에게 발급된 쿠폰 한 장"을 화면/API 용도로 표현하는 DTO다.
	//
	// 여기서 꼭 기억하면 좋은 감각:
	// CouponDTO는 쿠폰 정책 원본에 더 가깝고,
	// UserCouponDTO는 "그 정책 쿠폰이 실제로 어떤 사용자에게 지급된 결과물"에 가깝다.
	// 실무에서는 이 둘을 분리해야 사용일시, 발급일시, 상태 같은 개인화 정보를 깔끔하게 다룰 수 있다.
	//
	// 이런 DTO가 있으면 마이페이지 "내 쿠폰" 화면에서
	// 원본 정책과 내 발급 상태를 한 번에 보여주기 좋아진다.

	private Long userCouponNo; // 발급된 사용자 쿠폰 번호
	private Long userNo; // 쿠폰을 가진 사용자 번호
	private Long couponNo; // 원본 쿠폰 정책 번호
	// couponDTO:
	// 원본 쿠폰 정책 정보까지 같이 담기 위한 중첩 DTO다.
	// 사용자 입장에서는 "내 쿠폰 한 장"을 볼 때 할인명, 할인값, 기간도 같이 봐야 하므로 이런 구조가 유용하다.
	private CouponDTO couponDTO;
	private LocalDateTime issuedAt; // 발급 시각
	private LocalDateTime usedAt; // 사용 시각
	private CouponStatus status; // 현재 상태

}
