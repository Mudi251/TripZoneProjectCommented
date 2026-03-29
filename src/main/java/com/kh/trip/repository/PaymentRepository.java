package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Payment;
import com.kh.trip.domain.enums.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
	// PaymentRepository:
	// Payment 엔티티를 DB에서 읽고 쓰는 창구다.
	// 서비스 입장에선 "결제 테이블 담당자" 같은 느낌으로 보면 이해가 쉽다.
	// 결제 화면, 환불 처리, 예약별 최신 결제 찾기 같은 기능이 이 리포지토리를 사용한다.

	// findFirstByBooking_BookingNoOrderByPaymentNoDesc():
	// 메서드 이름만 보고도 무슨 쿼리인지 해석하는 연습이 중요하다.
	// - findFirstBy -> 조건에 맞는 것 중 첫 번째 1건
	// - Booking_BookingNo -> Payment가 들고 있는 booking 객체의 bookingNo 기준
	// - OrderByPaymentNoDesc -> paymentNo 내림차순 정렬 후 첫 건
	//
	// 쉽게 말하면 "이 예약의 가장 최근 결제 1건"을 찾는 메서드다.
	Optional<Payment> findFirstByBooking_BookingNoOrderByPaymentNoDesc(Long bookingNo);

	// 특정 예약의 결제 목록을 최신 결제 번호 순으로 페이지 조회한다.
	// Pageable은 스프링이 제공하는 "몇 페이지, 몇 개씩, 어떤 정렬" 상자라고 생각하면 편하다.
	Page<Payment> findByBooking_BookingNoOrderByPaymentNoDesc(Long bookingNo, Pageable pageable);

	// @EntityGraph:
	// JPA가 연관 엔티티를 나중에 하나씩 추가 조회하지 않도록,
	// 자주 함께 쓰는 연관 객체를 미리 같이 읽어오게 돕는 장치다.
	// 이걸 잘 모른 채 넘어가면 나중에 N+1 문제에서 많이 헤매게 된다.
	//
	// 여기서는 결제 화면에서 booking/room/lodging 정보를 같이 써야 하므로 연관 객체를 묶어 읽는다.
	@EntityGraph(attributePaths = { "booking", "booking.room", "booking.room.lodging" })
	@Query("select p from Payment p where p.booking.user.userNo = :userNo order by p.regDate desc")
	// findMypagePayments():
	// 마이페이지 결제 목록 전용 조회
	// Payment -> Booking -> Room -> Lodging 까지 한 번에 읽어야
	// 숙소명, 객실명, 결제 정보가 화면에서 자연스럽게 나온다.
	// SQL 느낌으로 읽으면 payment를 기준으로 booking, room, lodging을 계속 따라 올라가는 join 조회다.
	// 마이페이지 카드 한 장을 만들 때 실제론 여러 테이블 정보가 같이 필요하다는 걸 잘 보여주는 예시다.
	List<Payment> findMypagePayments(@Param("userNo") Long userNo);

	// existsBy...In(...):
	// "존재 여부"만 궁금할 때는 boolean으로 바로 확인하는 메서드를 두는 게 효율적이다.
	// 목록 전체를 다 가져와서 size로 확인하는 것보다 의도가 더 분명하고, 보통 더 낫다.
	// SQL 감각으로 보면
	// "해당 booking_no이고, payment_status가 이 목록 안에 드는 행이 존재하는가?"
	// 를 물어보는 exists 성격의 조회라고 이해하면 된다.
	boolean existsByBooking_BookingNoAndPaymentStatusIn(Long bookingNo, List<PaymentStatus> statuses);
}
