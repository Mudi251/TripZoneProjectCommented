package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.UserCouponDTO;

public interface UserCouponService {
	// UserCouponService:
	// 실제 사용자 보유 쿠폰 발급과 조회를 다루는 계약서다.
	// 여기서 꼭 구분해야 할 게 하나 있다.
	// Coupon은 "쿠폰 원본 정책"에 가깝고,
	// UserCoupon은 "특정 사용자에게 실제로 발급된 쿠폰"에 가깝다.
	// 초보자 때 이 둘을 섞어 생각하면 service 흐름이 금방 흐려진다.

	// save(...)는 사용자에게 쿠폰을 실제 발급하는 메서드다.
	// 입력값 UserCouponDTO 안에는 보통 userNo, couponNo 같은 정보가 들어 있다.
	// 반환값 Long은 새로 만들어진 userCoupon 번호라고 보면 된다.
	// 화면 입장에서는 "발급 성공"처럼 보여도,
	// 실제 서비스 안에서는 중복 발급 가능 여부, 기간 확인, 상태 확인 같은 규칙이 붙기 쉽다.
	Long save(UserCouponDTO userCouponDTO);

	// findAll(...)은 특정 사용자가 가진 쿠폰 목록을 페이지 단위로 조회하는 메서드다.
	// 입력값:
	// - userNo: 누구의 보유 쿠폰을 볼지
	// - pageRequestDTO: 몇 페이지를 몇 개씩 볼지
	// 반환값:
	// - PageResponseDTO<UserCouponDTO>: 쿠폰 목록 + 페이지 정보
	//
	// 여기서도 DTO와 제네릭을 같이 읽는 연습이 중요하다.
	// "페이지 응답 상자 안에 UserCouponDTO 목록이 들어간다"
	// 정도로 읽히면 훨씬 덜 어렵다.
	PageResponseDTO<UserCouponDTO> findAll(Long userNo, PageRequestDTO pageRequestDTO);
}
