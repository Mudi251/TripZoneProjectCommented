package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.UserRefreshToken;

public interface UserRefreshTokenRepository extends JpaRepository<UserRefreshToken, Long> {
	// UserRefreshTokenRepository:
	// refresh token을 DB에 저장/조회하는 창구다.
	// JWT를 완전 무상태(stateless)로만 쓰지 않고, 재발급과 로그아웃 통제를 위해 저장하는 구조를 보여준다.

	// refresh token 문자열로 토큰 정보를 조회한다.
	// Optional<UserRefreshToken>:
	// 있을 수도 있고 없을 수도 있는 조회 결과를 표현하는 자바 타입이다.
	// null을 바로 다루는 것보다 "없을 수도 있음"을 더 명확하게 보여주려고 자주 쓴다.
	Optional<UserRefreshToken> findByTokenValue(String tokenValue);

	// 특정 회원의 refresh token 목록을 조회한다.
	List<UserRefreshToken> findByUserNo(Long userNo);

	// 특정 회원이 가진 특정 refresh token을 조회한다.
	// 메서드 이름 findByUserNoAndTokenValue 는 JPA 규칙 기반 조회 메서드다.
	// "WHERE userNo = ? AND tokenValue = ?" 같은 조건을 이름만으로 만들어 준다고 생각하면 된다.
	// 이런 메서드는 "이 토큰이 정말 이 회원 것이 맞는가?"를 다시 확인할 때 유용하다.
	Optional<UserRefreshToken> findByUserNoAndTokenValue(Long userNo, String tokenValue);

}
