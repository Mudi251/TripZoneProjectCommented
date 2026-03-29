package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] UserRole은 "이 사용자가 어떤 권한을 가졌는가"를 표현하는 엔티티다.
// [study] 쉽게 말하면 USER, ADMIN, HOST 같은 역할을 사용자와 연결하는 중간 테이블 느낌으로 보면 된다.
// [study] 인증은 로그인만으로 끝나지 않고, 로그인 후 "무슨 권한이 있느냐"까지 봐야 해서 이런 엔티티가 필요해진다.


import com.kh.trip.domain.common.BaseTimeEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 권한 연결 정보를 DB 엔티티로 관리하겠다는 뜻이다.
@Entity

// @Table(... uniqueConstraints = ...):
// USER_ROLES 테이블로 매핑하고,
// 같은 사용자(USER_NO)에게 같은 권한코드(ROLE_CODE)가 중복 저장되지 않게 unique 제약을 건다.
// 이런 제약이 없으면 실수로 ROLE_USER가 두 번 들어가는 식의 데이터 꼬임이 생길 수 있다.
@Table(name = "USER_ROLES", uniqueConstraints = {
		@UniqueConstraint(name = "UK_USER_ROLES_USER_NO_ROLE_CODE", columnNames = { "USER_NO", "ROLE_CODE" }) })

// @Getter:
// getter 자동 생성
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자 자동 생성
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드 생성자 자동 생성
@AllArgsConstructor

// @Builder:
// builder 생성 지원
@Builder
public class UserRole extends BaseTimeEntity {

	// userRoleNo는 권한 연결 기록 한 건의 번호다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_user_roles")
	@SequenceGenerator(name = "seq_user_roles", sequenceName = "SEQ_USER_ROLES", allocationSize = 1)
	@Column(name = "USER_ROLE_NO")
	private Long userRoleNo;

	// userNo는 어떤 사용자에게 이 권한이 붙었는지 나타낸다.
	@Column(name = "USER_NO", nullable = false)
	private Long userNo;

	// roleCode는 실제 권한 코드다.
	// 예를 들어 ROLE_USER, ROLE_ADMIN 같은 값을 생각하면 이해가 쉽다.
	// 시큐리티는 이런 코드로 접근 가능/불가능을 판단하게 된다.
	@Column(name = "ROLE_CODE", nullable = false, length = 30)
	private String roleCode;
	//
	// 이 엔티티를 볼 때 중요한 포인트:
	// 로그인은 "누구냐"를 확인하는 과정이고,
	// 권한은 "무엇을 할 수 있느냐"를 확인하는 과정이라는 점이다.
	// UserRole은 바로 그 두 번째 축과 연결된다.

}
