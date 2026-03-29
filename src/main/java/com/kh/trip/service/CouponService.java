package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.util.List;

import com.kh.trip.dto.CouponDTO;

public interface CouponService {

	// save(...)는 새 쿠폰 정책을 만드는 메서드다.
	// 입력값 CouponDTO 안에는 할인 방식, 할인값, 시작일, 종료일 같은 정책 정보가 들어간다.
	// 반환값 Long은 새 쿠폰 번호다.
	// 초보자 때는 쿠폰도 "그냥 데이터 저장"처럼 보일 수 있는데,
	// 실제론 기간/상태/중복 정책이 붙어서 생각보다 규칙이 많다.
	Long save(CouponDTO couponDTO);

	// findAll()은 전체 쿠폰 정책 목록을 조회한다.
	// 반환값이 List<CouponDTO>라는 건 쿠폰이 여러 건이라는 뜻이다.
	// 운영 화면에서 쿠폰 전체를 관리할 때 이런 메서드가 자주 필요하다.
	List<CouponDTO> findAll();

	// update(...)는 기존 쿠폰 정책을 수정한다.
	// 입력값은 CouponDTO 하나지만,
	// 그 안에는 "어느 쿠폰을 바꿀지"를 식별하는 번호와 "무엇을 어떻게 바꿀지"가 같이 들어 있어야 한다.
	// 실무에서는 수정 기능이 단순해 보여도 상태 전환/기간 변경 때문에 꽤 민감해질 수 있다.
	void update(CouponDTO couponDTO);

	// delete(...)는 쿠폰 정책을 삭제하거나 비활성화하는 역할을 맡는다.
	// 실제 구현이 물리 삭제인지 상태 변경인지는 구현체를 같이 봐야 정확히 보인다.
	// 쿠폰은 이미 사용자 발급본(UserCoupon)과 연결될 수 있어서
	// 실무에선 진짜 삭제보다 상태 변경 쪽이 더 안전할 때도 많다.
	void delete(Long couponNo);
	
}
