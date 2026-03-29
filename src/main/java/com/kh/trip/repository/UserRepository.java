package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kh.trip.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {
	// UserRepository:
	// User 엔티티를 조회/저장하는 DB 창구다.
	//
	// 주 사용처:
	// - AuthServiceImpl: 이메일 중복 검사, 회원가입 저장
	// - UserServiceImpl: 회원 조회/수정/탈퇴/복구/관리자 목록 검색
	// - CustomUserDetailsService: 로그인 사용자 재조회

	// findByEmail(...):
	// 로그인, 회원가입 중복 검사, 사용자 식별에서 자주 쓰는 조회다.
	// 이메일은 서비스에서 사실상 로그인 키 역할을 하는 경우가 많다.
	Optional<User> findByEmail(String email);

	// existsByEmail(...):
	// 존재 여부만 빠르게 알고 싶을 때 쓰는 메서드다.
	// "이미 가입된 이메일인가?" 같은 질문에 잘 맞는다.
	boolean existsByEmail(String email);

	// 활성/비활성 계정 조회
	// enabled가 문자열인 이유가 처음엔 어색할 수 있는데, 예전 시스템/팀 규칙 때문에 0/1로 다루는 경우도 꽤 있다.
	List<User> findByEnabled(String enabled);

	// 관리자 회원 목록 조회 (type: name | email | all, enabled: 0 | 1 | all)
	@Query("""
			select u
			from User u
			where (
			:enabled = 'all' or u.enabled = :enabled
			)
			and(
			    :keyword = '' or
			    (:type = 'name' and lower(u.userName) like lower(concat('%', :keyword, '%'))) or
			    (:type = 'email' and lower(u.email) like lower(concat('%', :keyword, '%'))) or
			    (:type = 'all' and (
			        lower(u.userName) like lower(concat('%', :keyword, '%')) or
			        lower(u.email) like lower(concat('%', :keyword, '%'))
			    ))
			)
			""")
	// searchUsers():
	// 관리자 회원 검색 전용 커스텀 조회다.
	//
	// 매개변수 의미:
	// type    -> name / email / all
	// keyword -> 검색어
	// enabled -> 활성(1) / 탈퇴(0) / 전체(all)
	// pageable -> 페이지 번호, 크기, 정렬
	//
	// 반환값:
	// Page<User>
	// 즉 User 엔티티 목록 + 전체 개수 + 페이지 정보가 함께 들어간다.
	// 이런 커스텀 @Query는 메서드 이름만으로 표현하기 너무 복잡할 때 자주 쓴다.
	Page<User> searchUsers(
			@Param("type") String type, 
			@Param("keyword") String keyword,
			@Param("enabled") String enabled, Pageable pageable);
}
