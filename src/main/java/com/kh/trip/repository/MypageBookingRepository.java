package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Booking;
import com.kh.trip.domain.enums.BookingStatus;

public interface MypageBookingRepository extends JpaRepository<Booking, Long> {
	// MypageBookingRepository:
	// 이름은 마이페이지지만, 실제로는 예약 생성 시 필요한 "겹침 체크" 같은
	// 특수 조회를 분리해 둔 리포지토리라고 보면 된다.
	//
	// 주 사용처:
	// - MypageServiceImpl.createBooking()

	// 날짜가 겹치는 활성 예약 수를 세서 예약 가능 여부를 판단한다.
	// 겹침 판정 공식:
	// 기존 체크인 < 새 체크아웃 AND 기존 체크아웃 > 새 체크인
	@Query("""
			select count(b)
			from Booking b
			where b.room.roomNo = :roomNo
			  and b.status in :statuses
			  and b.checkInDate < :checkOutDate
			  and b.checkOutDate > :checkInDate
			""")
	// countOverlappingBookings():
	// 새 예약 요청 날짜와 기존 예약 날짜가 겹치는 개수를 센다.
	//
	// 매개변수:
	// roomNo        -> 어떤 객실인지
	// checkInDate   -> 새 예약의 체크인
	// checkOutDate  -> 새 예약의 체크아웃
	// statuses      -> 아직 방을 점유 중인 상태 목록(PENDING, CONFIRMED 등)
	//
	// 반환값:
	// long 개수
	// 이 개수를 room.getRoomCount()와 비교해서 예약 가능 여부를 판단한다.
	// 이런 count 쿼리는 "목록을 다 가져오지 않고 숫자만 필요한 경우"의 좋은 예시다.
	// SQL 감각으로 보면
	// "where room_no = ? and status in (...) and 날짜 겹침 조건"으로 count(*) 하는 조회와 비슷하다.
	// 날짜 겹침 조건은 예약 기능에서 정말 자주 보이는 공식이라 꼭 익숙해지는 게 좋다.
	long countOverlappingBookings(@Param("roomNo") Long roomNo, @Param("checkInDate") LocalDateTime checkInDate,
			@Param("checkOutDate") LocalDateTime checkOutDate, @Param("statuses") List<BookingStatus> statuses);
}
