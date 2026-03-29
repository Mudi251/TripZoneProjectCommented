package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDTO {
	// PaymentDTO:
	// 결제 생성 요청과 결제 조회 응답에 모두 쓰이는 DTO다.
	//
	// 어디서 쓰이나?
	// - PaymentController.save(): 프론트가 보내는 결제 요청값 받기
	// - PaymentServiceImpl.entityToDTO(): Payment 엔티티를 응답 DTO로 바꾸기
	// - PaymentController.getPaymentById(), getPaymentsByBooking(): 응답 반환
	//
	// 즉 이 DTO는 "결제 화면과 백엔드 사이를 오가는 중간 전달 상자"라고 생각하면 편하다.
	//
	// DTO 관점에서 보면:
	// Payment 엔티티의 필드들을 많이 가져오지만,
	// 프론트가 결제창/결제내역/환불상태 화면에서 바로 쓸 수 있게 조금 더 보기 좋은 모양으로 옮기는 역할을 한다.
	// 나중에 화면 요구사항이 바뀌면 Entity 대신 DTO만 바꾸는 쪽이 훨씬 안전한 경우가 많다.
	private Long paymentNo;
	@NotNull(message = "bookingNo는 필수입니다.")
	// bookingNo:
	// 이 결제가 어떤 예약에 대한 것인지 알려주는 핵심 값이다.
	private Long bookingNo;
	@NotNull(message = "paymentId는 필수입니다.")
	// paymentId:
	// 외부 결제사에서 발급한 식별값 또는 결제 요청 식별값으로 볼 수 있다.
	// 운영에서 결제 사고가 났을 때는 bookingNo보다 이런 외부 결제 식별값으로 추적하는 경우도 많다.
	private String paymentId;
	private String storeId;
	// storeId:
	// 외부 결제 상점 식별값
	// PG사나 결제 채널 연동을 구분할 때 쓰일 수 있다.
	private String channelKey;
	// channelKey:
	// 어떤 결제 채널을 통해 요청했는지 식별하는 값으로 볼 수 있다.
	private String orderName;
	// orderName:
	// 사용자에게 보여줄 주문명
	// 보통은 프론트가 임의로 만드는 것보다 서버가 예약 정보로 조립하는 편이 더 안전하다.
	private Long paymentAmount;
	// paymentAmount:
	// 실제 결제 금액
	// 초보자 때는 booking totalPrice랑 같은 줄 알기 쉬운데,
	// 정책이 붙기 시작하면 쿠폰/부분환불/수수료 때문에 꼭 그렇지만은 않다.
	private String currency;
	// currency:
	// 통화 코드. 예: KRW
	// 국내 서비스는 자주 KRW 하나로 끝나지만, 구조상 통화값을 따로 두면 확장성이 좋아진다.
	private String payMethod;
	// payMethod:
	// 엔티티에서는 enum/코드값일 수 있지만,
	// DTO에서는 프론트가 바로 분기하거나 표시하기 쉽게 문자열로 옮겨 쓰는 경우가 많다.
	private String pgProvider;
	// pgProvider:
	// 어떤 PG(Payment Gateway, 결제대행사)를 썼는지 나타내는 값
	private String paymentStatus;
	// paymentStatus:
	// READY, PAID, CANCELED 같은 상태 문자열
	// 프론트는 이 값을 보고 배지 색상, 버튼 노출, 문구를 분기할 수 있다.
	private LocalDateTime approvedAt;
	// approvedAt:
	// 결제가 실제 승인된 시각
	private LocalDateTime canceledAt;
	// canceledAt:
	// 결제가 취소된 시각
	// refundAmount:
	// 취소/환불 시 실제 돌려준 금액
	private Long refundAmount;
	private String failReason;
	// failReason:
	// 결제 실패 이유
	// 사용자에게는 짧게 보여주더라도, 운영/디버깅에선 꽤 중요한 단서가 된다.
	private String rawResponse;
	//
	// rawResponse까지 DTO에 담는 건 무거워 보일 수 있다.
	// 보통은 운영/관리자 확인, 장애 추적 화면에서 원본 결제 응답을 보여주고 싶을 때 의미가 있다.
}
