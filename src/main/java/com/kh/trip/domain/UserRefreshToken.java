package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] UserRefreshToken은 refresh token 자체를 DB에 기록해 두는 엔티티다.
// [study] 초보자는 "토큰은 JWT 문자열 하나면 끝 아닌가?" 하고 생각하기 쉬운데,
// [study] 실무에서는 로그아웃, 재로그인, 토큰 폐기(revoke), 유효기간 추적 때문에 이런 저장소가 꽤 중요하다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// refresh token 기록을 DB 엔티티로 관리하겠다는 뜻이다.
@Entity

// @Getter:
// getter 메서드 자동 생성
@Getter

// @Table(name = "USER_REFRESH_TOKENS"):
// 실제 테이블 이름 지정
@Table(name = "USER_REFRESH_TOKENS")

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자 자동 생성
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드 생성자 자동 생성
@AllArgsConstructor

// @Builder:
// builder 생성 지원
@Builder
public class UserRefreshToken extends BaseTimeEntity {

	// refreshTokenNo는 이 토큰 기록 한 건의 번호다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_user_refresh_tokens")
	@SequenceGenerator(name = "seq_user_refresh_tokens", sequenceName = "SEQ_USER_REFRESH_TOKENS", allocationSize = 1)
	@Column(name = "REFRESH_TOKEN_NO")
	private Long refreshTokenNo;

	// userNo는 토큰 주인이 누구인지 식별하는 값이다.
	// 연관 엔티티(User)로 직접 연결하지 않고 번호만 둔 설계인데,
	// 이런 선택은 토큰 저장 테이블을 조금 더 단순하게 관리하려는 의도로 볼 수 있다.
	@Column(name = "USER_NO", nullable = false)
	private Long userNo;

	// tokenValue는 실제 refresh token 문자열이다.
	// unique = true 인 이유는 똑같은 토큰 문자열이 두 건 들어가면 추적이 어려워지기 때문이다.
	@Column(name = "TOKEN_VALUE", nullable = false, length = 500, unique = true)
	private String tokenValue;

	// expiresAt은 언제 이 토큰이 더 이상 유효하지 않은지 나타낸다.
	// 로그인 시스템은 "만들었다"보다 "언제 끝나는가"가 훨씬 중요할 때가 많다.
	@Column(name = "EXPIRES_AT", nullable = false)
	private LocalDateTime expiresAt;

	// revokedYn / revokedAt은 이 토큰을 강제로 무효화했는지 남기는 필드다.
	// 로그아웃, 보안 문제, 중복 로그인 정책 같은 데서 중요해진다.
	// 단순 만료와 "의도적으로 끊은 것"은 의미가 다르기 때문에 따로 저장할 가치가 있다.
	// @Builder.Default:
	// builder 생성 시 revokedYn 기본값을 "0"으로 유지한다.
	// 이런 기본값 설명이 없으면 초보자는 왜 문자열 0/1을 쓰는지부터 막히기 쉽다.
	@Builder.Default
	@Column(name = "REVOKED_YN", nullable = false, length = 1)
	private String revokedYn = "0";

	@Column(name = "REVOKED_AT")
	private LocalDateTime revokedAt;

	public void revoke() {
		// revoke()는 "이 토큰 더 이상 못 쓰게 하자"를 한 번에 처리하는 메서드다.
		// 실무에서는 로그아웃 버튼 하나 눌렀는데도 왜 DB 기록이 필요한지 헷갈릴 수 있는데,
		// 이런 방식이 있어야 refresh token 재사용을 막기 쉬워진다.
		//
		// revoke라는 이름도 눈여겨보면 좋다.
		// 단순 삭제(delete)가 아니라 "의도적으로 효력을 끊는다"는 뉘앙스가 있다.
		// 보안 쪽에선 이런 표현 차이가 생각보다 중요하다.
		this.revokedYn = "1";
		this.revokedAt = LocalDateTime.now();
	}
}
