package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.UserAuthProvider;

public interface UserAuthProviderRepository extends JpaRepository<UserAuthProvider, Long> {
	// UserAuthProviderRepository:
	// 회원 본체(User)와 로그인 방식(UserAuthProvider)을 연결해서 읽는 창구다.
	// 일반 로그인, 소셜 로그인, 복수 인증수단 구조를 이해할 때 중요한 repository다.
	//
	// 이 repository를 잘 이해하면
	// "왜 User만으로 로그인 처리를 안 하지?"
	// "왜 providerCode가 또 필요하지?"
	// 같은 질문이 훨씬 덜 어렵게 느껴진다.

	// 일반 로그인 ID로 인증 수단 정보를 조회한다.
	// loginId 중복 검사나 아이디 로그인 처리에서 자주 쓰인다.
	// Optional을 쓰는 이유는 "없을 수도 있다"는 사실을 코드로 더 솔직하게 드러내기 위해서다.
	Optional<UserAuthProvider> findByLoginId(String loginId);

	// 소셜 제공자와 제공자 회원 ID로 인증 수단 정보를 조회한다.
	// 예를 들면 "google + providerUserId" 조합으로 특정 소셜 계정을 찾는 흐름이다.
	// providerCode 하나만 보면 부족하고,
	// providerUserId 하나만 봐도 부족하다.
	// 둘을 같이 봐야 "구글의 누구", "네이버의 누구"를 정확히 식별할 수 있다.
	Optional<UserAuthProvider> findByProviderCodeAndProviderUserId(String providerCode, String providerUserId);

	// 특정 회원이 연결한 모든 인증 수단을 조회한다.
	// 한 사용자가 일반 로그인 + 구글 로그인을 동시에 연결해 둔 구조도 표현 가능하다.
	// 이런 구조를 이해하면 "회원 정보"와 "로그인 수단"을 왜 분리했는지 감이 더 잘 온다.
	List<UserAuthProvider> findByUserNo(Long userNo);

	// 특정 회원의 특정 제공자 인증 수단을 조회한다.
	Optional<UserAuthProvider> findByUserNoAndProviderCode(Long userNo, String providerCode);

	// 로그인 ID 중복 여부를 확인한다.
	// 회원가입 화면에서 아이디 중복 검사 기능과 자주 연결된다.
	boolean existsByLoginId(String loginId);
}
