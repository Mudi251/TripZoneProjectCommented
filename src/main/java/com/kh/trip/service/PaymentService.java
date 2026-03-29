package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.PaymentDTO;

public interface PaymentService {
	// PaymentService:
	// 결제 기능을 외부에서 어떻게 사용할 수 있는지 정한 계약서다.
	// 구현체를 아직 안 읽더라도, 여기 메서드만 보면 결제 기능의 큰 범위가 보인다.
	// 결제는 실무에서 특히 민감한 영역이라,
	// 이 인터페이스만 봐도 "저장, 조회, 완료, 취소"가 분명히 나뉘어 있다는 점을 눈여겨보면 좋다.

	// save(...):
	// 입력값:
	// - paymentDTO: 프론트가 보낸 결제 요청 데이터
	// - userNo: 지금 로그인한 사용자 번호
	// 반환값:
	// - 새로 저장된 결제 번호(paymentNo)
	Long save(PaymentDTO paymentDTO, Long userNo);

	// getPaymentsByBooking(...)은 특정 예약에 연결된 결제 내역을 페이지 단위로 가져온다.
	// 결제도 한 건으로 끝나지 않고 재시도, 취소, 환불 이력이 남을 수 있어서
	// 목록/페이지 감각이 꽤 중요하다.
	PageResponseDTO<PaymentDTO> getPaymentsByBooking(Long bookingNo, Long userNo, PageRequestDTO pageRequestDTO);

	// getPaymentById(...)는 결제 한 건 상세 조회다.
	// paymentNo와 userNo를 함께 받는 이유는
	// 어떤 결제인지와 "누가 조회하는지"를 같이 봐야 하기 때문이다.
	PaymentDTO getPaymentById(Long paymentNo, Long userNo);

	// 결제 완료 처리.
	// 보통 외부 결제 성공 콜백이나 내부 처리 흐름과 연결된다.
	// complete는 단순 상태 변경처럼 보이지만,
	// 실제론 예약 상태 확정 같은 후속 처리와 묶이는 경우가 많다.
	void complete(Long paymentNo);

	// 결제 취소 처리.
	// 여기서 끝나는 게 아니라 환불/예약취소/마일리지 복구 같은 흐름이 이어질 수 있다.
	// 그래서 cancel은 이름은 짧아도 실무에서는 꽤 무거운 메서드다.
	void cancel(Long paymentNo, Long userNo);
}
