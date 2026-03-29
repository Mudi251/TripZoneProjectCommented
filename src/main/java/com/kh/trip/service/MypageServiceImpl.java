package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.trip.domain.Booking;
import com.kh.trip.domain.Inquiry;
import com.kh.trip.domain.Lodging;
import com.kh.trip.domain.MileageHistory;
import com.kh.trip.domain.Payment;
import com.kh.trip.domain.Room;
import com.kh.trip.domain.User;
import com.kh.trip.domain.UserAuthProvider;
import com.kh.trip.domain.UserCoupon;
import com.kh.trip.domain.WishList;
import com.kh.trip.domain.enums.BookingStatus;
import com.kh.trip.domain.enums.CouponStatus;
import com.kh.trip.domain.enums.DiscountType;
import com.kh.trip.domain.enums.InquiryStatus;
import com.kh.trip.domain.enums.InquiryType;
import com.kh.trip.domain.enums.MileageChangeType;
import com.kh.trip.domain.enums.PaymentPayMethod;
import com.kh.trip.domain.enums.PaymentStatus;
import com.kh.trip.domain.enums.RoomStatus;
import com.kh.trip.dto.MypageDTO;
import com.kh.trip.repository.BookingRepository;
import com.kh.trip.repository.InquiryRepository;
import com.kh.trip.repository.MileageHistoryRepository;
import com.kh.trip.repository.MypageBookingRepository;
import com.kh.trip.repository.PaymentRepository;
import com.kh.trip.repository.RoomRepository;
import com.kh.trip.repository.UserAuthProviderRepository;
import com.kh.trip.repository.UserCouponRepository;
import com.kh.trip.repository.UserRepository;
import com.kh.trip.repository.WishListRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MypageServiceImpl implements MypageService {
	// 이 서비스는 "마이페이지 화면에 필요한 데이터를 화면 친화적인 DTO로 다시 조립하는 곳"이다.
	// 핵심 포인트:
	// 1. 컨트롤러는 userNo와 요청 DTO를 넘긴다.
	// 2. 서비스는 여러 리포지토리에서 데이터를 모은다.
	// 3. 마지막에 프론트가 바로 쓰기 좋은 MypageDTO.* 형태로 반환한다.
	// 초보자에게 이 파일이 특히 중요한 이유는,
	// "서비스는 단일 테이블 CRUD만 하는 곳이 아니다"라는 걸 가장 강하게 보여주기 때문이다.
	// 마이페이지는 사용자 입장에선 화면 하나처럼 보여도,
	// 백엔드에선 사용자/예약/쿠폰/결제/문의/위시리스트가 다 같이 움직이는 종합 화면에 가깝다.

	// 날짜/숫자 포맷은 화면 문자열을 만들 때 반복 사용되므로 상수로 미리 준비해 둔다.
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd");
	private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");
	private static final DateTimeFormatter SHORT_DATE_FORMAT = DateTimeFormatter.ofPattern("MM.dd");
	private static final NumberFormat NUMBER_FORMAT = NumberFormat.getNumberInstance(Locale.KOREA);

	// 아래 리포지토리들은 "마이페이지 한 화면"을 만들기 위해 도메인별 데이터를 읽는 창구다.
	private final UserRepository userRepository;
	private final UserAuthProviderRepository userAuthProviderRepository;
	private final BookingRepository bookingRepository;
	private final MypageBookingRepository mypageBookingRepository;
	private final UserCouponRepository userCouponRepository;
	private final MileageHistoryRepository mileageHistoryRepository;
	private final PaymentRepository paymentRepository;
	private final RoomRepository roomRepository;
	private final WishListRepository wishListRepository;
	private final InquiryRepository inquiryRepository;

	@Override
	public MypageDTO.HomeResponse getHome(Long userNo) {
		// userNo는 컨트롤러가 principal에서 꺼낸 "현재 로그인 사용자 번호"다.
		// 즉, 이 숫자 하나로 누구의 홈 데이터를 조회할지 결정된다.
		//
		// 여기서는 단일 테이블이 아니라 여러 테이블의 데이터를 모아서
		// 프론트 홈 화면에 필요한 "요약 JSON 한 덩어리"로 합친다.
		// 홈 화면은 한 도메인만 보는 게 아니라,
		// 사용자 + 예약 + 쿠폰 + 결제 + 위시리스트를 한 번에 모아 overview를 만든다.
		User user = getUser(userNo);
		List<Booking> bookings = bookingRepository.findMypageBookings(userNo);
		List<UserCoupon> coupons = userCouponRepository.findMypageCoupons(userNo);
		List<Payment> payments = paymentRepository.findMypagePayments(userNo);
		List<WishList> wishlists = loadWishlistRows(userNo);
		// 여기서 초보자들이 자주 묻는다.
		// "왜 한 메서드에서 repository를 이렇게 여러 개나 호출해요?"
		// 답은 간단하다. 홈 화면이 원래 여러 도메인의 요약판이기 때문이다.
		// 화면이 단순하지 않으면 서비스도 자연스럽게 여러 데이터를 모으게 된다.

		// builder()를 쓰면 화면에 필요한 응답 모양을 단계적으로 조립할 수 있다.
		return MypageDTO.HomeResponse.builder()
				.profileSummary(toProfileSummary(user, userAuthProviderRepository.findByUserNo(userNo)))
				.overview(MypageDTO.Overview.builder()
						.upcomingBookingCount(bookings.stream().filter(this::isUpcomingBooking).count())
						.wishlistCount(wishlists.size())
						.availableCouponCount(coupons.stream().filter(coupon -> resolveCouponStatus(coupon) == CouponStatus.ACTIVE).count())
						.paidCount(payments.stream().filter(payment -> payment.getPaymentStatus() == PaymentStatus.PAID).count())
						.build())
				.menus(defaultMenus())
				.build();
	}

	@Override
	public MypageDTO.ProfileResponse getProfile(Long userNo) {
		// 프로필 화면은 users 테이블만으로 끝나지 않는다.
		// 로그인 방식(LOCAL/KAKAO/NAVER/GOOGLE)은 user_auth_provider 같은 연결 정보도 필요하다.
		// 프로필 화면은 USERS 기본 정보 + USER_AUTH_PROVIDERS 로그인 정보 둘 다 필요하다.
		User user = getUser(userNo);
		List<UserAuthProvider> authProviders = userAuthProviderRepository.findByUserNo(userNo);
		// 로그인 방식은 users 테이블 본체보다
		// user_auth_provider 쪽 정보가 더 중요할 때가 많다.
		// 이런 걸 보면 "한 화면을 만들기 위해 원본 테이블이 둘 이상 필요할 수 있다"는 감각이 생긴다.

		return MypageDTO.ProfileResponse.builder()
				.summary(toProfileSummary(user, authProviders))
				.details(List.of(
						profileDetail("이메일", user.getEmail()),
						profileDetail("전화번호", user.getPhone()),
						profileDetail("로그인 방식", resolveLoginMethod(authProviders)),
						profileDetail("회원 등급", user.getMemberGrade() != null ? user.getMemberGrade().getGradeName().name() : null),
						profileDetail("마케팅 수신", null),
						profileDetail("최근 로그인", resolveLastLoginAt(authProviders))))
				.build();
	}

	@Override
	public MypageDTO.BookingResponse getBookings(Long userNo) {
		// 예약 목록은 "예약 엔티티 그대로" 반환하지 않는다.
		// 프론트 화면이 바로 그릴 수 있도록 숙소명, 객실명, 결제 보기 가능 여부까지 합쳐 DTO로 보낸다.
		// 예약 목록 화면은 예약 자체뿐 아니라 "결제가 연결되어 있는지"도 보여주기 때문에
		// bookings와 payments를 함께 읽는다.
		List<Booking> bookings = bookingRepository.findMypageBookings(userNo);
		List<Payment> payments = paymentRepository.findMypagePayments(userNo);
		// 예약 목록과 결제 목록을 따로 읽는 이유는,
		// 예약 화면에서도 "결제 완료인지 / 결제 보기 버튼을 보여줄지" 같은 판단이 필요하기 때문이다.
		// 이런 식으로 화면 요구사항이 서비스 조회 구조를 바꾸는 경우가 정말 많다.

		return MypageDTO.BookingResponse.builder()
				.summary(MypageDTO.BookingSummary.builder()
						.totalCount(bookings.size())
						.upcomingCount(bookings.stream().filter(this::isUpcomingBooking).count())
						.completedCount(bookings.stream().filter(booking -> booking.getStatus() == BookingStatus.COMPLETED).count())
						.canceledCount(bookings.stream().filter(booking -> booking.getStatus() == BookingStatus.CANCELED).count())
						.build())
				.items(bookings.stream().map(booking -> toBookingItem(booking, payments)).toList())
				.build();
	}

	@Override
	@Transactional
	public MypageDTO.BookingCreatedResponse createBooking(Long userNo, MypageDTO.BookingCreateRequest request) {
		// 예약 생성은 읽기 전용이 아니라 실제 insert가 일어나므로 별도 @Transactional이 필요하다.
		// 이 메서드가 예약 생성 흐름의 핵심이다.
		//
		// 전체 흐름:
		// 1. 로그인 사용자 조회
		// 2. roomNo로 객실 조회
		// 3. 날짜/인원 등 입력값 검증
		// 4. 해당 날짜에 남은 객실 수 검증
		// 5. 쿠폰 검증 및 금액 계산
		// 6. Booking 엔티티 생성 후 save()
		// 7. 결과를 BookingCreatedResponse로 변환해서 컨트롤러에 반환
		User user = getUser(userNo);
		// roomNo는 프론트가 보낸 값이고,
		// 여기서 DB의 실제 Room 엔티티로 바꾸면서 존재 여부를 확인한다.
		Room room = roomRepository.findByRoomNo(request.getRoomNo())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "객실을 찾을 수 없습니다."));

		// 1차 검증: 입력값 자체가 정상인지
		validateBookingRequest(request, room);
		// 2차 검증: 해당 날짜에 실제 예약 가능한 수가 남아 있는지
		validateRoomAvailability(request, room);
		// 이런 식으로 검증을 메서드로 쪼개 두면 읽기가 훨씬 좋아진다.
		// 초보자 때는 한 메서드 안에 if를 다 우겨 넣기 쉬운데,
		// 그러면 나중에 어디서 어떤 검증이 깨졌는지 찾기가 꽤 힘들어진다.

		// ChronoUnit.DAYS.between은 "몇 박인지" 계산할 때 자주 쓰는 표준 방식이다.
		long nights = ChronoUnit.DAYS.between(request.getCheckInDate().toLocalDate(), request.getCheckOutDate().toLocalDate());
		long roomPrice = (long) room.getPricePerNight() * nights;
		long totalPrice = roomPrice;
		long discountAmount = 0L;
		// roomPrice, totalPrice, discountAmount는
		// 최종 결제 금액 계산 과정에서 단계별로 의미를 나누기 위해 따로 둔 변수들이다.
		// roomPrice      -> 할인 전 원래 객실 금액
		// totalPrice     -> 할인 반영 후 최종 금액
		// discountAmount -> 얼마나 할인됐는지

		UserCoupon userCoupon = null;
		if (request.getUserCouponNo() != null) {
			// 사용자가 쿠폰을 선택한 경우에만 추가 조회/검증/할인 계산을 한다.
			userCoupon = userCouponRepository.findById(request.getUserCouponNo())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "쿠폰을 찾을 수 없습니다."));

			if (!userCoupon.getUser().getUserNo().equals(userNo)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "본인 쿠폰만 사용할 수 있습니다.");
			}

			CouponStatus couponStatus = resolveCouponStatus(userCoupon);
			if (couponStatus != CouponStatus.ACTIVE) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사용 가능한 쿠폰이 아닙니다.");
			}

			// DiscountType enum이 할인 계산 공식을 직접 들고 있으므로
			// 서비스는 "어떤 타입인지"만 읽고 calculate()를 호출하면 된다.
			DiscountType discountType = userCoupon.getCoupon().getDiscountType();
			long discountValue = userCoupon.getCoupon().getDiscountValue();
			totalPrice = discountType.calculate(roomPrice, discountValue);
			// calculate(...)는 DiscountType enum이 제공하는 메서드다.
			// 즉 할인 계산 규칙을 service if/else에 전부 쓰지 않고,
			// enum 쪽으로 밀어 넣어서 "타입이 스스로 계산"하게 한 구조다.
			// 이런 건 객체지향적으로 꽤 좋은 연습 포인트다.
			if (totalPrice < 0) {
				totalPrice = 0L;
			}
			discountAmount = roomPrice - totalPrice;
		}

		// 여기서 만들어지는 Booking 객체는 아직 메모리 안에만 있는 상태다.
		// save()를 호출해야 실제 DB insert가 발생한다.
		Booking booking = Booking.builder()
				.user(user)
				.room(room)
				.userCoupon(userCoupon)
				.checkInDate(request.getCheckInDate())
				.checkOutDate(request.getCheckOutDate())
				.guestCount(request.getGuestCount())
				.pricePerNight(Long.valueOf(room.getPricePerNight()))
				.discountAmount(discountAmount)
				.totalPrice(totalPrice)
				.requestMessage(request.getRequestMessage())
				.status(BookingStatus.PENDING)
				.build();
		// 여기까지는 "자바 객체를 메모리에서 조립"한 단계다.
		// 아직 DB에 insert된 것은 아니다.

		Booking savedBooking = mypageBookingRepository.save(booking);
		// save() 이후 savedBooking에는 DB가 채워준 bookingNo, regDate 같은 값이 들어온다.
		// 즉 저장 전 booking과 저장 후 savedBooking은 비슷해 보여도,
		// 저장 후 객체에는 DB가 채운 식별자와 시간 정보가 더 들어있을 수 있다.

		if (userCoupon != null) {
			// 예약 생성과 동시에 사용 쿠폰 상태도 USED로 바꿔 정합성을 맞춘다.
			userCoupon.changeUsedAt(LocalDateTime.now());
			userCoupon.changeStatus(CouponStatus.USED);
		}

		// 프론트가 바로 쓸 수 있게 bookingNo, 화면용 bookingId, 금액 문자열 등을 응답 DTO로 변환한다.
		return MypageDTO.BookingCreatedResponse.builder()
				.bookingNo(savedBooking.getBookingNo())
				.bookingId("B-" + savedBooking.getBookingNo())
				.bookingStatus(savedBooking.getStatus().name())
				.bookingStatusLabel(toBookingStatusLabel(savedBooking.getStatus()))
				.totalPrice(savedBooking.getTotalPrice())
				.amount(formatWon(savedBooking.getTotalPrice()))
				.createdAt(savedBooking.getRegDate())
				.build();
		// 여기서 Entity를 그대로 돌려주지 않고
		// BookingCreatedResponse DTO를 따로 만드는 이유도 다시 떠올려 보면 좋다.
		// 프론트는 booking 전체 컬럼보다 "지금 생성 결과를 보여주는 데 필요한 값"만 있으면 되기 때문이다.
	}

	@Override
	public MypageDTO.CouponResponse getCoupons(Long userNo) {
		// 쿠폰 목록 화면은 "몇 장 있는지" summary와 "각 쿠폰 상세" items를 같이 내려준다.
		List<UserCoupon> coupons = userCouponRepository.findMypageCoupons(userNo);

		return MypageDTO.CouponResponse.builder()
				.summary(MypageDTO.CouponSummary.builder()
						.availableCount(coupons.stream().filter(coupon -> resolveCouponStatus(coupon) == CouponStatus.ACTIVE).count())
						.expiringSoonCount(coupons.stream().filter(this::isExpiringSoonCoupon).count())
						.usedCount(coupons.stream().filter(coupon -> resolveCouponStatus(coupon) == CouponStatus.USED).count())
						.build())
				.items(coupons.stream().map(this::toCouponItem).toList())
				.build();
	}

	@Override
	public MypageDTO.MileageResponse getMileage(Long userNo) {
		// 마일리지는 현재 잔액 + 이번 달 적립/사용 합계 + 이력 목록을 함께 만든다.
		User user = getUser(userNo);
		List<MileageHistory> rows = mileageHistoryRepository.findMypageMileage(userNo);
		YearMonth currentMonth = YearMonth.now();

		return MypageDTO.MileageResponse.builder()
				.summary(MypageDTO.MileageSummary.builder()
						.balance(defaultLong(user.getMileage()))
						.earnedThisMonth(rows.stream()
								.filter(history -> isSameMonth(history.getRegDate(), currentMonth))
								.filter(history -> history.getChangeType() == MileageChangeType.EARN)
								.mapToLong(MileageHistory::getChangeAmount)
								.sum())
						.usedThisMonth(rows.stream()
								.filter(history -> isSameMonth(history.getRegDate(), currentMonth))
								.filter(history -> history.getChangeType() == MileageChangeType.USE)
								.mapToLong(MileageHistory::getChangeAmount)
								.sum())
						.build())
				.items(rows.stream().map(this::toMileageItem).toList())
				.build();
	}

	@Override
	public MypageDTO.PaymentResponse getPayments(Long userNo) {
		// 결제 화면은 Payment 엔티티를 그대로 주지 않고
		// 환불 여부, 문자열 금액, 결제수단 라벨까지 가공해서 내려준다.
		List<MypageDTO.PaymentItem> items = paymentRepository.findMypagePayments(userNo).stream()
				.map(this::toPaymentItem)
				.toList();

		return MypageDTO.PaymentResponse.builder()
				.summary(MypageDTO.PaymentSummary.builder()
						.paymentCount(items.size())
						.paidAmountTotal(items.stream()
								.filter(item -> "PAID".equals(item.getStatus()))
								.mapToLong(MypageDTO.PaymentItem::getPaymentAmount)
								.sum())
						.refundAmountTotal(items.stream()
								.mapToLong(MypageDTO.PaymentItem::getRefundAmount)
								.sum())
						.paidCount(items.stream().filter(item -> "PAID".equals(item.getStatus())).count())
						.refundedCount(items.stream().filter(item -> "REFUNDED".equals(item.getStatus())).count())
						.recentPaidAmount(items.stream().filter(item -> "PAID".equals(item.getStatus())).map(MypageDTO.PaymentItem::getAmount).findFirst().orElse("-"))
						.recentRefundedAmount(items.stream().filter(item -> "REFUNDED".equals(item.getStatus())).map(MypageDTO.PaymentItem::getAmount).findFirst().orElse("-"))
						.build())
				.items(items)
				.build();
	}

	@Override
	public MypageDTO.WishlistResponse getWishlist(Long userNo) {
		// 위시리스트는 Page 결과를 읽더라도 화면에서는 전체 배열 items 형태로 단순화해서 넘긴다.
		return MypageDTO.WishlistResponse.builder()
				.items(loadWishlistRows(userNo).stream().map(this::toWishlistItem).toList())
				.build();
	}

	@Override
	public MypageDTO.InquiryResponse getInquiries(Long userNo) {
		// 문의도 summary + items 구조로 내려주며,
		// 상태 코드는 프론트가 쓰기 쉬운 OPEN/ANSWERED/CLOSED 형태로 변환한다.
		List<MypageDTO.InquiryItem> items = inquiryRepository.findMypageInquiries(userNo).stream()
				.map(this::toInquiryItem)
				.toList();

		return MypageDTO.InquiryResponse.builder()
				.summary(MypageDTO.InquirySummary.builder()
						.openCount(items.stream().filter(item -> "OPEN".equals(item.getStatus())).count())
						.answeredCount(items.stream().filter(item -> "ANSWERED".equals(item.getStatus())).count())
						.closedCount(items.stream().filter(item -> "CLOSED".equals(item.getStatus())).count())
						.build())
				.items(items)
				.build();
	}

	private User getUser(Long userNo) {
		// userNo는 컨트롤러가 principal에서 꺼내 넘긴 값이다.
		// 이 메서드는 서비스 전체에서 공통으로 쓰는 사용자 조회 헬퍼다.
		return userRepository.findById(userNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));
	}

	private void validateBookingRequest(MypageDTO.BookingCreateRequest request, Room room) {
		// 이 메서드는 "입력값 자체가 말이 되는가?"를 검사한다.
		// 예: 체크아웃이 체크인보다 늦어야 한다, 인원 수는 1명 이상이어야 한다.
		if (request.getCheckInDate() == null || request.getCheckOutDate() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "체크인/체크아웃 날짜는 필수입니다.");
		}
		if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "체크아웃 날짜는 체크인 날짜보다 이후여야 합니다.");
		}
		if (request.getCheckInDate().isBefore(LocalDateTime.now())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "과거 날짜로는 예약할 수 없습니다.");
		}
		if (request.getGuestCount() == null || request.getGuestCount() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "투숙 인원은 1명 이상이어야 합니다.");
		}
		if (room.getStatus() != RoomStatus.AVAILABLE) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "예약이 불가한 객실입니다.");
		}
		if (request.getGuestCount() > room.getMaxGuestCount()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "객실 최대 인원을 초과했습니다.");
		}
	}

	private void validateRoomAvailability(MypageDTO.BookingCreateRequest request, Room room) {
		// 이 메서드는 "입력값은 정상인데 실제로 예약 가능한가?"를 검사한다.
		// 즉, 비즈니스 관점의 재고 체크에 가깝다.
		List<BookingStatus> activeStatuses = List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);
		// activeStatuses는 "아직 방을 차지하고 있는 예약 상태" 목록이다.
		// 완료(COMPLETED)나 취소(CANCELED)는 현재 재고를 막지 않으므로 제외한다.
		long overlappingCount = mypageBookingRepository.countOverlappingBookings(
				room.getRoomNo(),
				request.getCheckInDate(),
				request.getCheckOutDate(),
				activeStatuses);

		if (overlappingCount >= room.getRoomCount()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "선택한 날짜에는 예약 가능한 객실이 없습니다.");
		}
	}

	private List<MypageDTO.MenuItem> defaultMenus() {
		// 홈 화면의 카드형 메뉴를 서버에서 기본값으로 내려주는 부분이다.
		// 프론트는 이 리스트를 그대로 돌면서 메뉴 UI를 그릴 수 있다.
		return List.of(
				menu("내 정보 관리", "등급과 회원 정보를 확인하고 수정 흐름을 준비합니다.", "/my/profile"),
				menu("쿠폰 리스트", "보유 쿠폰을 최신순으로 확인합니다.", "/my/coupons"),
				menu("예약 내역", "최신 예약 상태와 후기 작성 흐름을 확인합니다.", "/my/bookings"),
				menu("마일리지 내역", "보유 마일리지와 적립/사용 내역을 확인합니다.", "/my/mileage"),
				menu("위시리스트", "찜한 숙소에서 상세 페이지로 바로 이동합니다.", "/my/wishlist"),
				menu("결제 내역", "숙소 결제와 환불 내역을 최신순으로 봅니다.", "/my/payments"),
				menu("문의센터", "문의 등록, 상세, 수정, 삭제 흐름을 확인합니다.", "/my/inquiries"));
	}

	private MypageDTO.MenuItem menu(String title, String subtitle, String href) {
		return MypageDTO.MenuItem.builder().title(title).subtitle(subtitle).href(href).build();
	}

	private MypageDTO.ProfileSummary toProfileSummary(User user, List<UserAuthProvider> authProviders) {
		return MypageDTO.ProfileSummary.builder()
				.name(user.getUserName())
				.grade(user.getMemberGrade() != null ? user.getMemberGrade().getGradeName().name() : null)
				.gradeHint("누적 마일리지 " + NUMBER_FORMAT.format(defaultLong(user.getMileage())))
				.status("1".equals(user.getEnabled()) ? "활성 회원" : "비활성 회원")
				.joinedAt(user.getRegDate() != null ? DATE_FORMAT.format(user.getRegDate()) + " 가입" : null)
				.build();
	}

	private MypageDTO.ProfileDetail profileDetail(String label, String value) {
		return MypageDTO.ProfileDetail.builder().label(label).value(value).build();
	}

	private MypageDTO.BookingItem toBookingItem(Booking booking, List<Payment> payments) {
		// 엔티티를 화면용 DTO로 바꾸는 대표 예시다.
		// Booking 하나만 보는 게 아니라 room, lodging, payment 연결 여부까지 같이 반영한다.
		// 프론트는 이 DTO 하나만 받아도 예약 카드 하나를 그릴 수 있어야 한다는 관점으로 조립한다.
		Lodging lodging = booking.getRoom().getLodging();
		String bookingCode = "B-" + booking.getBookingNo();
		boolean hasPayment = payments.stream().anyMatch(payment -> payment.getBooking().getBookingNo().equals(booking.getBookingNo()));

		return MypageDTO.BookingItem.builder()
				.bookingId(bookingCode)
				.lodgingId(lodging.getLodgingNo())
				.lodgingName(lodging.getLodgingName())
				.name(lodging.getLodgingName())
				.roomId(booking.getRoom().getRoomNo())
				.roomName(booking.getRoom().getRoomName())
				.checkInDate(formatLocalDate(booking.getCheckInDate()))
				.checkOutDate(formatLocalDate(booking.getCheckOutDate()))
				.stay(formatStay(booking.getCheckInDate(), booking.getCheckOutDate()))
				.guestCount(defaultLong(booking.getGuestCount()))
				.status(booking.getStatus().name())
				.bookingStatus(booking.getStatus().name())
				.bookingStatusLabel(toBookingStatusLabel(booking.getStatus()))
				.bookingAmount(defaultLong(booking.getTotalPrice()))
				.price(formatWon(defaultLong(booking.getTotalPrice())))
				.canCancel(booking.getStatus() == BookingStatus.PENDING || booking.getStatus() == BookingStatus.CONFIRMED)
				.canReview(booking.getStatus() == BookingStatus.COMPLETED)
				.canViewPayment(hasPayment)
				.build();
	}

	private MypageDTO.CouponItem toCouponItem(UserCoupon coupon) {
		CouponStatus status = resolveCouponStatus(coupon);
		return MypageDTO.CouponItem.builder()
				.id(coupon.getUserCouponNo())
				.userCouponId(coupon.getUserCouponNo())
				.couponName(coupon.getCoupon().getCouponName())
				.name(coupon.getCoupon().getCouponName())
				.couponType(coupon.getCoupon().getDiscountType().name())
				.discountValue(defaultLong(coupon.getCoupon().getDiscountValue()))
				.discountLabel(formatDiscount(coupon))
				.status(toCouponStatusLabel(status))
				.statusLabel(toCouponStatusLabel(status))
				.expire(formatCouponExpire(coupon, status))
				.expiredAt(coupon.getCoupon().getEndDate() != null ? DATE_FORMAT.format(coupon.getCoupon().getEndDate()) : null)
				.target(null)
				.appliesTo(null)
				.isUsable(status == CouponStatus.ACTIVE)
				.issuedAt(coupon.getIssuedAt() != null ? DATE_FORMAT.format(coupon.getIssuedAt()) : null)
				.build();
	}

	private MypageDTO.MileageItem toMileageItem(MileageHistory history) {
		boolean minus = history.getChangeType() == MileageChangeType.USE || history.getChangeType() == MileageChangeType.EXPIRE;
		long amount = defaultLong(history.getChangeAmount());
		return MypageDTO.MileageItem.builder()
				.label(history.getReason())
				.amount((minus ? "-" : "+") + NUMBER_FORMAT.format(amount))
				.time(history.getRegDate() != null ? DATE_FORMAT.format(history.getRegDate()) : null)
				.type(toMileageTypeLabel(history.getChangeType()))
				.build();
	}

	private MypageDTO.PaymentItem toPaymentItem(Payment payment) {
		// 결제는 환불 여부에 따라 amount 문자열, 상태 라벨, 상세 문구가 달라진다.
		String status = resolvePaymentStatus(payment);
		return MypageDTO.PaymentItem.builder()
				.paymentId(payment.getPaymentId())
				.bookingId("B-" + payment.getBooking().getBookingNo())
				.bookingNo("B-" + payment.getBooking().getBookingNo())
				.lodgingName(payment.getBooking().getRoom().getLodging().getLodgingName())
				.roomName(payment.getBooking().getRoom().getRoomName())
				.paymentAmount(defaultLong(payment.getPaymentAmount()))
				.refundAmount(defaultLong(payment.getRefundAmount()))
				.amount("REFUNDED".equals(status)
						? "-" + NUMBER_FORMAT.format(defaultLong(payment.getRefundAmount())) + "원"
						: formatWon(defaultLong(payment.getPaymentAmount())))
				.status(status)
				.paymentStatus(status)
				.paymentStatusLabel(toPaymentStatusLabel(status))
				.paymentMethod(payment.getPayMethod() != null ? payment.getPayMethod().name() : null)
				.paymentMethodLabel(toPaymentMethodLabel(payment.getPayMethod()))
				.paidAt(resolvePaymentDate(payment))
				.detail(buildPaymentDetail(payment, status))
				.build();
	}

	private MypageDTO.WishlistItem toWishlistItem(WishList wishList) {
		Lodging lodging = wishList.getLodging();
		return MypageDTO.WishlistItem.builder()
				.lodgingId(lodging.getLodgingNo())
				.name(lodging.getLodgingName())
				.meta(buildWishlistMeta(lodging))
				.price(null)
				.status("찜한 숙소")
				.build();
	}

	private MypageDTO.InquiryItem toInquiryItem(Inquiry inquiry) {
		return MypageDTO.InquiryItem.builder()
				.id(inquiry.getInquiryNo())
				.title(inquiry.getTitle())
				.type(toInquiryType(inquiry.getInquiryType()))
				.status(toInquiryStatus(inquiry.getStatus()))
				.actor("회원")
				.lodging(null)
				.bookingNo(null)
				.updatedAt(inquiry.getUpdDate() != null ? DATE_TIME_FORMAT.format(inquiry.getUpdDate()) : null)
				.preview(inquiry.getContent())
				.build();
	}

	private List<WishList> loadWishlistRows(Long userNo) {
		// Repository는 Page 형태로 가져오지만,
		// 마이페이지에서는 정렬된 전체 리스트가 더 쓰기 좋아서 여기서 재정렬 후 List로 바꾼다.
		// 즉, "DB 조회 방식"과 "프론트가 원하는 응답 모양"이 다를 수 있기 때문에
		// 서비스가 중간에서 한 번 더 가공해 주는 구조다.
		return wishListRepository.findByUserId(userNo, Pageable.unpaged()).getContent().stream()
				.sorted(Comparator.comparing(WishList::getRegDate, Comparator.nullsLast(Comparator.reverseOrder())))
				.toList();
	}

	private boolean isUpcomingBooking(Booking booking) {
		return booking.getStatus() == BookingStatus.PENDING || booking.getStatus() == BookingStatus.CONFIRMED;
	}

	private boolean isSameMonth(LocalDateTime value, YearMonth targetMonth) {
		return value != null && YearMonth.from(value).equals(targetMonth);
	}

	private CouponStatus resolveCouponStatus(UserCoupon coupon) {
		if (coupon.getUsedAt() != null || coupon.getStatus() == CouponStatus.USED) {
			return CouponStatus.USED;
		}
		if (coupon.getCoupon() == null) {
			return coupon.getStatus();
		}
		LocalDateTime now = LocalDateTime.now();
		if (coupon.getCoupon().getEndDate() != null && coupon.getCoupon().getEndDate().isBefore(now)) {
			return CouponStatus.EXPIRED;
		}
		if (coupon.getCoupon().getStatus() == CouponStatus.INACTIVE) {
			return CouponStatus.INACTIVE;
		}
		return CouponStatus.ACTIVE;
	}

	private boolean isExpiringSoonCoupon(UserCoupon coupon) {
		if (resolveCouponStatus(coupon) != CouponStatus.ACTIVE || coupon.getCoupon().getEndDate() == null) {
			return false;
		}
		LocalDateTime now = LocalDateTime.now();
		return !coupon.getCoupon().getEndDate().isBefore(now) && !coupon.getCoupon().getEndDate().isAfter(now.plusDays(7));
	}

	private String resolveLoginMethod(List<UserAuthProvider> authProviders) {
		if (authProviders.isEmpty()) {
			return null;
		}
		return authProviders.stream()
				.map(UserAuthProvider::getProviderCode)
				.distinct()
				.map(this::toProviderLabel)
				.reduce((left, right) -> left + ", " + right)
				.orElse(null);
	}

	private String resolveLastLoginAt(List<UserAuthProvider> authProviders) {
		return authProviders.stream()
				.map(UserAuthProvider::getLastLoginAt)
				.filter(java.util.Objects::nonNull)
				.max(Comparator.naturalOrder())
				.map(DATE_TIME_FORMAT::format)
				.orElse(null);
	}

	private String formatLocalDate(LocalDateTime value) {
		return value != null ? value.toLocalDate().toString() : null;
	}

	private String formatStay(LocalDateTime checkIn, LocalDateTime checkOut) {
		if (checkIn == null || checkOut == null) {
			return null;
		}
		return SHORT_DATE_FORMAT.format(checkIn) + " - " + SHORT_DATE_FORMAT.format(checkOut);
	}

	private String formatWon(long amount) {
		return NUMBER_FORMAT.format(amount) + "원";
	}

	private String formatDiscount(UserCoupon coupon) {
		if ("RATE".equals(coupon.getCoupon().getDiscountType().name())) {
			return coupon.getCoupon().getDiscountValue() + "%";
		}
		return formatWon(defaultLong(coupon.getCoupon().getDiscountValue()));
	}

	private String formatCouponExpire(UserCoupon coupon, CouponStatus status) {
		if (status == CouponStatus.USED) {
			return "사용 완료";
		}
		if (coupon.getCoupon().getEndDate() == null) {
			return null;
		}
		return coupon.getCoupon().getEndDate().format(DateTimeFormatter.ofPattern("MM.dd")) + " 만료";
	}

	private String buildWishlistMeta(Lodging lodging) {
		if (lodging.getRegion() == null && lodging.getAddress() == null) {
			return null;
		}
		if (lodging.getRegion() == null) {
			return lodging.getAddress();
		}
		if (lodging.getAddress() == null) {
			return lodging.getRegion();
		}
		return lodging.getRegion() + " · " + lodging.getAddress();
	}

	private String resolvePaymentStatus(Payment payment) {
		if (payment.getPaymentStatus() == PaymentStatus.REFUNDED || defaultLong(payment.getRefundAmount()) > 0) {
			return "REFUNDED";
		}
		return payment.getPaymentStatus().name();
	}

	private String toBookingStatusLabel(BookingStatus status) {
		return switch (status) {
		case PENDING -> "대기";
		case CONFIRMED -> "확정";
		case CANCELED -> "예약 취소";
		case COMPLETED -> "숙박 완료";
		};
	}

	private String toCouponStatusLabel(CouponStatus status) {
		return switch (status) {
		case ACTIVE -> "사용 가능";
		case USED -> "사용 완료";
		case EXPIRED -> "만료 예정";
		case INACTIVE -> "사용 불가";
		case DELETE -> "삭제";
		};
	}

	private String toMileageTypeLabel(MileageChangeType type) {
		return switch (type) {
		case EARN -> "적립";
		case USE -> "사용";
		case CANCEL_USE -> "사용 복구";
		case EXPIRE -> "만료";
		case ADJUST -> "조정";
		};
	}

	private String toPaymentMethodLabel(PaymentPayMethod method) {
		if (method == null) {
			return null;
		}
		return switch (method) {
		case CARD -> "신용/체크카드";
		case BANK_TRANSFER -> "계좌이체";
		case VIRTUAL_ACCOUNT -> "가상계좌";
		case MOBILE -> "휴대폰 결제";
		case EASY_PAY -> "간편결제";
		};
	}

	private String toPaymentStatusLabel(String status) {
		return switch (status) {
		case "PAID" -> "결제 완료";
		case "REFUNDED" -> "환불 완료";
		case "READY" -> "결제 대기";
		case "FAILED" -> "결제 실패";
		case "CANCELED" -> "결제 취소";
		case "PARTIAL_CANCELED" -> "부분 취소";
		default -> status;
		};
	}

	private String buildPaymentDetail(Payment payment, String status) {
		String method = toPaymentMethodLabel(payment.getPayMethod());
		String date = resolvePaymentDate(payment);
		if ("REFUNDED".equals(status) && method != null && date != null) {
			return method + " 환불 · " + date;
		}
		if (method != null && date != null) {
			return method + " · " + date;
		}
		return method != null ? method : date;
	}

	private String resolvePaymentDate(Payment payment) {
		if (payment.getApprovedAt() != null) {
			return DATE_FORMAT.format(payment.getApprovedAt());
		}
		if (payment.getCanceledAt() != null) {
			return DATE_FORMAT.format(payment.getCanceledAt());
		}
		return payment.getRegDate() != null ? DATE_FORMAT.format(payment.getRegDate()) : null;
	}

	private String toProviderLabel(String providerCode) {
		if (providerCode == null) {
			return null;
		}
		return switch (providerCode.toUpperCase(Locale.ROOT)) {
		case "KAKAO" -> "카카오 간편 로그인";
		case "NAVER" -> "네이버 간편 로그인";
		case "GOOGLE" -> "구글 간편 로그인";
		case "LOCAL" -> "이메일 로그인";
		default -> providerCode;
		};
	}

	private String toInquiryType(InquiryType type) {
		if (type == null) {
			return null;
		}
		return switch (type) {
		case SYSTEM -> "SYSTEM";
		case MANAGEMENT -> "PAYMENT";
		case ETC -> "LODGING";
		};
	}

	private String toInquiryStatus(InquiryStatus status) {
		if (status == null) {
			return null;
		}
		return switch (status) {
		case PENDING -> "OPEN";
		case COMPLETED -> "ANSWERED";
		case DELETE -> "CLOSED";
		};
	}

	private long defaultLong(Long value) {
		return value != null ? value : 0L;
	}
}
