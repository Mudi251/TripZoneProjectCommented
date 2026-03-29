package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.PaymentPayMethod;
import com.kh.trip.domain.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// Payment 객체를 DB 결제 테이블과 연결하겠다는 뜻이다.
@Entity

// @Table(name = "PAYMENTS"):
// 실제 테이블 이름을 PAYMENTS로 지정한다.
@Table(name = "PAYMENTS")

// @Getter:
// 각 필드 getter를 자동 생성한다.
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자를 만든다.
// protected로 제한하는 이유는 엔티티를 아무 규칙 없이 막 생성하지 않게 하기 위해서다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 만든다.
@AllArgsConstructor

// @Builder:
// builder 패턴으로 Payment 객체를 만들 수 있게 해 준다.
@Builder
public class Payment extends BaseTimeEntity {
	// Payment 엔티티:
	// 예약에 연결된 실제 결제 정보를 저장한다.
	// 포트원 같은 PG/결제 시스템 응답과 프로젝트 내부 예약 데이터를 이어주는 다리 역할을 한다.
	//
	// 흐름 예시:
	// 프론트 결제 요청 -> PaymentController/Service -> Payment 저장
	// 이후 마이페이지 결제 내역, 환불 처리, 관리자 확인 화면이 이 데이터를 사용한다.
	//
	// 설계자 관점에서는 Payment가 "돈 흐름의 중심 기록"이다.
	// 예약은 Booking이 들고 있지만, 실제 승인/실패/환불 같은 금융 상태는 Payment가 책임지는 식으로 역할을 나눈다.

	// @Id:
	// PAYMENT_NO가 기본 키다.
	@Id

	// @GeneratedValue(...):
	// 결제 번호를 시퀀스로 자동 생성한다.
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_payments")

	// name 은 JPA 내부 생성기 이름, sequenceName 은 실제 Oracle 시퀀스 이름이다.
	@SequenceGenerator(name = "seq_payments", sequenceName = "SEQ_PAYMENTS", allocationSize = 1)

	// PAYMENT_NO 컬럼과 연결한다.
	@Column(name = "PAYMENT_NO")
	private Long paymentNo; // 결제 번호

	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 결제 기록이 하나의 예약에 연결될 수 있는 구조로 설계되어 있다.
	// fetch = FetchType.LAZY 는 결제를 읽는 순간 예약 전체를 즉시 다 읽지 않겠다는 뜻이다.
	@ManyToOne(fetch = FetchType.LAZY)

	// @JoinColumn(name = "BOOKING_NO", nullable = false):
	// BOOKING_NO 외래키로 연결한다.
	// nullable = false 이므로 예약 없는 결제는 허용하지 않는다.
	@JoinColumn(name = "BOOKING_NO", nullable = false)
	// booking:
	// 이 결제가 어떤 예약에 대한 것인지 나타낸다.
	// 그래서 payment.getBooking()으로 예약 번호, 숙소명, 객실명까지 추적 가능하다.
	// 이 연결이 있어야 결제 내역 화면과 예약 내역 화면을 자연스럽게 묶을 수 있다.
	private Booking booking; // 예약 번호

	@Column(name = "PAYMENT_ID", nullable = false, unique = true, length = 100)
	// paymentId:
	// 외부 결제사(예: 포트원)가 발급한 식별값으로 볼 수 있다.
	// 내부 paymentNo와 달리 외부 시스템과 대화할 때 기준이 되는 경우가 많다.
	// 실무에서는 내부 번호와 외부 번호를 분리하는 게 안전하다.
	// 외부 PG와 장애 추적이나 문의 대응을 할 때 외부 식별자가 꼭 필요해지는 경우가 많다.
	private String paymentId; // 포트원 결제 식별값

	@Column(name = "STORE_ID", length = 100)
	private String storeId; // 포트원 스토어 ID

	@Column(name = "CHANNEL_KEY", length = 200)
	private String channelKey; // 결제 채널 키

	@Column(name = "ORDER_NAME", nullable = false, length = 200)
	private String orderName; // 주문명
	// orderName은 PG 결제창, 영수증, 관리자 조회 화면에서 사람이 읽는 이름으로 자주 쓰인다.

	@Column(name = "PAYMENT_AMOUNT", nullable = false)
	private Long paymentAmount; // 결제 금액
	// 여기서 결제 금액과 환불 금액을 분리해 두는 것도 중요하다.
	// 부분 환불이나 취소 흐름이 생기면 "처음 결제액"과 "지금까지 환불액"을 함께 봐야 하기 때문이다.

	@Column(name = "CURRENCY", nullable = false, length = 10)
	private String currency; // 통화 코드

	// payMethod:
	// 카드인지, 간편결제인지 같은 결제수단 구분이다.
	// 이런 값이 있어야 결제 통계나 장애 대응 때 "어느 수단에서 자주 실패하는가"를 볼 수 있다.
	@Enumerated(EnumType.STRING)
	@Column(name = "PAY_METHOD", nullable = false, length = 30)
	private PaymentPayMethod payMethod; // 결제 수단

	@Column(name = "PG_PROVIDER", length = 30)
	private String pgProvider; // PG 제공사

	// paymentStatus:
	// 결제 완료, 실패, 취소, 환불 등 현재 결제 생명주기 상태를 저장한다.
	// 예약 상태와 결제 상태를 분리해 두는 건 실무에서 매우 중요하다.
	// 예약은 CONFIRMED인데 결제는 FAILED일 수도 있고, 예약은 취소됐는데 환불은 아직 진행 중일 수도 있기 때문이다.
	@Enumerated(EnumType.STRING)
	@Column(name = "PAYMENT_STATUS", nullable = false, length = 20)
	private PaymentStatus paymentStatus; // 결제 상태

	@Column(name = "APPROVED_AT")
	private LocalDateTime approvedAt; // 결제 승인 일시
	// approvedAt:
	// 언제 "결제가 실제로 승인되었는지" 기록하는 시각이다.
	// createdAt과 비슷해 보여도 의미가 다르다.
	// 요청은 들어왔지만 승인 실패할 수도 있기 때문에, 승인 완료 시점은 따로 남겨 두는 편이 훨씬 안전하다.

	@Column(name = "CANCELED_AT")
	private LocalDateTime canceledAt; // 결제 취소 일시
	// canceledAt:
	// 환불/취소가 언제 일어났는지 기록한다.
	// 운영 문의가 들어왔을 때 "언제 취소됐는지"를 증빙하는 데 도움이 된다.

	// @Builder.Default:
	// builder 사용 시 refundAmount를 넣지 않으면 0L을 기본값으로 쓰겠다는 뜻이다.
	// 환불 전 기본값이 null로 들어가면 합계 계산이나 화면 표시에서 생각보다 자주 터진다.
	@Builder.Default
	@Column(name = "REFUND_AMOUNT", nullable = false)
	private Long refundAmount = 0L; // 환불 금액

	@Column(name = "FAIL_REASON", length = 500)
	private String failReason; // 결제 실패 사유
	// 실패 사유를 남겨 두면 사용자 안내와 운영 추적에 큰 도움이 된다.
	// 이게 없으면 "왜 실패했는지"를 외부 로그에서만 뒤져야 해서 꽤 힘들어진다.

	// @Lob:
	// 길이가 긴 문자열/대용량 텍스트를 저장할 수 있게 하는 표시다.
	// 결제사 원본 응답은 길어질 수 있어서 일반 VARCHAR보다 이런 방식이 더 안전할 수 있다.
	@Lob
	@Column(name = "RAW_RESPONSE")
	// rawResponse:
	// 결제 응답 전문(JSON 등)을 원본 그대로 저장하는 필드다.
	// 장애 분석이나 결제 이슈 추적 시 도움이 된다.
	// 초보자는 "왜 이렇게 긴 원본까지 저장하지?" 싶을 수 있는데,
	// 결제는 외부 시스템과 연동되기 때문에 나중에 비교/증빙 자료가 될 수 있어 생각보다 가치가 크다.
	private String rawResponse; // 결제 응답 원본 데이터

	public void changePaymentStatus(PaymentStatus paymentStatus) {
		// 결제 완료/실패/환불 등 상태를 변경할 때 사용한다.
		// 실무에서는 이 상태 하나가 예약 화면, 관리자 정산, 환불 로직까지 같이 건드릴 수 있다.
		// 그래서 상태값 변경은 단순 setter처럼 보여도 꽤 신중하게 다뤄야 한다.
		this.paymentStatus = paymentStatus;
	}

	public void changeApprovedAt(LocalDateTime approvedAt) {
		// changeApprovedAt(approvedAt):
		// 승인 시각을 기록한다.
		// 보통 외부 PG 응답에서 승인 완료를 받았을 때 서비스가 이 메서드를 부를 수 있다.
		this.approvedAt = approvedAt;
	}

	public void changeCanceledAt(LocalDateTime canceledAt) {
		// changeCanceledAt(canceledAt):
		// 취소 시각을 기록한다.
		// 결제 취소는 돈 흐름과 바로 연결되기 때문에, 이런 시각 정보도 생각보다 중요하다.
		this.canceledAt = canceledAt;
	}

	public void changeRefundAmount(Long refundAmount) {
		// 환불 처리 시 실제 환불 금액을 기록한다.
		// 부분 환불이 생기면 이 값이 0 -> 일부 금액 -> 전체 금액처럼 단계적으로 변할 수도 있다.
		this.refundAmount = refundAmount;
	}
}
