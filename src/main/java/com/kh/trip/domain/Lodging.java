package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.


import java.util.ArrayList;
import java.util.List;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.LodgingStatus;
import com.kh.trip.domain.enums.LodgingType;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 이 클래스가 JPA 기준 "DB 테이블과 연결되는 엔티티"라는 뜻이다.
// 쉽게 말하면 Spring/JPA에게 "이 객체는 메모리에서만 쓰는 게 아니라 DB 행(row)과 연결된다"고 알려주는 표시다.
@Entity

// @Table(name = "LODGINGS"):
// 실제 DB 테이블 이름이 LODGINGS라는 뜻이다.
// 클래스 이름은 Lodging이지만, DB 테이블 이름 규칙은 프로젝트/DB 설계 기준에 맞춰 다르게 갈 수 있어서 이런 매핑이 필요하다.
@Table(name = "LODGINGS")

// @Getter:
// Lombok이 각 필드 값을 꺼내는 getter 메서드를 자동으로 만든다.
// 예를 들어 lodging.getRegion(), lodging.getLodgingName() 같은 메서드가 직접 안 보여도 생성된다고 보면 된다.
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// 매개변수 없는 기본 생성자를 Lombok이 자동으로 만든다.
// access = AccessLevel.PROTECTED 는 "JPA는 쓸 수 있지만, 다른 코드가 아무 데서나 new Lodging() 하진 말자"는 의도다.
// 이걸 public으로 너무 열어두면 엔티티 생성 규칙이 쉽게 흐트러질 수 있다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 Lombok이 자동으로 만들어 준다.
// 다만 실무에서는 이 생성자를 직접 막 쓰기보다 builder를 더 자주 쓰는 편이다.
@AllArgsConstructor

// @Builder:
// builder 패턴으로 객체를 읽기 좋게 만들 수 있게 해 준다.
// 필드가 많은 엔티티는 생성자보다 builder가 훨씬 덜 헷갈리는 경우가 많다.
@Builder
public class Lodging extends BaseTimeEntity {
	// Lodging 엔티티:
	// 사용자가 예약하려는 "숙소 본체"를 표현한다.
	// 프론트 숙소 목록/상세 페이지, 위시리스트, 예약 흐름의 기준이 되는 핵심 데이터다.
	//
	// 관계 흐름:
	// HostProfile(호스트) 1명 -> 여러 Lodging(숙소)
	// Lodging 1개 -> 여러 Room(객실), 여러 LodgingImage(숙소 이미지)
	//
	// 설계자 관점에서는 Lodging이 "상품 본체"에 가깝다.
	// 객실(Room), 이미지(LodgingImage), 위시리스트(WishList), 예약(Booking)이 다 결국 이 숙소를 중심으로 확장된다.

	// 숙소 번호 (Primary Key)
	// DB에서 숙소를 구분하는 고유한 ID 값
	// @Id:
	// 이 필드가 기본 키(Primary Key)라는 뜻이다.
	// DB에서 한 숙소를 유일하게 구분하는 기준이 된다.
	@Id

	// @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_lodgings"):
	// lodgingNo 값을 직접 넣지 않아도 DB 시퀀스를 이용해 자동 생성하겠다는 뜻이다.
	// strategy = GenerationType.SEQUENCE 는 "시퀀스 방식 번호 생성"을 쓰겠다는 뜻이고,
	// generator = "seq_lodgings" 는 아래 @SequenceGenerator 설정 이름을 가리킨다.
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_lodgings")

	// @SequenceGenerator(...):
	// name = "seq_lodgings" 는 JPA 내부에서 부를 생성기 이름이다.
	// sequenceName = "SEQ_LODGINGS" 는 Oracle DB 안에 실제로 존재하는 시퀀스 이름이다.
	// allocationSize = 1 은 번호를 1개씩 순서대로 가져오겠다는 뜻이다.
	@SequenceGenerator(name = "seq_lodgings", sequenceName = "SEQ_LODGINGS", allocationSize = 1)

	// @Column(name = "LODGING_NO"):
	// 이 필드가 DB의 LODGING_NO 컬럼과 연결된다는 뜻이다.
	@Column(name = "LODGING_NO")
	private Long lodgingNo;

	// 숙소를 등록한 호스트(판매자)의 번호
	// USERS 테이블의 USER_NO와 연결될 수 있는 값
	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 숙소가 하나의 호스트에게 속할 수 있으니 다대일 관계다.
	// fetch = FetchType.LAZY 는 숙소를 읽는 순간 host까지 바로 다 끌고 오지 말고,
	// 정말 host 정보가 필요해질 때 나중에 읽자는 뜻이다.
	// 이걸 아무 생각 없이 eager로 두면 목록 조회에서 성능이 예상보다 빨리 무거워질 수 있다.
	@ManyToOne(fetch = FetchType.LAZY)

	// @JoinColumn(name = "HOST_NO", nullable = false):
	// 이 연관관계가 DB에서 HOST_NO 외래키 컬럼으로 연결된다는 뜻이다.
	// nullable = false 는 호스트 없는 숙소는 허용하지 않겠다는 설계 의도다.
	@JoinColumn(name = "HOST_NO", nullable = false)
	// host:
	// 이 숙소를 등록/운영하는 판매자(호스트) 프로필과 연결된다.
	// 일반 사용자(User)가 아니라 HostProfile을 거치는 이유는,
	// 판매자용 사업 정보와 일반 회원 정보를 분리해서 관리하기 위해서다.
	private HostProfile host;

	// 숙소 이름
	// 최대 200자까지 저장 가능
	// 반드시 값이 있어야 한다
	// 목록 카드, 상세 상단, 검색 결과에 반복해서 나오기 때문에 실제로는 꽤 중요한 필드다.
	// @Column(...):
	// nullable = false 는 숙소명이 비어 있으면 안 된다는 뜻이다.
	// length = 200 은 DB 컬럼 길이 제한이다.
	// 이름 길이 제한을 너무 느슨하게 두면 운영 화면이나 카드 UI가 쉽게 깨질 수 있어 이런 제한도 설계의 일부다.
	@Column(name = "LODGING_NAME", nullable = false, length = 200)
	private String lodgingName;

	// 숙소 유형
	// 예: HOTEL, PENSION, GUESTHOUSE, MOTEL 등
	// @Enumerated(EnumType.STRING):
	// enum 값을 DB에 숫자(ordinal) 대신 문자열(HOTEL, PENSION...)로 저장하겠다는 뜻이다.
	// 초보 때 숫자로 저장하면 더 깔끔해 보일 수 있는데,
	// enum 순서가 바뀌면 데이터 의미가 바뀌는 사고가 날 수 있어서 문자열 저장이 더 안전한 경우가 많다.
	@Enumerated(EnumType.STRING)

	// length = 50 은 enum 문자열 저장 길이 한도다.
	@Column(name = "LODGING_TYPE", nullable = false, length = 50)
	private LodgingType lodgingType;

	// 숙소 지역
	// 예: 서울, 부산, 제주
	// 사용자는 보통 지역으로 먼저 탐색하는 경우가 많아서 검색/필터 UX와 강하게 연결된다.
	@Column(name = "REGION", nullable = false, length = 100)
	private String region;

	// 숙소 기본 주소
	// 예: 서울시 강남구 테헤란로
	@Column(name = "ADDRESS", nullable = false, length = 300)
	private String address;

	// 숙소 상세 주소
	// 예: 101호, 3층
	@Column(name = "DETAIL_ADDRESS", length = 300)
	private String detailAddress;
	// detailAddress:
	// 기본 주소만으로 부족한 상세 위치를 담는다.
	// 현관 비밀번호 안내, 동/호수, 층수 같은 정보가 여기에 붙는 경우가 많다.

	// 숙소 우편번호
	@Column(name = "ZIP_CODE", length = 20)
	private String zipCode;
	// zipCode:
	// 배송은 아니더라도 주소 검색, 외부 지도/주소 API 연동, 행정구역 정합성 체크에 도움이 될 수 있다.

	// 지도 표시용 위도 좌표
	@Column(name = "LATITUDE")
	private Double latitude;
	// latitude:
	// 지도 API에서 마커를 찍거나, 주변 숙소 추천 같은 거리 계산에 쓸 수 있다.
	// 이런 좌표 필드는 처음엔 없어 보여도 위치 기반 기능을 붙이기 시작하면 금방 중요해진다.

	// 지도 표시용 경도 좌표
	@Column(name = "LONGITUDE")
	private Double longitude;
	// 좌표가 있으면 지도 API, 주변 숙소 찾기, 거리 기반 기능으로 확장하기 쉬워진다.

	// 숙소 설명
	// 숙소 소개나 특징 등을 작성하는 필드
	@Column(name = "DESCRIPTION", length = 2000)
	private String description;

	// 체크인 시간
	// 예: 15:00
	@Column(name = "CHECK_IN_TIME", length = 20)
	private String checkInTime;

	// 체크아웃 시간
	// 예: 11:00
	@Column(name = "CHECK_OUT_TIME", length = 20)
	private String checkOutTime;

	// 숙소 상태
	// ACTIVE : 운영중
	// INACTIVE : 비활성화
	// DELETED : 삭제
	// Builder 사용 시 기본값 ACTIVE
	// 실무에서는 상품을 진짜 삭제하기보다 숨김/비활성 상태로 돌리는 경우가 많아서 이런 상태값이 중요해진다.
	@Enumerated(EnumType.STRING)
	@Builder.Default
	// nullable = false 는 상태값이 비면 안 된다는 뜻이다.
	// length = 20 은 ACTIVE, INACTIVE 같은 문자열을 저장하기 위한 길이 제한이다.
	@Column(name = "STATUS", nullable = false, length = 20)
	private LodgingStatus status = LodgingStatus.ACTIVE;

	// @OneToMany(mappedBy = "lodging", cascade = CascadeType.ALL, orphanRemoval = true):
	// 숙소 하나에 이미지 여러 장이 달릴 수 있으니 일대다 관계다.
	// mappedBy = "lodging" 는 실제 연관관계 주인이 LodgingImage.lodging 쪽이라는 뜻이다.
	// cascade = CascadeType.ALL 은 숙소 저장/수정/삭제 흐름에 이미지도 같이 묶겠다는 뜻이다.
	// orphanRemoval = true 는 목록에서 빠진 이미지를 "연결만 끊는 것"이 아니라 실제 삭제 대상으로 보겠다는 뜻이다.
	// 이 옵션 이해를 잘못하면 이미지가 고아 데이터로 남아서 파일/DB 정리가 꼬일 수 있다.
	@OneToMany(mappedBy = "lodging", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	// imageList:
	// 숙소 상세 페이지에서 보여줄 이미지 목록이다.
	// mappedBy = "lodging" 이므로 연관관계의 주인은 LodgingImage 쪽이다.
	// cascade = ALL 이라 숙소 저장/삭제 시 이미지도 함께 영향받는다.
	// 초보자는 "이미지 파일명만 문자열로 여러 개 두면 안 되나?" 싶을 수 있는데,
	// 이미지도 정렬, 삭제, 교체, 대표 이미지 같은 관리 포인트가 있어서 별도 엔티티로 분리하는 편이 훨씬 안정적이다.
	private List<LodgingImage> imageList = new ArrayList<>();

	// 상태 변경
	public void changeStatus(LodgingStatus status) {
		this.status = status;
	}
	
	// 숙소명 변경
	public void changeLodgingName(String lodgingName) {
		this.lodgingName = lodgingName;
	}

	// 숙소 설명 변경
	public void changeDescription(String description) {
		this.description = description;
	}

	// 체크인 시간 변경
	public void changeCheckInTime(String checkInTime) {
		this.checkInTime = checkInTime;
	}

	// 체크아웃 시간 변경
	public void changeCheckOutTime(String checkOutTime) {
		this.checkOutTime = checkOutTime;
	}

	public void addImage(LodgingImage image) {
		// 이미지 추가시 순서(ord) 자동 설정 (0, 1, 2, ...)
		// 사용 흐름:
		// 서비스에서 파일 업로드 후 LodgingImage를 만들고
		// 이 메서드를 호출하면 숙소와 이미지 연관관계를 함께 맞춰 준다.
		// 이런 메서드를 두는 이유는 "이미지 리스트 추가"와 "양방향 관계 정리"를 한 곳에서 안전하게 처리하려는 것이다.
		image.changeOrd(this.imageList.size() + 1);
		image.changeLodging(this);
		imageList.add(image);
	}

	public void addImageString(String fileName) {
		// 파일명만 있는 경우 간단히 LodgingImage 객체를 만들어 추가하는 편의 메서드다.
		// 서비스 입장에서는 "파일 업로드 결과 문자열만 받았을 때" 조금 더 편하게 쓸 수 있다.
		LodgingImage lodgingImage = LodgingImage.builder().fileName(fileName).build();
		addImage(lodgingImage);
	}

	public void clearList() {
		// 기존 이미지 목록을 전부 비울 때 사용한다.
		// 숙소 이미지 전체 재업로드 시 이런 방식이 자주 쓰인다.
		// 다만 실무에서는 이 메서드를 너무 쉽게 호출하면
		// DB 연결만 지워지고 실제 파일은 남는 문제가 생길 수 있다.
		// 그래서 파일 시스템 삭제와 같이 움직이는지 서비스 쪽 흐름도 꼭 같이 봐야 한다.
		this.imageList.clear();
	}
}
