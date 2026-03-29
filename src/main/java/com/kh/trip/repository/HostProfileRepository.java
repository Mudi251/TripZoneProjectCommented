package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.
// [study] Repository는 파일이 짧아 보여도 "메서드 이름만으로 SQL 비슷한 의미를 표현한다"는 점 때문에 초보자가 많이 막힌다.
// [study] 특히 existsBy..., findBy..., deleteBy... 같은 이름은 JPA가 규칙으로 읽어 주는 것이지, 우리가 그냥 감으로 적는 게 아니다.


import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.HostProfile;

public interface HostProfileRepository extends JpaRepository<HostProfile, Long> {
	
	// existsByUser_UserNo(...)는
	// "user.userNo 값이 이 번호인 HostProfile이 존재하냐?"를 묻는 메서드다.
	// 입력값은 사용자 번호(Long) 하나이고,
	// 반환값은 true/false(boolean)다.
	//
	// 여기서 언더스코어(_)는 연관 객체를 따라간다는 뜻으로 읽으면 편하다.
	// 즉 HostProfile -> user -> userNo 경로를 따라가 조건을 건다는 의미다.
	// 초보자는 이 메서드 이름이 너무 길어 보여서 겁먹기 쉬운데,
	// 하나씩 끊어 읽으면 "존재하냐 / user의 / userNo로" 구조다.
	boolean existsByUser_UserNo(Long userNo);
	
	// existsByBusinessNumber(...)는
	// 사업자등록번호가 이미 존재하는지 확인하는 메서드다.
	// 보통 중복 등록 방지나 검증 로직에서 많이 쓴다.
	// 실무에서는 이런 existsBy 계열 메서드를 잘 활용하면
	// 중복 체크용 쿼리를 비교적 읽기 쉽게 만들 수 있다.
	boolean existsByBusinessNumber(String businessNumber);
}
