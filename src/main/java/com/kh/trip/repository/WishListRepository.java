package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.Lodging;
import com.kh.trip.domain.User;
import com.kh.trip.domain.WishList;


public interface WishListRepository extends JpaRepository<WishList, Long> {
	// WishListRepository:
	// 위시리스트(찜) 데이터를 다룬다.
	// 핵심 관계는 User <-> Lodging 를 WishList 엔티티로 연결하는 구조다.

	// findByUserAndLodging():
	// 특정 사용자가 특정 숙소를 이미 찜했는지 확인할 때 사용한다.
	// 예: 중복 찜 방지, 찜 취소 토글 기능
	// Optional<WishList> 반환:
	// 있을 수도 있고 없을 수도 있는 결과를 감싸는 상자다.
	// "찜이 있으면 삭제하고, 없으면 새로 만든다" 같은 toggle 로직에서 아주 잘 어울린다.
	Optional<WishList> findByUserAndLodging(User user, Lodging lodging);

	@Query("select w from WishList w where w.user.userNo = :userNo")
	// findByUserId():
	// 특정 사용자의 위시리스트를 페이지 형태로 조회한다.
	// 마이페이지에서는 Pageable.unpaged()로 전체를 가져온 뒤
	// Service에서 정렬/DTO 가공을 추가로 할 수 있다.
	Page<WishList> findByUserId(@Param("userNo") Long userNo, Pageable pageable);
	
}
