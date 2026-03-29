package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Lodging;
import com.kh.trip.domain.enums.LodgingStatus;

public interface LodgingRepository extends JpaRepository<Lodging, Long> {
	// LodgingRepository:
	// 숙소 본체(Lodging)를 다루는 창구다.
	// 검색, 상세 조회, 호스트별 조회, 메인 목록 조회처럼 프론트 화면과 직접 연결되는 경우가 많다.
	//
	// 초보자가 여기서 자주 헷갈리는 포인트:
	// Repository 메서드 이름이 너무 길어 보여서 "이게 진짜 메서드 이름이라고?" 싶을 수 있다.
	// 그런데 JPA는 이 이름 자체를 보고 where 조건을 추론해 준다.
	// 처음엔 낯설지만, 규칙을 익히면 오히려 간단한 조회를 빨리 만들 수 있다.

	/**
	 * 지역으로 숙소 목록 조회
	 * 
	 * 예: region = "서울" → REGION 컬럼이 "서울"인 숙소 목록 반환
	 */
	// 입력값:
	// - region: 사용자가 선택한 지역
	// - status: ACTIVE 같은 숙소 상태
	//
	// 반환값:
	// - 조건에 맞는 Lodging 목록(List<Lodging>)
	List<Lodging> findByRegionAndStatus(String region, LodgingStatus status);
	// SQL 감각으로 보면
	// "where region = ? and status = ?" 조회와 거의 같은 느낌이다.

	/**
	 * 숙소명에 특정 키워드가 포함된 숙소 검색
	 * 
	 * Containing = SQL의 LIKE %키워드% 개념
	 * 
	 * 예: keyword = "호텔" → 숙소명에 "호텔"이 들어간 숙소 검색
	 */
	// 실무 포인트:
	// 검색 기능은 보통 "이름 LIKE 조건 + 상태 조건"이 같이 붙기 쉽다.
	// 상태 조건을 같이 안 보면 숨겨진 숙소까지 같이 나와서 운영 쪽에서 꽤 곤란해질 수 있다.
	List<Lodging> findByLodgingNameContainingAndStatus(String keyword, LodgingStatus status);
	// Containing은 SQL의 like %keyword% 느낌이라고 떠올리면 훨씬 덜 낯설다.

	/**
	 * 상태값으로 숙소 조회
	 * 
	 * 예: status = "ACTIVE" → 활성화된 숙소만 조회
	 */
	List<Lodging> findByStatus(LodgingStatus status);

	// host 객체 안의 userNo 기준으로 조회가 필요할 때 사용
	// findByHost_HostNo(...):
	// Lodging 엔티티 안의 host 객체를 타고 들어가 hostNo로 조회한다.
	// 이런 연관 경로 읽기는 JPA 메서드 이름 규칙의 핵심 감각 중 하나다.
	// "Host 테이블과 조인해서 hostNo 조건으로 찾는다"는 의미가 이름 안에 들어 있다고 보면 된다.
	List<Lodging> findByHost_HostNo(Long hostNo);
	// SQL로 비유하면 lodgings 테이블에서 host_no 조건으로 찾는 흐름인데,
	// JPA는 연관 객체 경로(host.hostNo)를 메서드 이름에 풀어서 적는다는 점이 다르다.

	@EntityGraph(attributePaths = "imageList")
	@Query("select l from Lodging l where l.lodgingNo = :lodgingNo")
	// selectOne():
	// 숙소 1건 상세를 읽을 때 이미지 목록도 같이 가져오려는 흐름이다.
	// @EntityGraph를 안 쓰면 나중에 imageList 접근 시 추가 쿼리가 많이 나갈 수 있다.
	//
	// Optional<Lodging>:
	// "있을 수도 있고 없을 수도 있는 숙소 1건"이라는 뜻이다.
	// 초보자는 null과 뭐가 다르지 싶을 수 있는데,
	// Optional은 "없을 수 있음"을 타입으로 더 분명하게 드러내려는 도구라고 생각하면 좋다.
	// SQL 감각으로 보면 "where lodging_no = ?"로 한 건 찾는 단순 조회지만,
	// JPA 쪽에서는 imageList를 같이 읽어오도록 힌트를 추가했다는 점이 더 중요하다.
	Optional<Lodging> selectOne(@Param("lodgingNo") Long lodgingNo);

	@Query("select l, li from Lodging l left join l.imageList li on li.sortOrder = 0 where l.status = LodgingStatus.ACTIVE")
	// selectList():
	// 숙소 본체와 대표 이미지 1장(sortOrder = 0)을 같이 읽어 메인/목록 화면에 쓰려는 쿼리다.
	// 반환값이 List<Object[]>인 이유는 Lodging과 LodgingImage를 한 줄에 같이 꺼내오기 때문이다.
	// 초보자는 Object[]가 낯설 수 있는데, "여러 종류를 한 번에 꺼냈을 때 임시로 담는 상자"라고 이해하면 된다.
	//
	// left join:
	// 이미지가 없는 숙소도 목록에서 빠지지 않게 하려는 선택이다.
	// join만 쓰면 이미지 없는 숙소가 통째로 빠질 수 있어서 목록 화면에서 의외의 누락이 생길 수 있다.
	// SQL을 배운 사람이라면 이 부분이 딱 감 올 거다.
	// "대표 이미지가 없는 숙소도 메인 목록에는 남겨 두고 싶다"는 요구사항 때문에 left join이 자연스럽게 붙는다.
	List<Object[]> selectList();
}
