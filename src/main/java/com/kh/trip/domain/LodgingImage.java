package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] LodgingImage는 숙소에 연결된 이미지 한 장을 표현하는 엔티티다.
// [study] 숙소 상세 페이지나 리스트 카드에서 보이는 썸네일/사진들이 결국 이 엔티티를 통해 관리된다고 보면 된다.
// [study] 이미지 기능은 처음엔 단순해 보여도, 정렬 순서, 파일명, 삭제/수정 흐름이 붙는 순간 꽤 복잡해진다.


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
// 이 클래스를 JPA 엔티티로 보고 DB 테이블과 연결하겠다는 뜻이다.
@Entity

// @Table(name = "LODGING_IMAGES"):
// 실제 DB 테이블 이름을 LODGING_IMAGES로 지정한다.
@Table(name = "LODGING_IMAGES")

// @Getter:
// getter 메서드를 자동 생성한다.
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA가 쓸 기본 생성자를 자동 생성한다.
// access = AccessLevel.PROTECTED 는 "프레임워크는 쓰되, 일반 코드가 막 new 하지 않게 조금 닫아두자"는 의미다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 자동 생성한다.
@AllArgsConstructor

// @Builder:
// builder 방식 생성 지원
@Builder

public class LodgingImage extends BaseTimeEntity {

	// imageNo는 숙소 이미지 한 장의 기본 키다.
	// @Id:
	// IMAGE_NO를 기본 키로 사용한다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_lodging_images")
	@SequenceGenerator(name = "seq_lodging_images", sequenceName = "SEQ_LODGING_IMAGES", allocationSize = 1)
	@Column(name = "IMAGE_NO")
	private Long imageNo;

	// lodgingNo는 숫자 값으로 바로 참조할 수 있게 둔 필드다.
	// insertable=false, updatable=false라서 실제 저장 책임은 아래 lodging 연관관계가 맡는다.
	// 이런 구조는 "숫자 번호도 편하게 보고 싶고, 연관 엔티티도 쓰고 싶을 때" 종종 보인다.
	// insertable = false, updatable = false:
	// 이 필드는 DB 컬럼 값을 "읽어오는 용도"로만 두고,
	// 실제 insert/update 책임은 아래 lodging 연관관계 쪽이 맡게 하겠다는 뜻이다.
	// 초보 때 이 의미를 모르고 둘 다 저장 책임을 갖게 만들면 컬럼 충돌이나 중복 관리 문제가 생길 수 있다.
	@Column(name = "LODGING_NO", nullable = false, insertable = false, updatable = false)
	private Long lodgingNo;
	
	// lodging은 실제 DB 저장 책임을 갖는 연관관계다.
	// 어떤 숙소 소속 이미지인지 엔티티 수준에서 연결한다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 이미지 여러 장이 하나의 숙소에 속하므로 다대일 관계다.
	// fetch = FetchType.LAZY 는 이미지만 읽을 때 숙소 전체를 바로 다 끌고 오지 않게 하려는 선택이다.
	@ManyToOne(fetch = FetchType.LAZY)

	// @JoinColumn(name = "LODGING_NO", nullable = false):
	// LODGING_NO 외래키로 숙소와 연결하고, 숙소 없는 이미지는 허용하지 않겠다는 뜻이다.
	@JoinColumn(name = "LODGING_NO", nullable = false)
	private Lodging lodging;

	// fileName은 저장된 파일 이름 또는 경로다.
	// 파일 업로드 기능은 DB와 파일 시스템이 같이 움직이는 대표 예시라서,
	// 이런 필드를 볼 때 "DB에 파일 자체를 저장하는 게 아니라 위치 정보를 저장하는구나" 감각을 잡아두면 좋다.
	// length = 300:
	// 파일명이나 경로 문자열 길이를 제한한다.
	// 경로를 너무 짧게 잡으면 나중에 UUID, 폴더 경로가 붙으면서 잘리는 문제가 생길 수 있어서
	// 이런 길이 설계도 은근 중요하다.
	@Column(name = "FILE_NAME", nullable = false, length = 300)
	private String fileName;

	// sortOrder는 숙소 사진이 화면에 어떤 순서로 보일지 정하는 값이다.
	// 대표 이미지, 상세 이미지 순서를 안정적으로 보여주려면 이런 필드가 필요해진다.
	@Column(name = "SORT_ORDER")
	private Integer sortOrder;
	
	public void changeOrd(Integer sortOrder) {
		// 이미지 순서 변경은 관리자 숙소 수정 화면과 연결되기 쉽다.
		this.sortOrder = sortOrder;
	}
	public void changeLodging(Lodging lodging) {
		// 이미지가 어떤 숙소에 속하는지 바꾸는 메서드다.
		// 대량 수정이나 재매핑 흐름에서 쓰일 수 있다.
		this.lodging = lodging;
	}
}
