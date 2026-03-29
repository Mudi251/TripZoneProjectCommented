package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] MileageHistory는 마일리지의 "현재 잔액"이 아니라 "변동 이력"을 기록하는 엔티티다.
// [study] 이 차이를 이해하는 게 중요하다. 실무에서는 숫자 하나만 저장하는 것보다, 왜 변했는지 히스토리를 남겨야 나중에 추적이 가능하기 때문이다.
// [study] 사용자는 마이페이지에서 적립/사용/만료 내역을 보고 싶어 하고, 운영자는 "왜 이만큼 줄었지?"를 추적해야 하니 이런 테이블이 꼭 필요해진다.
// [study] 처음 서비스 만들 땐 "user 테이블에 mileage 숫자 하나만 두면 되지 않나?" 싶을 수 있다.
// [study] 그런데 환불, 취소, 이벤트 적립, 수동 조정 같은 상황이 생기기 시작하면
// [study] 숫자 하나만으로는 무슨 일이 일어났는지 절대 설명이 안 된다.
// [study] 그래서 이력 테이블은 운영/정산/고객 문의 대응에서 거의 생명줄 같은 역할을 한다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.MileageChangeType;
import com.kh.trip.domain.enums.MileageStatus;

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
// 마일리지 이력 한 건을 DB 엔티티로 다루겠다는 뜻이다.
@Entity

// @Table(name = "MILEAGE_HISTORY"):
// 실제 테이블 이름을 MILEAGE_HISTORY로 지정한다.
@Table(name = "MILEAGE_HISTORY")

// @Getter:
// getter 자동 생성
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자 자동 생성
// access = AccessLevel.PROTECTED 는 JPA는 생성자를 쓸 수 있게 두되,
// 비즈니스 코드에서 함부로 빈 엔티티를 만들지 않게 어느 정도 막아 주는 선택이다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드 생성자 자동 생성
@AllArgsConstructor

// @Builder:
// builder 생성 지원
@Builder
public class MileageHistory extends BaseTimeEntity {

	// mileageHistoryNo는 이력 한 건의 번호다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_mileage_history")
	@SequenceGenerator(name = "seq_mileage_history", sequenceName = "SEQ_MILEAGE_HISTORY", allocationSize = 1)
	@Column(name = "MILEAGE_HISTORY_NO")
	private Long mileageHistoryNo;

	// user는 이 마일리지 변동의 주인이다.
	// 결국 "누구의 마일리지가 변했는가"를 나타낸다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 이력이 하나의 사용자에 속하므로 다대일 관계다.
	// fetch = FetchType.LAZY 는 이력 목록을 볼 때 사용자 전체를 매번 즉시 읽지 않게 하려는 선택이다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USER_NO", nullable = false)
	private User user;

	// booking / payment는 이 마일리지 변동이 어떤 예약/결제와 연결됐는지 남기는 용도다.
	// 이 연결이 있어야 "이 마일리지는 어느 예약에서 적립/사용됐는가"를 나중에 추적할 수 있다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "BOOKING_NO")
	private Booking booking;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PAYMENT_NO")
	private Payment payment;

	// changeType은 적립인지, 사용인지, 만료인지 같은 변화 종류다.
	// 숫자만 저장하면 나중에 +1000이 적립인지, 조정인지, 환불 복구인지 구분이 안 되기 때문에 이런 필드가 꼭 필요하다.
	// @Enumerated(EnumType.STRING):
	// enum 값을 문자열로 저장한다.
	// EnumType.STRING을 쓰는 이유는 DB에서 사람이 읽기 쉽고,
	// enum 순서가 바뀌어도 ORDINAL 방식보다 덜 위험하기 때문이다.
	// 초보자 때는 숫자로 저장하는 게 더 간단해 보여도, 유지보수는 문자열 쪽이 훨씬 안전한 경우가 많다.
	@Enumerated(EnumType.STRING)
	@Column(name = "CHANGE_TYPE", nullable = false, length = 20)
	private MileageChangeType changeType;

	// changeAmount는 이번 변화량이고,
	// balanceAfter는 이 변화가 끝난 뒤 최종 잔액이다.
	// 설계자 입장에서는 둘 다 필요한 경우가 많다.
	// changeAmount만 있으면 누적 계산을 다시 해야 하고,
	// balanceAfter만 있으면 왜 변했는지 맥락이 약해진다.
	@Column(name = "CHANGE_AMOUNT", nullable = false)
	private Long changeAmount;

	@Column(name = "BALANCE_AFTER", nullable = false)
	private Long balanceAfter;

	// reason은 사람이 읽을 수 있는 설명이다.
	// 예: "예약 적립", "결제 취소로 복구", "유효기간 만료"
	// 이런 설명 필드가 있으면 고객센터나 운영 대응이 훨씬 쉬워진다.
	// 나중에 운영자가 이력만 보고도 상황을 어느 정도 이해할 수 있어야 하기 때문에,
	// 이런 텍스트 설명은 생각보다 큰 힘을 발휘한다.
	@Column(name = "REASON", nullable = false, length = 200)
	private String reason;

	// status는 이 이력이 정상 유효한지, 취소된 기록인지 구분하는 데 쓴다.
	// 예를 들어 잘못 적립한 걸 취소 처리하는 흐름 같은 데서 중요해질 수 있다.
	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(name = "STATUS", nullable = false, length = 20)
	private MileageStatus status = MileageStatus.NORMAL;

	// expiredAt은 마일리지가 만료되는 시점을 남기는 필드다.
	// 마일리지 제도는 처음 만들 땐 단순해 보여도,
	// 유효기간이 붙는 순간 운영 로직이 갑자기 복잡해지는 경우가 많다.
	@Column(name = "EXPIRED_AT")
	private LocalDateTime expiredAt;

	public void changeStatus(MileageStatus status) {
		// 상태 변경 하나도 함부로 보면 안 된다.
		// 히스토리 상태가 잘못 바뀌면, 사용자는 내역을 믿지 못하고 운영자도 정산 근거를 잃기 쉽다.
		// 실무에서는 이런 변경 메서드가 호출되는 서비스 흐름까지 같이 보는 습관이 중요하다.
		// "누가 언제 왜 status를 바꾸는가?"를 같이 봐야 전체 그림이 잡힌다.
		this.status = status;
	}
}
