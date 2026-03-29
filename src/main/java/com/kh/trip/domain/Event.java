package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] Event는 사이트 안에서 "이벤트/프로모션 콘텐츠"를 표현하는 핵심 엔티티다.
// [study] 프론트에서 이벤트 목록이나 상세를 보여주려면, 결국 이 엔티티가 EventDTO로 바뀌어 화면으로 나가게 된다.
// [study] 초보자는 이벤트를 그냥 게시글 비슷한 걸로 생각하기 쉬운데, 실제로는 기간, 상태, 썸네일, 작성 관리자까지 같이 관리해야 해서 생각보다 구조가 있다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.EventStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 이 클래스가 DB의 EVENTS 테이블과 연결되는 JPA 엔티티라는 뜻이다.
@Entity
// @Table(name = "EVENTS"):
// 실제 테이블 이름을 명시한다.
// 클래스 이름(Event)과 테이블 이름(EVENTS)이 꼭 똑같지 않을 수 있기 때문에 이런 식으로 적어 두곤 한다.
@Table(name = "EVENTS")
// @Getter:
// 각 필드의 getter 메서드를 Lombok이 자동 생성한다.
@Getter
// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA가 내부적으로 엔티티를 만들 때 기본 생성자가 필요하기 때문에 둔다.
// 하지만 public으로 활짝 열면 아무 데서나 막 생성하기 쉬워져서 protected로 제한하는 패턴을 자주 쓴다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 만들어 준다.
@AllArgsConstructor
// @Builder:
// Event.builder().title(...).content(...).build() 같은 방식으로 객체를 만들 수 있게 해 준다.
// 필드가 많은 엔티티에서 특히 읽기 편해진다.
@Builder
public class Event extends BaseTimeEntity {
	// eventNo는 이벤트를 구별하는 기본 키(PK)다.
	// DB에서는 SEQ_EVENTS 시퀀스로 번호를 하나씩 만들어 준다.
	// @Id:
	// EVENT_NO를 기본 키로 사용한다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_events")
	@SequenceGenerator(name = "seq_events", sequenceName = "SEQ_EVENTS", allocationSize = 1)
	@Column(name = "EVENT_NO")
	private Long eventNo;

	// adminUser는 "누가 이 이벤트를 등록/관리했는지" 연결하는 연관관계다.
	// ManyToOne인 이유는 이벤트는 여러 개일 수 있지만, 관리자 사용자 한 명이 여러 이벤트를 만들 수 있기 때문이다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 이벤트가 한 관리자 사용자에게 속할 수 있으니 다대일 관계다.
	// fetch = FetchType.LAZY 는 이벤트 목록을 읽을 때 관리자 전체 정보까지 바로 읽지 않겠다는 뜻이다.
	@ManyToOne(fetch = FetchType.LAZY)

	// @JoinColumn(name = "ADMIN_USER_NO", nullable = false):
	// ADMIN_USER_NO 외래키로 연결하고, 관리자 없는 이벤트는 허용하지 않겠다는 의미다.
	@JoinColumn(name = "ADMIN_USER_NO", nullable = false)
	private User adminUser;

	// title은 화면 목록/상세에서 가장 먼저 보이는 핵심 텍스트다.
	@Column(name = "TITLE", nullable = false)
	private String title;

	// content는 이벤트 상세 설명 본문이다.
	@Column(name = "CONTENT", nullable = false)
	private String content;

	// thumbnailUrl은 목록 화면에서 카드 이미지처럼 보여 줄 썸네일 경로다.
	// 파일 업로드가 연결되는 순간, DB 엔티티와 파일 시스템 흐름이 같이 움직인다는 점도 같이 보면 좋다.
	@Column(name = "THUMBNAIL_URL")
	private String thumbnailUrl;

	// startDate / endDate는 이벤트 기간을 뜻한다.
	// 실무에서는 기간 데이터가 들어가면 "지금 노출해야 하나, 끝났나" 같은 조건 분기가 따라붙는다.
	@Column(name = "START_DATE", nullable = false)
	private LocalDateTime startDate;

	@Column(name = "END_DATE", nullable = false)
	private LocalDateTime endDate;

	// status는 EventStatus enum으로 관리한다.
	// 문자열을 직접 쓰는 대신 enum을 쓰면, 허용 가능한 상태만 안전하게 다루기 쉬워진다.
	// @Enumerated(EnumType.STRING):
	// 이벤트 상태 enum을 문자열로 저장한다.
	// 상태값은 숫자보다 글자로 남겨두는 편이 운영 DB를 볼 때도 훨씬 읽기 쉽다.
	@Enumerated(EnumType.STRING)
	@Column(name = "EVENT_STATUS", nullable = false)

	// @Builder.Default:
	// builder로 생성할 때 status를 안 넣으면 DRAFT를 기본값으로 쓰겠다는 뜻이다.
	@Builder.Default
	private EventStatus status = EventStatus.DRAFT;

	// viewCount는 조회수 같은 통계성 데이터다.
	// 이런 필드는 단순 숫자 같아 보여도, 추후 인기순 정렬이나 운영 통계로 이어질 수 있다.
	// @PositiveOrZero:
	// 0 이상만 허용한다는 검증 애노테이션이다.
	// 조회수처럼 음수가 되면 안 되는 값에 이런 검증을 붙여 두면 실수를 조금 더 빨리 잡을 수 있다.
	@PositiveOrZero
	@Column(name = "VIEW_COUNT", nullable = false)
	private Long viewCount;

	@PrePersist
	@PreUpdate
	public void validateDates() {
		// @PrePersist / @PreUpdate는 JPA가 저장 직전, 수정 직전에 자동으로 불러 주는 훅(hook) 메서드다.
		// 즉, 개발자가 직접 호출하지 않아도 엔티티가 DB에 반영되기 전에 실행된다.
		//
		// 여기서 날짜 검증을 넣은 이유는 단순하다.
		// 시작일보다 종료일이 빠르면 화면에 노출도 이상해지고, 운영 로직도 꼬이기 쉽기 때문이다.
		// 이런 검증을 엔티티 레벨에서 막아두면, 서비스 여러 군데에서 같은 실수를 반복하는 걸 줄일 수 있다.
		if (startDate != null && endDate != null) {
			if (!endDate.isAfter(startDate)) {
				throw new IllegalStateException("종료 일시는 시작 일시보다 최소 1초 이상 뒤여야 합니다.");
			}
		}
	}

	// changeTitle(...) 같은 메서드는 setter와 비슷해 보여도,
	// "이 엔티티에서 어떤 값 변경을 허용할지"를 조금 더 의식적으로 표현하는 도구라고 보면 좋다.
	// 실무에서는 무분별한 setter 남발보다 이런 식으로 의미 있는 변경 메서드를 두는 편이 읽기 쉽다.
	public void changeTitle(String title) {
		this.title = title;
	}

	public void changeContent(String content) {
		this.content = content;
	}

	public void changeThumbnailUrl(String thumbnailUrl) {
		this.thumbnailUrl = thumbnailUrl;
	}
	
	public void changeStatus(EventStatus status) {
		this.status = status;
	}

	public void changeViewCount(Long viewCount) {
		this.viewCount = viewCount;
	}
	public void changeStartDate (LocalDateTime startDate) {
		this.startDate = startDate;
	}
	public void changeEndDate (LocalDateTime endDate) {
		this.endDate = endDate;
	}
}
