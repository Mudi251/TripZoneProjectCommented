package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] Review는 사용자가 숙소 이용 후 남기는 후기 데이터다.
// [study] 화면에서는 "별점 + 후기 글" 정도로 보이지만, 실제로는 어떤 예약에 대한 후기인지, 누가 썼는지, 어떤 숙소에 달렸는지까지 같이 잡아야 한다.
// [study] 실무에서는 리뷰가 단순 부가 기능 같아 보여도, 신뢰도와 전환율에 영향을 주는 핵심 콘텐츠가 되기 쉬워서 구조를 꽤 신중하게 잡는다.


import com.kh.trip.domain.common.BaseTimeEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 리뷰 한 건을 DB 엔티티로 관리하겠다는 뜻이다.
@Entity

// @Table(name = "REVIEWS"):
// 실제 테이블 이름을 REVIEWS로 매핑한다.
@Table(name = "REVIEWS")

// @Getter:
// getter 메서드를 자동 생성한다.
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자를 자동 생성하고 접근 범위를 protected로 제한한다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 자동 생성한다.
@AllArgsConstructor

// @Builder:
// builder 방식 생성 지원
@Builder
public class Review extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_reviews")
	@SequenceGenerator(name = "seq_reviews", sequenceName = "SEQ_REVIEWS", allocationSize = 1)
	@Column(name = "REVIEW_NO") // REVIEW_NO 컬럼과 매핑
	private Long reviewNo; // 리뷰 번호: 후기 한 건을 구별하는 기본 키

	// booking은 "어떤 예약을 기준으로 작성된 리뷰인가"를 나타낸다.
	// 이 연결이 있어야 "실제로 이용한 사람만 리뷰를 쓰게 할 것인가?" 같은 규칙을 만들기 쉬워진다.
	// 초보자는 왜 lodging만 있으면 안 되지? 싶을 수 있는데,
	// 예약과 연결해야 실제 이용 여부를 추적하기 훨씬 수월해진다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "BOOKING_NO", nullable = false)
	private Booking booking;

	// user는 리뷰 작성자다.
	// 누가 썼는지 알아야 마이페이지 "내 리뷰", 작성 권한 확인, 신고 처리 같은 흐름이 가능해진다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USER_NO", nullable = false)
	private User user;

	// lodging은 어떤 숙소에 달린 리뷰인지 가리킨다.
	// booking만 있어도 숙소를 추적할 수 있을 수 있지만,
	// 화면 조회 성능이나 조회 편의 때문에 직접 연결을 두는 설계도 자주 나온다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "LODGING_NO", nullable = false)
	private Lodging lodging;

	// rating은 별점 같은 수치 평가다.
	// 리뷰 기능을 만들 때 글(content)만 두면 정렬/평균 계산이 어려워져서,
	// 실제 서비스에서는 이런 숫자 필드가 거의 꼭 들어간다.
	@Column(name = "RATING", nullable = false)
	private Integer rating;

	// content는 후기 본문이다.
	// 화면에서는 텍스트 한 덩어리처럼 보여도, 운영 입장에서는 욕설 필터링, 신고, 수정 같은 후속 이슈가 붙기 쉬운 필드다.
	@Column(name = "CONTENT", nullable = false, length = 1000)
	private String content;

	public void changeRating(Integer rating) {
		// 별점 수정은 생각보다 영향이 크다.
		// 평점 평균, 추천 순서, 숙소 품질 인식 같은 게 달라질 수 있어서
		// 단순 숫자 변경처럼 보여도 서비스 전체에 영향이 퍼질 수 있다.
		this.rating = rating;
	}

	public void changeContent(String content) {
		// 후기 내용 수정도 흔하다.
		// 사용자가 오탈자를 고치거나, 운영상 문제가 되는 표현을 수정하는 흐름과 연결될 수 있다.
		this.content = content;
	}
}
