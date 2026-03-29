package com.kh.trip.domain.common;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.


import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;

// @Getter:
// regDate, updDate의 getter를 Lombok이 자동 생성한다.
@Getter
// @MappedSuperclass:
// 이 클래스는 자기 자신이 독립 테이블이 되는 게 아니라,
// 자식 엔티티들이 필드를 물려받아 각자 테이블 컬럼으로 쓰게 하는 공통 부모라는 뜻이다.
// 초보자는 @Entity와 헷갈리기 쉬운데, @MappedSuperclass는 "공통 필드 재사용용 부모"라고 이해하면 편하다.
@MappedSuperclass
public abstract class BaseTimeEntity {
	// BaseTimeEntity:
	// 여러 Entity가 공통으로 가지는 "생성일(regDate), 수정일(updDate)" 필드를
	// 중복 작성하지 않기 위해 만든 부모 클래스다.
	//
	// abstract class인 이유:
	// 이 클래스 자체를 테이블로 만들려는 목적이 아니라,
	// User, Booking, Payment 같은 실제 Entity들이 상속받아 공통 필드를 재사용하게 하려는 목적이기 때문이다.
	//
	// 설계자 관점에서는 이런 공통 부모가 꽤 중요하다.
	// 생성일/수정일이 거의 모든 테이블에서 필요해지는데, 파일마다 복붙하기 시작하면 누락이나 규칙 불일치가 생기기 쉽기 때문이다.

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	// regDate:
	// DB에 insert가 처음 일어날 때 자동으로 채워지는 생성 시각이다.
	// 프론트에서 "가입일", "결제 생성일", "문의 등록일" 등을 보여줄 때 자주 사용된다.
	// 운영/통계/문의 대응에서도 "언제 만들어졌는가"는 생각보다 자주 묻게 된다.
	private LocalDateTime regDate;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	// updDate:
	// 기존 데이터가 update될 때마다 최신 수정 시각으로 바뀐다.
	// 실무에서는 마지막 수정 시각이 있어야 "언제 바뀌었지?"를 역추적하기 쉬워진다.
	private LocalDateTime updDate;

	@PrePersist
	public void prePersist() {
		// @PrePersist:
		// JPA가 insert 직전에 자동 실행하는 생명주기 메서드다.
		// Entity를 save()할 때 regDate/updDate를 직접 넣지 않아도 자동 세팅되게 한다.
		LocalDateTime now = LocalDateTime.now();
		this.regDate = now;
		this.updDate = now;
	}

	@PreUpdate
	public void preUpdate() {
		// @PreUpdate:
		// JPA가 update 직전에 자동 실행하는 메서드다.
		// 그래서 수정 후 save()하면 updDate만 현재 시각으로 갱신된다.
		this.updDate = LocalDateTime.now();
	}

}
