package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.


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
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 찜 한 건을 DB 엔티티로 관리하겠다는 뜻이다.
@Entity

// @Table(... uniqueConstraints = ...):
// 테이블 이름은 WISHLISTS이고,
// USER_NO + LODGING_NO 조합이 중복되지 않게 unique 제약을 둔다.
// 이 제약 덕분에 같은 사용자가 같은 숙소를 두 번 찜하는 데이터를 DB 차원에서 막을 수 있다.
@Table(name = "WISHLISTS", uniqueConstraints = {
@UniqueConstraint(name ="UK_WISHLISTS_USER_LODGING", 
				  columnNames = {"USER_NO", "LODGING_NO"})
})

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
public class WishList extends BaseTimeEntity{
	// WishList 엔티티:
	// 사용자가 찜한 숙소 한 건을 나타낸다.
	// 즉 "누가(User) 어떤 숙소(Lodging)를 찜했는가?"라는 관계를 저장하는 연결 테이블 성격이다.
	//
	// 설계자 관점에서 보면 이 엔티티는 작아 보여도 꽤 중요하다.
	// 사용자의 관심사 데이터는 추천, 마이페이지, 재방문 유도, 전환율 개선과 연결되기 쉬워서
	// 단순 보조 기능처럼 보여도 서비스적으로는 가치가 크다.

	// @Id:
	// WISHLIST_NO를 기본 키로 사용한다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_wishlists")
	@SequenceGenerator(name = "seq_wishlists", sequenceName = "SEQ_WISHLISTS", allocationSize = 1)
	@Column(name = "WISHLIST_NO")
	private Long wishListNo;
	
	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 찜이 한 사용자에게 속할 수 있으니 다대일 관계다.
	// fetch = FetchType.LAZY 는 찜 목록을 읽을 때 사용자 전체를 즉시 읽지 않게 하려는 선택이다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USER_NO",nullable = false)
	// user:
	// 찜을 누른 회원
	// 결국 "누가 저장했는가"를 기록하는 축이다.
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "LODGING_NO",nullable = false)
	// lodging:
	// 찜 대상 숙소
	// 사용자는 찜 목록에서 숙소 이름, 가격, 지역, 이미지 같은 걸 다시 보게 되므로
	// 이 연결이 마이페이지와 숙소 상세 재방문 흐름으로 이어진다.
	private Lodging lodging;
	//
	// unique constraint:
	// 같은 회원이 같은 숙소를 두 번 찜하지 못하게 DB 차원에서 막는다.
	// 그래서 중복 insert가 일어나면 데이터가 꼬이지 않도록 보호할 수 있다.
	// 이런 제약은 실무에서 꽤 중요하다.
	// 애플리케이션 로직만 믿고 있다가 중복 요청이 들어오면 데이터가 의외로 쉽게 꼬일 수 있기 때문이다.

}
