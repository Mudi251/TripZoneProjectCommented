package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.trip.domain.Booking;
import com.kh.trip.domain.MileageHistory;
import com.kh.trip.domain.Payment;
import com.kh.trip.domain.Room;
import com.kh.trip.domain.User;
import com.kh.trip.domain.enums.BookingStatus;
import com.kh.trip.domain.enums.MileageChangeType;
import com.kh.trip.domain.enums.MileageStatus;
import com.kh.trip.domain.enums.PaymentPayMethod;
import com.kh.trip.domain.enums.PaymentStatus;
import com.kh.trip.domain.enums.RoomStatus;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.PaymentDTO;
import com.kh.trip.repository.BookingRepository;
import com.kh.trip.repository.MileageHistoryRepository;
import com.kh.trip.repository.PaymentRepository;
import com.kh.trip.repository.RoomRepository;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {
	// PaymentServiceImpl:
	// 이 클래스는 "결제 업무의 총괄 조정자"라고 생각하면 된다.
	// 처음 보면 Payment 테이블 하나만 저장하면 끝날 것 같지만,
	// 실제 결제는 아래 도메인이 함께 움직인다.
	// - Booking: 어떤 예약의 결제인지, 취소/확정 상태를 같이 바꿔야 하는지
	// - Payment: 결제 자체 정보
	// - User: 마일리지 차감/복구 대상 사용자
	// - Room: 예약 취소 시 다시 예약 가능 상태로 돌릴 객실
	// - MileageHistory: 적립 마일리지 취소/복구 이력
	//
	// 여기 흐름을 대충 보면 실무에서 자주 터지는
	// "돈은 취소됐는데 방은 계속 막혀 있음"
	// "결제는 완료인데 예약은 확정 안 됨"
	// 같은 사고를 이해하기 어렵다.
	// 그래서 이 파일은 트랜잭션, 상태 전이, 정합성을 배우기에 아주 좋은 예제다.

	private final UserRepository userRepository;
	private final PaymentRepository paymentRepository;
	private final BookingRepository bookingRepository;
	private final RoomRepository roomRepository;
	private final MileageHistoryRepository mileageHistoryRepository;

	@Override
	public Long save(PaymentDTO paymentDTO, Long userNo) {
		// save():
		// 프론트의 "결제하기" 버튼을 눌렀을 때 실제로 타는 시작 지점이다.
		// 화면에서는 클릭 한 번이지만, 백엔드에서는 아래를 먼저 확인해야 한다.
		// 1) 이 예약이 진짜 존재하는가
		// 2) 현재 로그인한 사용자의 예약이 맞는가
		// 3) 이미 결제 진행 중이거나 완료된 건이 또 없는가
		//
		// 이 검증을 빼먹으면 남의 예약을 결제하거나,
		// 같은 예약에 결제가 두 번 생기는 문제가 생길 수 있다.
		// 실무에서는 이런 걸 "정합성 깨진다"라고 많이 말한다.
		// 즉, DB 값들이 서로 맞물려 돌아가야 하는데 앞뒤가 안 맞기 시작하는 상황이다.
		Booking booking = bookingRepository.findById(paymentDTO.getBookingNo())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 예약입니다."));

		if (!booking.getUser().getUserNo().equals(userNo)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 예약만 결제할 수 있습니다.");
		}

		// List.of(...):
		// java.util.List가 제공하는 정적(static) 메서드다.
		// 입력값: 여러 상태값
		// 반환값: 그 상태값들을 담은 읽기 전용 List
		// 왜 여기서 쓰나:
		// "막아야 할 상태 묶음"을 한 번에 만들기 위해서다.
		List<PaymentStatus> blockedStatuses = List.of(PaymentStatus.READY, PaymentStatus.PAID);

		// existsBy...In(...):
		// Repository 메서드 이름만으로
		// "해당 bookingNo의 결제 중 상태가 READY 또는 PAID인 게 있는가?"
		// 를 검사한다.
		// 초보자 때는 이런 긴 메서드 이름이 무서울 수 있는데,
		// 사실은 "메서드 이름 자체가 쿼리 조건 설명문"이라고 생각하면 꽤 읽을 만해진다.
		boolean exists = paymentRepository.existsByBooking_BookingNoAndPaymentStatusIn(paymentDTO.getBookingNo(),
				blockedStatuses);

		if (exists) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 진행 중이거나 완료된 결제가 있습니다.");
		}

		// dtoToEntity():
		// 프론트 DTO를 실제 DB 저장용 Payment 엔티티로 바꾸는 번역기 역할을 한다.
		// 이런 변환 메서드를 따로 두는 이유는
		// 컨트롤러나 서비스 본문을 너무 지저분하게 만들지 않기 위해서다.
		// 실무에선 이런 작은 분리 하나가 코드 읽기 난이도를 꽤 줄여 준다.
		Payment payment = dtoToEntity(paymentDTO);
		Payment result = paymentRepository.save(payment);
		return result.getPaymentNo();
	}

	@Override
	public PageResponseDTO<PaymentDTO> getPaymentsByBooking(Long bookingNo, Long userNo,
			PageRequestDTO pageRequestDTO) {
		// 결제 내역 목록 조회:
		// 예약 1건에 여러 결제 시도/취소 내역이 남을 수 있으니 페이지 조회가 필요하다.
		// 여기서도 가장 먼저 보는 건 "이 예약이 정말 내 것인가"다.
		Booking booking = bookingRepository.findById(bookingNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 예약입니다."));

		if (!booking.getUser().getUserNo().equals(userNo)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 예약만 조회할 수 있습니다.");
		}

		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("paymentNo").descending());
		// paymentNo 내림차순:
		// 최신 결제가 먼저 보이게 하려는 정렬이다.
		// 목록이 이상한 순서로 보일 때는 이런 정렬 기준 하나가 빠진 경우도 많다.

		Page<Payment> result = paymentRepository.findByBooking_BookingNoOrderByPaymentNoDesc(bookingNo, pageable);

		List<PaymentDTO> dtoList = result.stream()
				.map(this::entityToDTO)
				.collect(Collectors.toList());

		return PageResponseDTO.<PaymentDTO>withAll()
				.dtoList(dtoList)
				.pageRequestDTO(pageRequestDTO)
				.totalCount(result.getTotalElements())
				.build();
	}

	@Override
	public PaymentDTO getPaymentById(Long paymentNo, Long userNo) {
		// 결제 상세 조회:
		// 목록보다 더 민감한 정보가 많으니, 소유자 확인이 더 중요하다.
		Payment payment = paymentRepository.findById(paymentNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"존재하지 않는 결제입니다. paymentNo=" + paymentNo));

		if (!payment.getBooking().getUser().getUserNo().equals(userNo)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 결제만 조회할 수 있습니다.");
		}

		return entityToDTO(payment);
	}

	@Override
	public void complete(Long paymentNo) {
		// complete():
		// 결제가 성공했을 때 호출되는 마무리 단계다.
		// 여기서 Payment 상태만 PAID로 바꾸고 끝내면 안 된다.
		// 예약도 함께 CONFIRMED로 바뀌어야 "돈은 받았는데 예약은 대기 상태" 같은 이상한 상황을 막을 수 있다.
		//
		// 실무에서는 이런 걸 상태 전이(state transition)라고 많이 부른다.
		// 상태 전이를 대충 다루면 나중에 화면, 정산, 운영 보고서가 서로 안 맞기 시작한다.
		// 그래서 "지금 무슨 상태에서 무슨 상태로 넘어가나"를 계속 의식하는 습관이 중요하다.
		Payment payment = paymentRepository.findById(paymentNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"존재하지 않는 결제입니다. paymentNo=" + paymentNo));

		if (payment.getPaymentStatus() == PaymentStatus.PAID) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 완료된 결제입니다. paymentNo=" + paymentNo);
		}

		if (payment.getPaymentStatus() == PaymentStatus.CANCELED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"취소된 결제는 완료 처리할 수 없습니다. paymentNo=" + paymentNo);
		}

		payment.changePaymentStatus(PaymentStatus.PAID);
		payment.changeApprovedAt(LocalDateTime.now());

		Booking booking = payment.getBooking();
		booking.confirm();

		paymentRepository.save(payment);
		bookingRepository.save(booking);
	}

	@Override
	public void cancel(Long paymentNo, Long userNo) {
		// cancel():
		// 결제 취소는 실무에서 꽤 까다로운 구간이다.
		// Payment 한 줄만 바꾸는 게 아니라,
		// - 환불 금액 계산
		// - 예약 상태 취소
		// - 객실 상태 복구
		// - 적립된 마일리지 회수
		// 를 함께 처리해야 한다.
		//
		// 여기 흐름을 놓치면 "환불은 됐는데 혜택은 그대로", "방은 비었는데 예약 불가 상태" 같은 문제가 생긴다.
		// 이게 바로 결제/환불이 무서운 이유다.
		// 화면에서는 버튼 한 번이지만, 백엔드에선 여러 테이블이 같이 맞춰 움직여야 한다.
		Payment payment = paymentRepository.findById(paymentNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"존재하지 않는 결제입니다. paymentNo=" + paymentNo));

		if (!payment.getBooking().getUser().getUserNo().equals(userNo)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 결제만 취소할 수 있습니다.");
		}

		Booking booking = payment.getBooking();

		if (booking.getStatus() == BookingStatus.COMPLETED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "숙박 완료된 예약의 결제는 취소할 수 없습니다.");
		}

		if (payment.getPaymentStatus() == PaymentStatus.CANCELED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 취소된 결제입니다. paymentNo=" + paymentNo);
		}

		if (payment.getPaymentStatus() != PaymentStatus.READY && payment.getPaymentStatus() != PaymentStatus.PAID) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"결제 대기 또는 결제 완료 상태만 취소할 수 있습니다. paymentNo=" + paymentNo);
		}

		List<MileageHistory> histories = mileageHistoryRepository.findByPayment_PaymentNo(paymentNo);

		// 결제와 연결된 마일리지 적립 이력도 같이 취소 처리한다.
		// 이걸 빼먹으면 사용자는 취소했는데도 적립 혜택을 들고 있게 된다.
		for (MileageHistory history : histories) {
			if (history.getChangeType() == MileageChangeType.EARN && history.getStatus() == MileageStatus.NORMAL) {
				User user = history.getUser();
				user.useMileage(history.getChangeAmount());
				history.changeStatus(MileageStatus.CANCELED);
				userRepository.save(user);
			}
		}

		LocalDate today = LocalDate.now();
		LocalDate noRefundDate = booking.getCheckInDate().toLocalDate().minusDays(1);

		// 환불 정책 예시:
		// 체크인 하루 전 이후에는 환불 금액 0원 처리
		// 그 이전이면 전액 환불
		// 이런 게 바로 서비스의 비즈니스 규칙이다.
		// 나중에 정책이 바뀌면 이 조건도 바뀔 수 있다.
		// 그래서 서비스는 "업무 규칙이 모여 있는 곳"이라고 계속 기억하는 게 좋다.
		if (!today.isBefore(noRefundDate)) {
			payment.changeRefundAmount(0L);
		} else {
			payment.changeRefundAmount(payment.getPaymentAmount());
			// 전액 환불:
			// 정책상 환불 가능한 기간이면 결제 금액 전체를 환불 금액으로 잡는다.
			// 초보자 때는 "어차피 결제 취소니까 paymentAmount랑 똑같겠지" 하고 넘기기 쉬운데,
			// 실무에서는 부분 환불, 수수료 차감, 쿠폰 복구 여부 때문에
			// "결제 금액"과 "환불 금액"을 별도 컬럼으로 두는 경우가 정말 많다.
		}

		payment.changePaymentStatus(PaymentStatus.CANCELED);
		payment.changeCanceledAt(LocalDateTime.now());
		booking.cancel();
		// canceledAt:
		// 취소 시각을 남겨두면 나중에 고객 문의, 정산, 운영 감사 로그를 볼 때 큰 도움이 된다.
		// 이런 시간 정보는 처음엔 사소해 보여도, 사고가 났을 때 엄청 중요해진다.

		Room room = booking.getRoom();
		room.changeStatus(RoomStatus.AVAILABLE);
		// 이 한 줄을 빼먹으면 "예약은 취소됐는데 방은 계속 막혀 있는" 상황이 생긴다.

		paymentRepository.save(payment);
		bookingRepository.save(booking);
		roomRepository.save(room);
	}

	private Payment dtoToEntity(PaymentDTO paymentDTO) {
		// dtoToEntity():
		// 프론트가 보낸 PaymentDTO를 DB 저장용 Payment 엔티티로 바꾸는 메서드다.
		//
		// 초보자들이 여기서 자주 막히는 이유:
		// DTO 안에는 bookingNo 같은 숫자만 있지만,
		// 엔티티는 실제 Booking 객체와 연결되어야 하기 때문이다.
		Booking booking = bookingRepository.findById(paymentDTO.getBookingNo())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"존재하지 않는 예약입니다. bookingNo=" + paymentDTO.getBookingNo()));

		String orderName = booking.getRoom().getLodging().getLodgingName() + " "
				+ booking.getRoom().getRoomName() + "예약";
		// orderName은 프론트가 꼭 보내지 않아도 된다.
		// 이런 값은 서버가 예약 정보로부터 직접 만들어내는 편이 더 안전한 경우가 많다.
		// 이유는 간단하다.
		// 프론트가 보낸 주문명은 마음만 먹으면 바꿔서 보낼 수 있지만,
		// 서버가 DB 원본으로 직접 만들면 훨씬 믿을 만한 값이 되기 때문이다.

		return Payment.builder()
				.booking(booking)
				.paymentId(paymentDTO.getPaymentId())
				.storeId(paymentDTO.getStoreId())
				.channelKey(paymentDTO.getChannelKey())
				.orderName(orderName)
				.paymentAmount(booking.getTotalPrice())
				.currency(paymentDTO.getCurrency() != null ? paymentDTO.getCurrency() : "KRW")
				.payMethod(parsePayMethod(paymentDTO.getPayMethod()))
				.pgProvider(paymentDTO.getPgProvider())
				.paymentStatus(PaymentStatus.READY)
				// READY:
				// 아직 결제 승인(PAID) 전이라는 뜻이다.
				// 실무에서는 "결제 시도는 시작했지만 아직 완료는 아님" 같은 중간 상태가 꼭 필요하다.
				// 이런 상태가 없으면 실패/취소/재시도 흐름이 전부 모호해진다.
				.approvedAt(null)
				.canceledAt(null)
				.refundAmount(0L)
				.failReason(null)
				.rawResponse(null)
				.build();
	}

	private PaymentDTO entityToDTO(Payment payment) {
		// entityToDTO():
		// DB에서 읽은 Payment 엔티티를 프론트 응답용 DTO로 바꾼다.
		// 결국 프론트는 엔티티가 아니라 DTO를 JSON으로 받는다.
		return PaymentDTO.builder()
				.paymentNo(payment.getPaymentNo())
				.bookingNo(payment.getBooking().getBookingNo())
				.paymentId(payment.getPaymentId())
				.storeId(payment.getStoreId())
				.channelKey(payment.getChannelKey())
				.orderName(payment.getOrderName())
				.paymentAmount(payment.getPaymentAmount())
				.currency(payment.getCurrency())
				.payMethod(payment.getPayMethod().name())
				.pgProvider(payment.getPgProvider())
				.paymentStatus(payment.getPaymentStatus().name())
				.approvedAt(payment.getApprovedAt())
				.canceledAt(payment.getCanceledAt())
				.refundAmount(payment.getRefundAmount())
				.failReason(payment.getFailReason())
				.rawResponse(payment.getRawResponse())
				.build();
		// entityToDTO()의 핵심:
		// Entity는 DB 중심 구조이고,
		// DTO는 화면이나 API 응답 중심 구조다.
		// 결제 상세 화면은 Payment 엔티티를 그대로 아는 게 아니라
		// JSON으로 변환된 PaymentDTO를 받는다고 생각하면 흐름이 훨씬 잘 잡힌다.
	}

	private PaymentPayMethod parsePayMethod(String payMethod) {
		// parsePayMethod():
		// 프론트가 보낸 문자열("CARD", "BANK_TRANSFER" 등)을
		// 자바 enum 타입 PaymentPayMethod로 바꾼다.
		//
		// valueOf(...)는 enum이 제공하는 메서드다.
		// 입력값: enum 이름과 같은 문자열
		// 반환값: 대응되는 enum 상수
		// 왜 여기서 쓰나:
		// DB와 서비스 로직은 문자열보다 enum으로 다루는 편이 더 안전하기 때문이다.
		try {
			return PaymentPayMethod.valueOf(payMethod);
			// valueOf(...)는 enum 타입이 제공하는 정적 메서드다.
			// 입력값: "CARD"처럼 enum 이름과 같은 문자열
			// 반환값: PaymentPayMethod.CARD 같은 실제 enum 값
			// 초보자 때 여기서 자주 막히는 이유는
			// "문자열인데 왜 enum이 되지?" 하는 지점 때문이다.
			// 쉽게 말하면 "문자열 표기를 enum 상수로 번역하는 메서드"라고 생각하면 된다.
		} catch (IllegalArgumentException | NullPointerException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 결제 수단입니다. payMethod=" + payMethod);
		}
	}
}
