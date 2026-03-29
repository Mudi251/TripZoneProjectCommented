package com.kh.trip.service.scheduler;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.enums.CouponStatus;
import com.kh.trip.repository.CouponRepository;

// CouponScheduler:
// 쿠폰 만료 상태를 자동 갱신하는 백그라운드 작업이다.
// 사용자가 직접 쿠폰 화면에 들어오지 않아도, 서버가 스스로 날짜를 보고 상태를 바꿔 주는 구조라고 보면 된다.
@Component
public class CouponScheduler {
	@Autowired
	private CouponRepository couponRepository;
	
	@Scheduled(cron = "0 0 0 * * *")
	@Transactional
	public void updateCouponStatus() {
		// 매일 자정에 실행해 오늘 기준으로 만료된 쿠폰을 EXPIRED로 바꾼다.
		// 이런 자동 처리가 없으면 "기간은 지났는데 상태는 ACTIVE로 남아 있는" 데이터가 쌓이기 쉽다.
		// 쿠폰도 사람이 매번 화면 들어가서 수동으로 만료시킬 수는 없기 때문에
		// 이런 스케줄러가 운영 품질을 꽤 많이 좌우한다.
		// 눈에 안 띄는 코드지만 서비스 운영에선 생각보다 중요한 축이다.
		LocalDateTime today = LocalDateTime.now();
		// now()는 자바가 제공하는 현재 시각 메서드다.
		// 입력값은 없고, 반환값은 지금 시각(LocalDateTime)이다.
		// 이런 메서드도 "누가 제공하고 무엇을 돌려주는지" 감각으로 읽는 연습을 계속 해두면 좋다.
		couponRepository.updateStatusForEndDate(today,CouponStatus.EXPIRED, CouponStatus.ACTIVE);
		// 이 메서드는
		// "오늘 기준으로 만료일이 지난 ACTIVE 쿠폰을 EXPIRED로 바꿔라"
		// 정도로 읽으면 된다.
		// 실무에서는 이런 상태 일괄 갱신 작업이 꽤 자주 필요하다.
	}
}
