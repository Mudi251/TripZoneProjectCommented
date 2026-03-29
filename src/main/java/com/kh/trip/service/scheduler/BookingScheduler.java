package com.kh.trip.service.scheduler;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.enums.BookingStatus;
import com.kh.trip.repository.BookingRepository;
import com.kh.trip.service.BookingService;

import lombok.extern.slf4j.Slf4j;

// BookingScheduler:
// 사용자가 버튼을 누르지 않아도, 정해진 시간에 자동으로 예약 상태를 업데이트하는 백그라운드 작업이다.
// 이런 스케줄러는 초보자에게 낯설 수 있는데,
// "웹 요청 없이도 서버 안에서 자동으로 돌아가는 작업"이라고 생각하면 감이 좀 잡힌다.
@Component
@Slf4j
public class BookingScheduler {
	// @Component:
	// 이 클래스를 스프링이 관리하는 객체로 등록한다.
	// 스케줄러도 결국 스프링이 관리해 줘야 정해진 시간에 실행시킬 수 있다.
	//
	// @Slf4j:
	// 로그를 남기기 위한 logger 객체를 Lombok이 자동으로 준비해 준다.
	// 스케줄러는 화면에서 버튼 눌러 확인하는 기능이 아니기 때문에,
	// "지금 실제로 돌았는지"를 로그로 남기는 습관이 꽤 중요하다.

	@Autowired
	private BookingRepository repository;

	@Autowired
	BookingService service;

	@Scheduled(cron = "0 1 11 * * *")
	public void updateBookingStatus() {
		// @Scheduled(cron = "..."):
		// 지정한 시간 규칙에 맞춰 이 메서드를 자동 실행한다.
		// cron 표현식은 초보자가 많이 어려워하는데,
		// 여기서는 매일 11시 1분 0초에 실행된다고 보면 된다.
		// 스케줄러는 "사용자 요청 없이도 서버가 스스로 일한다"는 점에서
		// 일반 컨트롤러/서비스와 감각이 조금 다르다.
		// 처음엔 낯설 수 있는데, 배치나 운영 자동화의 시작점이라고 생각하면 좋다.
		log.info("자동 숙박 완료 스케줄러 실행");
		LocalDateTime today = LocalDateTime.now();
		// LocalDateTime.now():
		// 현재 서버 시각을 가져오는 메서드다.
		// 예약 완료/만료/기간 종료 같은 정책성 배치는 대개 "지금 시각"과 비교해서 움직인다.

		// 1. 대상 조회
		List<Long> targetIds = repository.findBookingNosToComplete(today, BookingStatus.CONFIRMED);
		// 여기서도 Repository가 곧바로 상태를 바꾸지 않고,
		// "대상 번호 목록만" 먼저 가져오는 게 포인트다.
		// 이렇게 하면 실제 상태 전환은 service.complete(...) 안의 공통 로직을 재사용할 수 있다.

		// 2. 루프를 돌며 서비스 로직 실행
		for (Long bookingNo : targetIds) {
			try {
				service.complete(bookingNo);
				// service.complete(...):
				// 스케줄러가 직접 상태를 바꾸지 않고, 서비스 로직을 재사용한다.
				// 이렇게 해야 수동 완료 처리와 자동 완료 처리가 같은 규칙을 타게 되어
				// 나중에 정책이 바뀌어도 한 군데만 고치면 될 가능성이 높아진다.
			} catch (Exception e) {
				// 특정 예약 처리 실패가 전체 스케줄러를 중단시키지 않도록 예외 처리
				// 이런 부분이 실무에서 진짜 중요하다.
				// 대상 100건 중 1건이 실패했다고 나머지 99건까지 전부 멈춰버리면 운영이 꽤 불편해진다.
				log.info("예약 번호 " + bookingNo + " 처리 중 오류: " + e.getMessage());
			}
		}
	}

}
