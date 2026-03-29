package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.


import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.RoomStatus;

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
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// Room 객체를 DB의 ROOMS 테이블과 연결해서 다루겠다는 표시다.
@Entity

// @Table(name = "ROOMS"):
// 실제 DB 테이블 이름이 ROOMS임을 명시한다.
@Table(name = "ROOMS")

// @Getter:
// getter 메서드를 자동 생성한다.
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA가 엔티티를 만들 때 쓸 기본 생성자를 자동 생성한다.
// protected로 두는 이유는 개발자가 의미 없이 new Room()을 남발하지 않게 하려는 의도다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 자동 생성한다.
@AllArgsConstructor

// @Builder:
// builder 방식으로 Room 객체를 만들 수 있게 해 준다.
@Builder
public class Room extends BaseTimeEntity {
	// Room 엔티티:
	// 숙소 안에 들어 있는 "예약 가능한 객실" 정보를 나타낸다.
	// 실제 예약은 Lodging이 아니라 Room 단위로 연결된다.
	//
	// 예:
	// 숙소 = 제주 바다 호텔
	// 객실 = 디럭스 더블룸 / 패밀리 스위트 / 오션뷰 트윈룸
	//
	// 설계자 관점에서 Lodging과 Room을 나누는 건 정말 중요하다.
	// 숙소 하나에 여러 객실 타입과 가격, 인원, 재고(roomCount)가 다를 수 있기 때문이다.
	// 이걸 분리 안 하면 예약 로직이 굉장히 빨리 꼬인다.

	// @Id:
	// ROOM_NO가 기본 키라는 뜻이다.
	@Id

	// @GeneratedValue(...):
	// 번호를 직접 넣지 않고 시퀀스로 자동 생성한다.
	// strategy = GenerationType.SEQUENCE 는 Oracle에서 자주 쓰는 시퀀스 전략이다.
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_rooms")
	@SequenceGenerator(name = "seq_rooms", // JPA 내부 시퀀스 이름
			sequenceName = "SEQ_ROOMS", // 실제 DB 시퀀스 이름
			allocationSize = 1)
	@Column(name = "ROOM_NO") // ROOM_NO 컬럼
	private Long roomNo;

	// Lodging 엔티티와 연관관계로 매핑
	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 객실이 하나의 숙소에 속하므로 다대일 관계다.
	// fetch = FetchType.LAZY 는 Room 목록을 읽을 때 Lodging 전체를 매번 즉시 읽지 않겠다는 뜻이다.
	@ManyToOne(fetch = FetchType.LAZY)

	// @JoinColumn(name = "LODGING_NO", nullable = false):
	// DB에서는 LODGING_NO 외래키로 연결된다는 뜻이다.
	// nullable = false 이므로 숙소 없는 객실은 허용하지 않는다.
	@JoinColumn(name = "LODGING_NO", nullable = false)
	// lodging:
	// 이 객실이 어떤 숙소에 속해 있는지 알려준다.
	// 그래서 booking.getRoom().getLodging() 식으로
	// 예약에서 숙소 정보까지 연결해서 꺼낼 수 있다.
	// 초보자는 "어차피 예약은 숙소 예약 아닌가?" 싶을 수 있는데,
	// 실제 서비스는 객실 타입 단위로 남은 수량과 가격이 달라서 Room 분리가 거의 필수다.
	private Lodging lodging; // 어떤 숙소에 속한 객실인지 Lodging 엔티티로 참조

	@Column(name = "ROOM_NAME", nullable = false, length = 200) // 객실명
	private String roomName;

	@Column(name = "ROOM_TYPE", nullable = false, length = 50) // 객실 유형
	private String roomType;

	@Column(name = "ROOM_DESCRIPTION", length = 2000) // 객실 설명
	private String roomDescription;

	@Column(name = "MAX_GUEST_COUNT", nullable = false) // 최대 인원
	private Integer maxGuestCount;
	// 이 값이 있어야 예약 시 인원수 검증을 할 수 있다.
	// 없으면 프론트에서 막아도 백엔드에서 안전하게 검증하기 어려워진다.

	@Column(name = "PRICE_PER_NIGHT", nullable = false) // 1박 가격
	private Integer pricePerNight;
	// 가격을 Lodging이 아니라 Room에 두는 이유도 중요하다.
	// 같은 숙소라도 방 타입마다 가격이 다르기 때문이다.

	@Column(name = "ROOM_COUNT", nullable = false) // 동일 객실 수
	// roomCount:
	// 같은 타입 객실이 실제로 몇 개 존재하는지 나타낸다.
	// 예약 생성 시 겹치는 예약 수와 비교해서 오버부킹 여부를 판단한다.
	// 이 필드가 빠지면 "재고" 개념이 사라져서 동시에 몇 팀까지 받을 수 있는지 계산하기 어려워진다.
	private Integer roomCount;

	// @Enumerated(EnumType.STRING):
	// enum 상태값을 문자열로 저장한다.
	@Enumerated(EnumType.STRING)

	// @Builder.Default:
	// builder로 객체를 만들 때 status를 따로 안 넣으면 AVAILABLE을 기본값으로 쓰겠다는 뜻이다.
	// 초보자가 자주 놓치는 부분인데, builder를 쓰면 자바 필드 기본값이 생각과 다르게 동작할 수 있어서
	// 이런 표시가 없으면 기본 상태가 null로 들어갈 수도 있다.
	@Builder.Default

	@Column(name = "STATUS", nullable = false, length = 20) // 객실 상태
	private RoomStatus status = RoomStatus.AVAILABLE;
	
	public void changeLodging(Lodging lodging) {
		// 객실이 연결된 숙소를 바꾸는 메서드다.
		this.lodging = lodging;
	}

	// 객실명 변경
	public void changeRoomName(String roomName) {
		this.roomName = roomName;
	}

	// 객실 설명 변경
	public void changeRoomDescription(String roomDescription) {
		this.roomDescription = roomDescription;
	}

	// 1박 가격 변경
	public void changePricePerNight(Integer pricePerNight) {
		this.pricePerNight = pricePerNight;
	}

	// 객실 수 변경
	public void changeRoomCount(Integer roomCount) {
		this.roomCount = roomCount;
	}

	// 객실 상태 변경
	public void changeStatus(RoomStatus status) {
		// AVAILABLE -> UNAVAILABLE 같은 상태 전환에 사용한다.
		this.status = status;
	}

	// 객실 유형 변경
	public void changeRoomType(String roomType) {
		this.roomType = roomType;
	}

	// 최대 수용 인원 변경
	public void changeMaxGuestCount(Integer maxGuestCount) {
		this.maxGuestCount = maxGuestCount;
	}

}
