package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.UserRole;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
	// UserRoleRepository:
	// 회원이 어떤 권한(role)을 갖고 있는지 읽는 창구다.
	// USER, ADMIN 같은 역할 분기를 어디서 확인하는지 궁금할 때 같이 보면 좋다.

	// 특정 회원이 보유한 권한 목록을 조회한다.
	// 한 사용자가 여러 권한을 가질 수 있다는 구조를 여기서 볼 수 있다.
	// 예를 들어 ROLE_USER, ROLE_ADMIN을 동시에 가질 수도 있다는 뜻이다.
	List<UserRole> findByUserNo(Long userNo);

	// 특정 회원이 해당 권한을 이미 가지고 있는지 확인한다.
	// 권한 중복 부여 방지나 조건 분기에서 자주 쓴다.
	// boolean 반환값이라서 "있다/없다"를 빠르게 확인할 때 유용하다.
	// 실무에서는 이런 existsBy... 패턴을 꽤 자주 쓴다.
	boolean existsByUserNoAndRoleCode(Long userNo, String roleCode);
}
