package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Event;
import com.kh.trip.domain.enums.EventStatus;

public interface EventRepository extends JpaRepository<Event, Long> {
	// EventRepository:
	// 이벤트 데이터를 읽고 쓰는 창구다.
	// 이벤트는 soft delete나 상태 기반 노출 제어가 자주 붙는 편이라 status 조건이 중요하다.
	//
	// 이벤트는 단순 게시글처럼 보여도,
	// 기간, 노출 상태, 쿠폰 연결, 썸네일 같은 운영 포인트가 많아서
	// 상태 조건을 습관적으로 같이 보는 편이 안전하다.

	@Query("select e from Event e where e.status != :status")
	// findAll(Pageable, status):
	// 기본 findAll()이 아니라 특정 상태는 빼고 읽고 싶어서 커스텀 쿼리를 쓴 예제다.
	// 예를 들면 DELETE 상태 이벤트를 목록에서 빼고 보여줄 때 유용하다.
	// 관리자 목록 화면처럼 "많이 읽고, 페이지도 나눠야 하는" 곳과 잘 연결된다.
	Page<Event> findAll(Pageable pageable, @Param("status") EventStatus status);
	
	// existsByTitle(...):
	// 제목 중복 여부를 빠르게 확인한다.
	// 이벤트 등록/수정 화면에서 검증 포인트로 자주 쓰일 수 있다.
	// 물론 실무에선 제목만으로 완전한 중복 판정을 하면 부족할 수도 있지만,
	// 최소한 운영 실수 방지용 1차 안전장치로는 꽤 유용하다.
	boolean existsByTitle(String title);

}
