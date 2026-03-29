package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] ReviewImage는 리뷰에 딸린 이미지 한 장을 표현하는 엔티티다.
// [study] 초보자는 "리뷰에 이미지 여러 장이면 그냥 Review에 문자열 여러 개 넣으면 안 되나?" 싶을 수 있는데,
// [study] 실제로는 한 리뷰에 이미지가 여러 장 붙을 수 있어서 별도 테이블로 나누는 편이 훨씬 관리하기 좋다.
// [study] 특히 이미지 개수는 나중에 늘어나기 쉽고, 순서도 바뀌고, 일부만 지워질 수도 있다.
// [study] 이런 데이터는 보통 "부모 엔티티 하나 + 자식 이미지 여러 장" 구조로 푸는 게 정석에 가깝다.
// [study] 처음부터 이렇게 나눠 두면 나중에 리뷰 수정 기능을 붙일 때도 훨씬 덜 고생한다.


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
// ReviewImage를 DB 엔티티로 관리하겠다는 뜻이다.
@Entity

// @Table(name = "REVIEW_IMAGES"):
// 실제 테이블 이름을 REVIEW_IMAGES로 지정한다.
@Table(name = "REVIEW_IMAGES")

// @Getter:
// getter 자동 생성
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자 자동 생성
// access = AccessLevel.PROTECTED 는 생성자를 만들긴 하되,
// 아무 데서나 막 new ReviewImage() 하지 못하게 조금 제한하는 옵션이다.
// JPA는 기본 생성자가 필요하지만, 개발자가 무분별하게 엔티티를 만들게 두는 건 보통 좋지 않다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드 생성자 자동 생성
@AllArgsConstructor

// @Builder:
// builder 생성 지원
@Builder
public class ReviewImage extends BaseTimeEntity{

	// reviewImageNo는 리뷰 이미지 한 장의 번호다.
	// @Id:
	// REVIEW_IMAGE_NO를 기본 키로 사용한다.
	@Id 
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_review_images")
	@SequenceGenerator(name = "seq_review_images",
			sequenceName = "SEQ_REVIEW_IMAGES",
			allocationSize = 1
	)
	
	@Column(name = "REVIEW_IMAGE_NO")
	private Long reviewImageNo;

	// review는 이 이미지가 어떤 리뷰 소속인지 가리킨다.
	// 한 리뷰에 이미지가 여러 장 붙을 수 있으니 ManyToOne 관계가 된다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 리뷰 이미지 여러 장이 하나의 리뷰에 속하므로 다대일 관계다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "REVIEW_NO", nullable = false)
	private Review review;

	// imageUrl은 실제 저장된 파일 위치 또는 접근 경로다.
	// DB에는 이미지 파일 자체가 아니라 "어디에 저장됐는지"를 주로 기록한다.
	// 초보자 때는 파일 자체를 DB에 넣는 상상을 하기 쉬운데,
	// 실무에선 보통 파일은 스토리지/디스크에 두고 DB에는 경로나 이름만 저장하는 쪽이 관리가 낫다.
	@Column(name = "IMAGE_URL", nullable = false, length = 300)
	private String imageUrl;

	// sortOrder는 이미지 표시 순서다.
	// 이런 필드가 없으면 화면에서 이미지 순서가 들쭉날쭉해지기 쉽다.
	// 실무에서 의외로 자주 놓치는 포인트인데, 정렬용 필드 하나가 UX를 꽤 안정시켜 준다.
	// 특히 리뷰 이미지는 사용자가 "첫 번째 사진"에 의미를 두는 경우가 많아서 더 중요하다.
	@Column(name = "SORT_ORDER", nullable = false)
	private Integer sortOrder;

}
