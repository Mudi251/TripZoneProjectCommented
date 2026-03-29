package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] RoomImage는 객실(Room)에 연결된 이미지 한 장을 표현하는 엔티티다.
// [study] 숙소 이미지(LodgingImage)와 비슷해 보여도, "숙소 전체 사진"과 "객실별 사진"은 화면에서 쓰임새가 다르기 때문에 보통 분리해서 관리한다.
// [study] 실무에서도 이걸 한 테이블로 뭉개면 나중에 어느 사진이 숙소용인지, 어느 사진이 객실용인지 구분하는 데 계속 비용이 생긴다.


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
// RoomImage를 DB 엔티티로 관리하겠다는 표시다.
@Entity

// @Table(name = "ROOM_IMAGES"):
// 실제 테이블 이름을 ROOM_IMAGES로 지정한다.
@Table(name = "ROOM_IMAGES")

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
public class RoomImage extends BaseTimeEntity{

	// roomImageNo는 객실 이미지 한 장의 번호다.
	// @Id:
	// ROOM_IMAGE_NO를 기본 키로 사용한다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_room_images")
	@SequenceGenerator(name = "seq_room_images",
			sequenceName = "SEQ_ROOM_IMAGES",
			allocationSize = 1)
	@Column(name = "ROOM_IMAGE_NO")
	private Long roomImageNo;

	// room은 이 이미지가 어떤 객실에 속하는지 나타낸다.
	// 객실 하나에 사진 여러 장이 붙을 수 있으니 ManyToOne 구조가 된다.
	// 이 연결이 있어야 객실 상세 화면에서 "이 방의 사진만" 골라 보여줄 수 있다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 객실 이미지 여러 장이 하나의 객실에 속하므로 다대일 관계다.
	// fetch = FetchType.LAZY 를 두는 이유는 이미지 조회 시 객실 전체를 무조건 즉시 다 읽지 않게 하려는 것이다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ROOM_NO", nullable = false)
	private Room room;

	// imageUrl은 저장된 이미지 파일 위치 또는 접근 경로다.
	// 여기서도 DB에 바이너리 자체를 넣는 게 아니라, 파일 위치 정보를 저장하는 구조라고 이해하면 된다.
	@Column(name = "IMAGE_URL", nullable = false, length = 300)
	private String imageUrl;

	// sortOrder는 이미지 표시 순서다.
	// 사용자는 "대표 이미지가 먼저 보이고, 세부 사진이 그 뒤에 보이길" 기대하기 때문에
	// 이런 정렬 필드는 생각보다 중요하다.
	@Column(name = "SORT_ORDER", nullable = false)
	private Integer sortOrder;

}
