package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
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
import com.kh.trip.domain.MemberGrade;
import com.kh.trip.domain.MileageHistory;
import com.kh.trip.domain.Payment;
import com.kh.trip.domain.Room;
import com.kh.trip.domain.User;
import com.kh.trip.domain.UserCoupon;
import com.kh.trip.domain.enums.BookingStatus;
import com.kh.trip.domain.enums.CouponStatus;
import com.kh.trip.domain.enums.DiscountType;
import com.kh.trip.domain.enums.MemberGradeName;
import com.kh.trip.domain.enums.MileageChangeType;
import com.kh.trip.domain.enums.MileageStatus;
import com.kh.trip.domain.enums.RoomStatus;
import com.kh.trip.dto.BookingDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.repository.BookingRepository;
import com.kh.trip.repository.MemberGradeRepository;
import com.kh.trip.repository.MileageHistoryRepository;
import com.kh.trip.repository.PaymentRepository;
import com.kh.trip.repository.RoomRepository;
import com.kh.trip.repository.UserCouponRepository;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class BookingServiceImpl implements BookingService {
	// BookingServiceImpl:
	// 예약 생성, 조회, 취소, 완료 처리를 담당하는 핵심 서비스다.
	//
	// 큰그림으로 보면
	// 프론트 예약 요청
	// -> Controller
	// -> BookingServiceImpl
	// -> User / Room / UserCoupon / Payment / MileageHistory / MemberGrade
	// 순서로 여러 데이터를 엮어 처리한다.
	//
	// 그래서 이 파일은 "예약 한 건 저장"만 보는 게 아니라,
	// 객실 상태, 쿠폰 사용, 결제, 마일리지 적립, 회원 등급까지 함께 읽어야 제대로 이해된다.

	// 이미 있는 결제 취소 로직을 그대로 사용하려고 주입한 service
	private final PaymentService paymentService;

	private final BookingRepository repository;
	private final UserCouponRepository userCouponRepository;
	private final UserRepository userRepository;
	private final RoomRepository roomRepository;
	private final PaymentRepository paymentRepository;
	private final MileageHistoryRepository mileageHistoryRepository;
	private final MemberGradeRepository memberGradeRepository;

	@Override
	public Long save(BookingDTO bookingDTO) {
		// save(bookingDTO):
		// 프론트가 보낸 예약 요청 DTO를 받아 실제 Booking 엔티티를 저장한다.
		// 반환값 Long은 저장된 예약 번호다.

		User user = userRepository.findById(bookingDTO.getUserNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원 정보입니다."));

		Room room = roomRepository.findById(bookingDTO.getRoomNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 객실 정보입니다."));
		// bookingDTO 안에는 userNo, roomNo 같은 숫자만 들어 있지만,
		// 실제 예약 엔티티는 User, Room 객체와 연결되어야 하므로 여기서 다시 실제 엔티티를 찾는다.
		// DTO -> Entity 조립이 서비스에서 반복되는 대표적인 이유가 바로 이런 관계 때문이다.

		if (room.getStatus().equals(RoomStatus.UNAVAILABLE))
			throw new IllegalArgumentException("예약이 불가한 방입니다.");
		// 이런 백엔드 검증이 중요한 이유:
		// 프론트에서 버튼을 막아도, API를 직접 호출하면 잘못된 요청이 들어올 수 있다.
		// 초보 때는 프론트 검증만 믿기 쉬운데, 실무에서는 백엔드 최종 검증이 거의 필수다.
		// 이 감각은 꼭 남겨두는 게 좋다.
		// "프론트가 막아주니까 괜찮겠지"는 실무에서 정말 자주 사고 나는 생각이다.

		// 숙박 일수 계산 (체크아웃 날짜 - 체크인 날짜)
		Long daysBetween = ChronoUnit.DAYS.between(bookingDTO.getCheckInDate().toLocalDate(),
				bookingDTO.getCheckOutDate().toLocalDate());
		// ChronoUnit.DAYS.between(a, b)는 자바 시간 API 메서드다.
		// 입력값으로 시작 날짜와 끝 날짜를 받고,
		// 반환값으로 두 날짜 사이 차이(여기서는 숙박 일수)를 준다.
		// 예약/결제 시스템에서 숙박 일수 계산은 정말 자주 나오니 익숙해지는 게 좋다.
		Long roomPrice = room.getPricePerNight() * daysBetween;
		Long totalPrice = roomPrice;
		Long discountAmount = 0L;
		// roomPrice / totalPrice / discountAmount를 따로 들고 가는 이유:
		// 결제 화면, 영수증, 마이페이지에서
		// "원래 금액 / 할인액 / 최종 결제금액"을 각각 보여주는 경우가 많기 때문이다.
		// 초보자 때는 변수 많아 보이면 줄이고 싶어질 수 있는데,
		// 이런 중간 값을 따로 두면 계산 흐름이 눈에 보이고 디버깅도 훨씬 쉬워진다.

		UserCoupon userCoupon = null;
		if (bookingDTO.getUserCouponNo() != null) {
			userCoupon = userCouponRepository.findById(bookingDTO.getUserCouponNo())
					.orElseThrow(() -> new IllegalArgumentException("회원이 갖고 있지 않는 쿠폰번호입니다."));
			if (!userCoupon.getStatus().equals(CouponStatus.ACTIVE))
				throw new IllegalArgumentException("사용불가한 쿠폰입니다.");

			// enum에서 만든 로직 사용
			DiscountType type = userCoupon.getCoupon().getDiscountType();
			Long discountValue = userCoupon.getCoupon().getDiscountValue();
			// enum이 계산 메서드를 직접 갖고 있는 예시다.
			// 이런 구조 덕분에 서비스는 "할인 종류가 뭐냐"를 묻고 분기만 시작하는 게 아니라,
			// 타입에게 계산을 맡기는 식으로 코드를 조금 더 깔끔하게 유지할 수 있다.
			// 이런 설계는 객체지향 감각을 익히기에도 좋다.
			// "무엇을 할지 아는 타입에게 일을 맡긴다"는 느낌으로 읽어보면 도움이 된다.

			totalPrice = type.calculate(roomPrice, discountValue);

			// 0원 미만으로 떨어지는 것을 방지하는 안전장치
			if (totalPrice < 0)
				totalPrice = 0L;

			discountAmount = roomPrice - totalPrice;
		}

		Booking booking = Booking.builder().user(user).userCoupon(userCoupon).room(room)
				.checkInDate(bookingDTO.getCheckInDate()).checkOutDate(bookingDTO.getCheckOutDate())
				.guestCount(bookingDTO.getGuestCount()).pricePerNight(Long.valueOf(room.getPricePerNight()))
				.discountAmount(discountAmount).totalPrice(totalPrice).status(BookingStatus.PENDING).build();
		Long bookingNo = repository.save(booking).getBookingNo();
		// 예약이 저장된 직후에는 연쇄 처리도 이어진다.
		// 객실 상태 변경, 쿠폰 사용 처리 같은 게 바로 이어지기 때문에
		// save 한 줄로 끝나는 기능이 아니라는 점을 기억하는 게 중요하다.
		// 실무에서는 오히려 이런 "저장 뒤 후속 처리"가 더 중요할 때가 많다.

		room.changeStatus(RoomStatus.UNAVAILABLE);
		roomRepository.save(room);
		// 이 부분을 빼먹으면 오버부킹 사고가 나기 쉽다.
		// 예약 시스템에서 "남은 방 수/상태 반영"은 생각보다 치명적인 포인트다.
		if (userCoupon != null) {
			userCoupon.changeUsedAt(LocalDateTime.now());
			userCoupon.changeStatus(CouponStatus.USED);
		}
		// 이 메서드 전체를 보면 예약 기능이 왜 어려운지 감이 온다.
		// 저장 하나처럼 보여도 실제론 회원, 객실, 쿠폰, 가격, 상태가 다 같이 맞아야 하기 때문이다.
		// 여기서 userCouponRepository.save(...)를 직접 안 부르더라도,
		// 영속성 컨텍스트 안에서 엔티티 상태가 추적되면 커밋 시 반영될 수 있다.
		// 이런 건 JPA를 배우면서 한 번 꼭 부딪히는 포인트라 천천히 익혀도 괜찮다.
		return bookingNo;
	}

	@Override
	public BookingDTO findById(Long bookingNo) {
		return entityToDTO(bookingNo);
	}

	@Override
	public PageResponseDTO<BookingDTO> findByUserId(Long userNo, PageRequestDTO pageRequestDTO) {
		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("bookingNo").descending());

		Page<Booking> result = repository.findByUserId(userNo, pageable);

		List<BookingDTO> dtoList = entityToDTO(result);
		// 여기서도 결국 Page<Booking>을 바로 프론트로 주지 않고 BookingDTO 목록으로 다시 바꾼다.
		// 화면에는 예약 엔티티 전체보다 숙소명/객실명/금액/상태 같은 요약 정보가 더 중요하기 때문이다.

		return PageResponseDTO.<BookingDTO>withAll().dtoList(dtoList).pageRequestDTO(pageRequestDTO)
				.totalCount(result.getTotalElements()).build();
	}

	@Override
	public PageResponseDTO<BookingDTO> findByHostNo(Long hostNo, PageRequestDTO pageRequestDTO) {
		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("bookingNo").descending());

		Page<Booking> result = repository.findByHostNo(hostNo, pageable);

		List<BookingDTO> dtoList = entityToDTO(result);

		return PageResponseDTO.<BookingDTO>withAll().dtoList(dtoList).pageRequestDTO(pageRequestDTO)
				.totalCount(result.getTotalElements()).build();
	}

	@Override
	public void cancelBooking(Long bookingNo) {
		// cancelBooking(bookingNo):
		// 예약 상태에 따라 처리 흐름이 달라진다.
		// PENDING이면 단순 취소,
		// CONFIRMED면 결제 취소까지 연결,
		// COMPLETED면 취소 불가.
		// 이런 상태별 분기야말로 서비스 계층에서 가장 많이 보게 되는 패턴 중 하나다.
		// 초보자 때는 if가 많으면 복잡해 보여서 싫을 수 있는데,
		// 실제 업무 규칙은 이런 상태 분기에서 드러나는 경우가 정말 많다.
		Booking booking = repository.findById(bookingNo).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 예약입니다. bookingNo=" + bookingNo));

		if (booking.getStatus() == BookingStatus.CANCELED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 취소된 예약입니다. bookingNo=" + bookingNo);
		}

		if (booking.getStatus() == BookingStatus.COMPLETED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "숙박 완료된 예약은 취소할 수 없습니다. bookingNo=" + bookingNo);
		}

		if (booking.getStatus() == BookingStatus.CONFIRMED) {
			// 결제까지 끝난 예약이면 예약만 취소하면 안 된다.
			// 결제 환불까지 같이 맞물려야 데이터가 안 꼬인다.
			Payment payment = paymentRepository.findFirstByBooking_BookingNoOrderByPaymentNoDesc(bookingNo)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
							"예약에 대한 결제 정보가 없습니다. bookingNo=" + bookingNo));

			paymentService.cancel(payment.getPaymentNo(), booking.getUser().getUserNo());
			return;
			// 여기서 return 하는 이유는, 이후 PENDING 취소 로직까지 중복 실행되지 않게 하기 위해서다.
			// 이런 조기 종료(return)는 분기 흐름을 읽을 때 꼭 눈여겨보면 좋다.
		}

		if (booking.getStatus() == BookingStatus.PENDING) {
			booking.cancel();
			repository.save(booking);

			Room room = roomRepository.findById(booking.getRoom().getRoomNo())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "객실을 찾을 수 없습니다."));
			room.changeStatus(RoomStatus.AVAILABLE);
			roomRepository.save(room);
		}

	}

	public List<BookingDTO> entityToDTO(Page<Booking> result) {
		// Entity -> DTO 변환:
		// Booking 엔티티를 그대로 프론트로 보내지 않고,
		// 연관객체(Room, Lodging)에서 필요한 값까지 꺼내 BookingDTO로 다시 포장한다.
		// DTO가 왜 필요한지 가장 잘 느껴지는 구간 중 하나다.
		// 예약 화면은 roomNo 숫자만 필요한 게 아니라 숙소명, 객실명, 상태 라벨 같은 화면용 정보가 필요하기 때문이다.
		return result.getContent().stream().map(booking -> BookingDTO.builder().bookingNo(booking.getBookingNo())
				.userNo(booking.getUser().getUserNo()).roomNo(booking.getRoom().getRoomNo())
				.lodgingName(booking.getRoom().getLodging().getLodgingName())
				.userCouponNo(booking.getUserCoupon() != null ? booking.getUserCoupon().getUserCouponNo() : null)
				.roomName(booking.getRoom().getRoomName()).checkInDate(booking.getCheckInDate())
				.checkOutDate(booking.getCheckOutDate()).guestCount(booking.getGuestCount())
				.pricePerNight(booking.getPricePerNight()).discountAmount(booking.getDiscountAmount())
				.totalPrice(booking.getTotalPrice()).status(booking.getStatus())
				.requestMessage(booking.getRequestMessage()).regDate(booking.getRegDate()).build())
				.collect(Collectors.toList());
	}

	public BookingDTO entityToDTO(Long bookingNo) {
		Optional<Booking> result = repository.findById(bookingNo);
		Booking booking = result.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 예약번호입니다."));
		return BookingDTO.builder().bookingNo(booking.getBookingNo()).userNo(booking.getUser().getUserNo())
				.roomNo(booking.getRoom().getRoomNo()).lodgingName(booking.getRoom().getLodging().getLodgingName())
				.userCouponNo(booking.getUserCoupon() != null ? booking.getUserCoupon().getUserCouponNo() : null)
				.roomName(booking.getRoom().getRoomName()).checkInDate(booking.getCheckInDate())
				.checkOutDate(booking.getCheckOutDate()).guestCount(booking.getGuestCount())
				.pricePerNight(booking.getPricePerNight()).discountAmount(booking.getDiscountAmount())
				.totalPrice(booking.getTotalPrice()).status(booking.getStatus())
				.requestMessage(booking.getRequestMessage()).regDate(booking.getRegDate()).build();
	}

	@Override
	public void complete(Long bookingNo) {
		// complete(bookingNo):
		// 숙박 완료 처리는 생각보다 큰 작업이다.
		// 단순 상태 변경이 아니라
		// - 결제 확인
		// - 중복 적립 방지
		// - 마일리지 적립
		// - 누적 결제금액 증가
		// - 숙박 횟수 증가
		// - 등급 재산정
		// 까지 연쇄적으로 이어진다.
		Booking booking = repository.findById(bookingNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 예약입니다."));

		if (booking.getStatus() == BookingStatus.COMPLETED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 숙박 완료된 예약입니다.");
		}

		if (booking.getStatus() == BookingStatus.CANCELED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "취소된 예약은 완료 처리할 수 없습니다.");
		}

		if (booking.getStatus() != BookingStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "예약 확정 상태만 숙박 완료 처리할 수 있습니다.");
		}
		Payment payment = paymentRepository.findFirstByBooking_BookingNoOrderByPaymentNoDesc(bookingNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예약에 대한 결제 정보가 없습니다."));
		// 숙박 완료는 결제와도 연결된다.
		// 돈이 실제 결제된 예약인지 확인해야 마일리지 적립 같은 후속 로직도 정당해진다.

		boolean alreadyEarned = mileageHistoryRepository.existsByPayment_PaymentNoAndChangeTypeAndStatus(
				payment.getPaymentNo(), MileageChangeType.EARN, MileageStatus.NORMAL);
		// 이런 중복 적립 방지 체크를 빼먹으면
		// 스케줄러 재실행이나 API 재호출 때 마일리지가 두 번 쌓이는 사고가 날 수 있다.
		if (alreadyEarned) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 적립 처리된 예약입니다.");
		}

		booking.complete();

		User user = booking.getUser();
		user.addTotalSpent(payment.getPaymentAmount());
		user.addStayCount(1L);

		Long earnedMileage = payment.getPaymentAmount() / 100;
		user.addMileage(earnedMileage);

		MileageHistory mileageHistory = MileageHistory.builder().user(user).booking(booking).payment(payment)
				.changeType(MileageChangeType.EARN).changeAmount(earnedMileage).balanceAfter(user.getMileage())
				.reason("숙박 완료 마일리지 적립").status(MileageStatus.NORMAL).build();

		mileageHistoryRepository.save(mileageHistory);
		updateMemberGrade(user);
		userRepository.save(user);
		repository.save(booking);
		// 여기까지 보면 complete()는 단순 상태 변경이 아니라,
		// 사실상 "정산 마무리"에 가까운 서비스 메서드라는 걸 느끼면 좋다.
	}

	private void updateMemberGrade(User user) {
		// 등급 재평가 로직을 별도 메서드로 뺀 이유:
		// complete() 안에 전부 몰아넣으면 읽기가 너무 무거워진다.
		// 실무에서는 이런 "의미 있는 하위 작업"을 메서드로 빼는 습관이 꽤 중요하다.
		MemberGradeName gradeName;
		if (user.getTotalSpent() >= 3000000 || user.getStayCount() >= 30) {
			gradeName = MemberGradeName.BLACK;
		} else if (user.getTotalSpent() >= 1500000 || user.getStayCount() >= 15) {
			gradeName = MemberGradeName.GOLD;
		} else if (user.getTotalSpent() >= 500000 || user.getStayCount() >= 5) {
			gradeName = MemberGradeName.SILVER;
		} else {
			gradeName = MemberGradeName.BASIC;
		}

		Optional<MemberGrade> result = memberGradeRepository.findByGradeName(gradeName);
		MemberGrade memberGrade = result
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "등급 정보가 없습니다."));

		user.changeMemberGrade(memberGrade);
	}

}
