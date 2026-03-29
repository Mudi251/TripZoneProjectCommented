package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Inquiry;
import com.kh.trip.domain.enums.InquiryStatus;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
	// InquiryRepository:
	// 문의 데이터를 읽고 쓰는 창구다.
	// InquiryStatus와 userNo를 함께 조건으로 많이 쓰는 편이다.
	//
	// 문의 기능은 단순 게시글처럼 보여도,
	// "내 문의만 보기", "삭제 상태 숨기기", "최신순 정렬" 같은 운영 규칙이 같이 붙기 쉽다.
	// 그래서 repository 단계에서 조건을 꽤 자주 세밀하게 나누게 된다.

	@Query("select i from Inquiry i WHERE i.user.userNo = :userNo and i.status != :status")
	// findByUserId():
	// 특정 사용자의 문의를 가져오되, 특정 상태값은 제외하는 조회다.
	// 여기서는 보통 DELETE 상태를 빼고 읽게 된다.
	//
	// Pageable:
	// 페이지 번호, 크기, 정렬 정보를 담는 상자다.
	// 문의 목록처럼 "여러 건을 나눠서 보기" 기능과 자주 붙는다.
	// SQL 감각으로 보면
	// "where user_no = ? and status <> ?" 조건을 건 뒤 페이지로 나눠 읽는 흐름과 비슷하다.
	Page<Inquiry> findByUserId(@Param("userNo")Long userNo, Pageable pageable,@Param("status") InquiryStatus status);

	// 삭제 상태를 제외한 문의만 사용자 마이페이지 최신순 목록으로 보여준다.
	@Query("select i from Inquiry i where i.user.userNo = :userNo and i.status <> com.kh.trip.domain.enums.InquiryStatus.DELETE order by i.updDate desc")
	// JPQL 안에서 enum 상수를 직접 풀패키지명으로 적는 방식도 있다는 걸 여기서 볼 수 있다.
	// 마이페이지 문의내역은 보통 최근 수정/최근 처리된 순으로 보는 게 자연스러워서 updDate desc가 붙는다.
	// SQL로 생각하면 "삭제 상태가 아닌 문의를 최신 수정일 순으로 정렬해서 가져온다"는 쿼리다.
	// 이렇게 JPQL을 SQL 말로 다시 한번 번역해 보는 습관이 길어지는 쿼리를 읽을 때 꽤 도움이 된다.
	List<Inquiry> findMypageInquiries(@Param("userNo") Long userNo);
}
