package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Booking;
import com.kh.trip.domain.Lodging;
import com.kh.trip.domain.enums.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {
	// BookingRepository:
	// Booking 엔티티를 DB에서 읽고 쓰는 창구다.
	//
	// 주로 누가 쓰는가?
	// - MypageServiceImpl: 마이페이지 예약 목록/홈 요약
	// - 리뷰 검증 로직: 예약 상세 확인
	// - 스케줄러/상태 업데이트: 체크아웃 지난 예약 완료 처리

	@Query("select b from Booking b where b.user.userNo = :userNo")
	// findByUserId():
	// 특정 회원의 예약을 페이지 단위로 조회한다.
	// 매개변수 userNo는 User 엔티티의 기본키,
	// pageable은 몇 페이지/몇 개씩 가져올지에 대한 스프링 표준 타입이다.
	// @Param("userNo")는 JPQL 안의 :userNo와 자바 메서드 파라미터를 연결해 주는 표시다.
	// SQL 감각으로 보면 대충
	// "select * from bookings where user_no = ?" 와 비슷하다고 생각하면 된다.
	// 차이는 JPQL은 테이블/컬럼 이름 대신 엔티티와 필드 이름으로 쓴다는 점이다.
	Page<Booking> findByUserId(@Param("userNo") Long userNo, Pageable pageable);

	// 마이페이지 예약 목록은 room -> lodging까지 자주 접근하므로 연관 객체를 함께 읽는다.
	// 화면에서 숙소명, 객실명, 이미지까지 바로 쓸 예정이면 이런 최적화가 생각보다 중요하다.
	@EntityGraph(attributePaths = { "room", "room.lodging", "room.lodging.imageList" })
	@Query("select b from Booking b where b.user.userNo = :userNo order by b.regDate desc")
	// findMypageBookings():
	// 마이페이지 예약 화면 전용 조회다.
	// Booking만 가져오면 나중에 room, lodging에 접근할 때 쿼리가 추가로 많이 발생할 수 있어서
	// EntityGraph로 연관 객체를 함께 읽는다.
	// SQL로 비유하면 bookings를 기준으로 rooms, lodgings, lodging_images 쪽을 나중에 계속 조인해서 읽을 일을
	// 한 번에 당겨오는 감각에 가깝다.
	// 처음엔 @EntityGraph가 낯설 수 있는데, "나중에 또 읽을 연관 데이터까지 미리 챙겨오자"라고 생각하면 좀 덜 어렵다.
	List<Booking> findMypageBookings(@Param("userNo") Long userNo);

	@Query("select b from Booking b join b.room r where r.lodging.host.hostNo = :hostNo")
	// findByHostNo():
	// 판매자(호스트) 기준으로 자기 숙소에 들어온 예약을 조회한다.
	// 이 쿼리를 SQL 감각으로 읽으면
	// "bookings -> rooms -> lodgings -> host" 쪽으로 따라 올라가서
	// host_no가 같은 예약만 고르는 흐름이라고 보면 된다.
	// join이 길어질수록 "지금 어디서 출발해서 어디까지 따라갔나?"를 중간중간 되짚는 습관이 중요하다.
	Page<Booking> findByHostNo(@Param("hostNo") Long hostNo, Pageable pageable);

	@Query("select r.lodging from Booking b join b.room r where b.user.userNo = :userNo")
	// findLodigByUserId():
	// 특정 회원이 예약했던 숙소 목록을 Lodging 기준으로 얻고 싶을 때 사용한다.
	// "예약 목록"이 아니라 "예약했던 숙소 목록"이라는 점이 포인트다.
	// SQL로 보면 bookings에서 시작해서 rooms를 거쳐 lodgings를 뽑아내는 join 조회다.
	// 즉 select 대상이 Booking이 아니라 Lodging이라는 점이 핵심이다.
	// 이런 쿼리는 "출발 엔티티"와 "최종적으로 꺼내는 엔티티"가 다를 수 있다는 좋은 예시다.
	List<Lodging> findLodigByUserId(@Param("userNo") Long userNo);

	/**
	 * 리뷰 작성 검증용 상세 조회 bookingNo로 예약 1건을 조회하면서 user, room 정보도 같이 가져온다 이유: 1. 로그인한
	 * 사용자의 예약인지 확인 2. 이 예약이 현재 숙소에 대한 예약인지 확인
	 */
	@Query("select b from Booking b join fetch b.user u join fetch b.room r join fetch r.lodging where b.bookingNo = :bookingNo")
	// findDetailByBookingNo():
	// 예약 1건을 가져오면서 user, room, lodging까지 즉시 같이 읽는다.
	// 리뷰 작성 자격 검증처럼 "이 예약이 누구 것이고 어떤 숙소 것인가?"를 바로 봐야 할 때 유용하다.
	// join fetch는 "조인도 하고, 실제 엔티티도 같이 채워 넣어라"라는 의미라고 생각하면 이해가 쉽다.
	// SQL 감각으로 보면 join을 써서 한 번에 연결 데이터를 읽는 건 비슷한데,
	// fetch join은 JPA한테 "조건용으로만 조인하지 말고 엔티티 객체도 바로 채워 둬"라고 부탁하는 느낌이다.
	// 이 차이를 모르면 왜 같은 join인데 어떤 건 쿼리가 또 나가고 어떤 건 안 나가는지 헷갈리기 쉽다.
	Optional<Booking> findDetailByBookingNo(@Param("bookingNo") Long bookingNo);

	@Query("select b.bookingNo from Booking b where b.checkOutDate <= :today and b.status = :status")
	// findBookingNosToComplete():
	// 체크아웃 날짜가 지난 예약 번호들을 찾아서
	// 배치/스케줄러가 예약 완료 상태로 바꾸는 데 사용할 수 있다.
	// 반환값이 List<Long>인 이유는 Booking 전체 엔티티가 아니라 예약 번호만 필요하기 때문이다.
	// 이런 식으로 "정말 필요한 컬럼만 뽑는 조회"는 실무에서 꽤 중요하다.
	// 전체 엔티티를 다 읽을 필요가 없는데도 무조건 크게 가져오면 성능도, 가독성도 둘 다 손해 보기 쉽다.
	List<Long> findBookingNosToComplete(@Param("today") LocalDateTime today, @Param("status") BookingStatus status);

}
