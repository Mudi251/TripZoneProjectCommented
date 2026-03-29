package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] UserAuthProvider는 사용자의 "로그인 방식" 정보를 담는 엔티티다.
// [study] 쉽게 말하면, 일반 로그인인지, 카카오/네이버/구글 같은 소셜 로그인인지, 그 로그인 식별값이 무엇인지를 기록하는 테이블이라고 보면 된다.
// [study] 실무에서는 회원 정보(User)와 인증 정보(password, provider, providerUserId)를 분리하는 설계를 자주 쓴다. 그래야 로그인 방식이 늘어나도 구조가 덜 흔들린다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 로그인 제공자 정보를 DB 엔티티로 관리하겠다는 뜻이다.
@Entity

// @Table(name = "USER_AUTH_PROVIDERS"):
// 실제 테이블 이름은 USER_AUTH_PROVIDERS다.
@Table(name = "USER_AUTH_PROVIDERS")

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
public class UserAuthProvider extends BaseTimeEntity {

	// userAuthNo는 인증 정보 한 건의 번호다.
	// @Id:
	// USER_AUTH_NO를 기본 키로 사용한다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_user_auth_providers")
	@SequenceGenerator(name = "seq_user_auth_providers", sequenceName = "SEQ_USER_AUTH_PROVIDERS", allocationSize = 1)
	@Column(name = "USER_AUTH_NO")
	private Long userAuthNo;

	// userNo는 이 인증 정보의 주인인 사용자 번호다.
	// 여기서도 User 엔티티를 바로 연결하지 않고 번호만 둔 설계인데,
	// 인증 정보를 조금 더 독립적으로 다루려는 의도로 볼 수 있다.
	@Column(name = "USER_NO", nullable = false)
	private Long userNo;

	// providerCode는 로그인 제공자 종류다.
	// 예: LOCAL, GOOGLE, NAVER, KAKAO 같은 값을 떠올리면 된다.
	// 이 값이 있어야 "이 사용자는 어떤 로그인 방식으로 들어왔는가?"를 구분할 수 있다.
	@Column(name = "PROVIDER_CODE", nullable = false, length = 20)
	private String providerCode;

	// providerUserId는 소셜 로그인 제공자가 넘겨주는 사용자 식별자다.
	// 소셜 로그인은 우리 서비스의 loginId 대신 이런 외부 식별값으로 계정을 매칭하는 경우가 많다.
	@Column(name = "PROVIDER_USER_ID", length = 200)
	private String providerUserId;

	// loginId는 일반 로그인 아이디다.
	// 소셜 로그인만 쓰는 사용자는 비어 있을 수도 있다.
	@Column(name = "LOGIN_ID", length = 100)
	private String loginId;

	// passwordHash는 비밀번호 원문이 아니라 해시값이다.
	// 이건 진짜 중요하다.
	// 실무에서는 절대 원문 비밀번호를 저장하면 안 되고, 보통 BCrypt 같은 방식으로 암호화된 결과만 저장한다.
	@Column(name = "PASSWORD_HASH", length = 255)
	private String passwordHash;

	// connectedAt은 이 인증 방식이 언제 연결되었는지 기록한다.
	// 예를 들어 회원가입 시점, 소셜 계정 연결 시점 같은 흐름과 연결될 수 있다.
	@Column(name = "CONNECTED_AT", nullable = false)
	private LocalDateTime connectedAt;

	// lastLoginAt은 마지막 로그인 시각이다.
	// 사용자 활동 추적, 보안 점검, 운영 통계에서 꽤 유용할 수 있다.
	@Column(name = "LAST_LOGIN_AT")
	private LocalDateTime lastLoginAt;

	// @PrePersist:
	// DB에 처음 저장되기 직전에 자동으로 실행되는 JPA 생명주기 메서드다.
	// 이런 훅을 잘 모르면 "누가 connectedAt 넣었지?" 하고 헷갈릴 수 있는데,
	// 저장 직전 기본값 세팅을 엔티티 스스로 책임지게 하는 패턴이라고 보면 된다.
	@PrePersist
	public void prePersistAuth() {
		// connectedAt이 비어 있으면 저장 직전에 현재 시각을 넣는다.
		// 이런 자동 초기화는 "생성 시각 기록을 빼먹는 실수"를 줄여 주는 데 꽤 도움이 된다.
		if (this.connectedAt == null) {
			this.connectedAt = LocalDateTime.now();
		}
	}

	public void changePasswordHash(String passwordHash) {
		// 비밀번호 변경은 단순 문자열 교체가 아니라 꽤 민감한 작업이다.
		// 실제 서비스에서는 이 메서드에 들어오는 값이 이미 해시된 값이어야 안전하다.
		// 원문 비밀번호를 넣는 실수는 인증 설계를 무너뜨릴 수 있으니, 이런 부분은 늘 조심해서 읽는 습관이 좋다.
		this.passwordHash = passwordHash;
	}

}
