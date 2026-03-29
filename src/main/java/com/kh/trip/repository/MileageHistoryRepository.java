package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.MileageHistory;
import com.kh.trip.domain.enums.MileageChangeType;
import com.kh.trip.domain.enums.MileageStatus;

public interface MileageHistoryRepository extends JpaRepository<MileageHistory, Long> {
	// MileageHistoryRepository:
	// 마일리지 증감 이력을 다루는 창구다.
	// User의 현재 총 마일리지만 보는 것보다, "왜 늘었고 왜 줄었는지"를 추적할 수 있게 해 주는 핵심 테이블이다.
	//
	// 실무에서는 총합만 맞는다고 끝이 아니다.
	// 고객센터 문의나 환불 이슈가 생기면
	// "언제, 왜, 얼마가 바뀌었는지" 이력까지 보여줄 수 있어야 한다.

	// 특정 결제와 연결된 마일리지 이력 조회.
	// 결제 취소 시 적립된 마일리지를 되돌릴 때 자주 쓴다.
	List<MileageHistory> findByPayment_PaymentNo(Long paymentNo);

	@Query("""
			select mh
			from MileageHistory mh
			left join fetch mh.booking
			left join fetch mh.payment
			where mh.user.userNo = :userNo
			order by mh.regDate desc
			""")
	// findMypageMileage():
	// 마이페이지 마일리지 목록 전용 조회다.
	// booking, payment를 fetch join처럼 같이 읽어두는 이유는 화면에서 "이 적립/차감이 어떤 예약/결제와 연결됐는지"를 같이 보여주기 위해서다.
	//
	// @Param("userNo"):
	// JPQL 안의 :userNo 자리에 실제 메서드 인자를 연결해 주는 표시다.
	// 처음엔 사소해 보여도, 이름이 안 맞으면 조회가 바로 깨져서 꽤 자주 헷갈린다.
	List<MileageHistory> findMypageMileage(@Param("userNo") Long userNo);

	// existsBy...:
	// 특정 결제에 대해 특정 종류(changeType)와 특정 상태(status)의 이력이 이미 있는지 검사한다.
	// 중복 적립 방지처럼 "있냐 없냐"만 빠르게 확인할 때 잘 맞는다.
	// 이런 boolean 조회는 서비스에서 if 조건으로 정책 분기할 때 아주 자주 쓰인다.
	boolean existsByPayment_PaymentNoAndChangeTypeAndStatus(Long paymentNo, MileageChangeType changeType,
			MileageStatus status);
}
