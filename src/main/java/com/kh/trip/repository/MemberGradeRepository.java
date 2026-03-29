package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.kh.trip.domain.MemberGrade;
import com.kh.trip.domain.enums.MemberGradeName;

public interface MemberGradeRepository extends JpaRepository<MemberGrade, MemberGradeName> {
	// MemberGradeRepository:
	// 회원 등급 정책 엔티티를 다루는 창구다.
	// PK가 Long이 아니라 MemberGradeName enum이라는 점이 초보자에겐 꽤 낯설 수 있다.
	// 즉 이 테이블은 "등급 이름 자체"가 식별자 역할을 한다고 이해하면 된다.
	//
	// 이런 구조를 쓰는 이유:
	// 등급 이름이 이미 정책의 핵심 식별자라면,
	// 굳이 별도 숫자 PK를 두지 않고 enum 자체를 키처럼 쓰는 선택도 가능하다.
	// 다만 이런 구조는 처음 보는 사람에겐 낯설 수 있어서 더 차분히 읽어야 한다.

	@Query("select m from MemberGrade m where m.gradeName = :grade")
	// findByGradeName():
	// 사실 JpaRepository의 findById(...)와 비슷한 느낌이지만,
	// "등급 이름으로 찾는 조회"라는 의미를 더 분명히 드러내려고 따로 둔 메서드라고 보면 된다.
	// 서비스 코드 입장에서는 "정책 이름으로 조회한다"는 의도가 메서드 이름으로 드러나서 읽기가 좋아진다.
	Optional<MemberGrade> findByGradeName(MemberGradeName gradeName);
	
}
