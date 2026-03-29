package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.trip.dto.MypageDTO;
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.service.MypageService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/mypage")
@RequiredArgsConstructor
public class MypageController {
	// @RestController:
	// 이 클래스의 메서드들은 JSP 화면을 반환하는 것이 아니라
	// JSON 데이터를 바로 응답으로 내보내는 REST API 컨트롤러라는 뜻이다.
	//
	// @RequestMapping("/api/mypage"):
	// 이 클래스 안의 모든 API 주소 앞에는 공통으로 /api/mypage가 붙는다.
	// 예: getHome() -> /api/mypage/home
	//
	// 마이페이지 컨트롤러는 초보자 입장에서 꽤 좋은 공부 포인트다.
	// 왜냐하면 "회원 1명의 여러 데이터를 한 화면에 모아 보여주는" 구조가 여기 잘 드러나기 때문이다.
	// 실제 마이페이지는 보통
	// - 회원 기본 정보
	// - 예약 목록
	// - 쿠폰
	// - 마일리지
	// - 결제
	// - 위시리스트
	// 처럼 서로 다른 테이블의 데이터를 한 화면에서 보여준다.
	//
	// 그래서 이 컨트롤러를 읽을 때는
	// "요청은 한 번인데, 서비스 안에서는 왜 여러 Repository를 같이 쓰게 되는가?"
	// 를 같이 떠올리면 감이 빨리 온다.

	// 컨트롤러는 URL 요청을 받는 입구다.
	// 실제 비즈니스 로직은 서비스로 넘기고, 여기서는 요청/응답 연결에 집중한다.
	private final MypageService mypageService;

	@GetMapping("/home")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.HomeResponse getHome(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 요청 흐름:
		// 프론트 -> GET /api/mypage/home -> 이 메서드 실행
		//
		// @AuthenticationPrincipal:
		// JwtAuthenticationFilter가 SecurityContext에 넣어둔 로그인 사용자 정보를
		// 컨트롤러 매개변수로 꺼내오는 스프링 기능이다.
		//
		// 반환 타입 HomeResponse:
		// 이 메서드는 화면에 필요한 홈 요약 데이터를 DTO에 담아 JSON으로 돌려준다.
		// principal 안에는 JWT 필터가 넣어둔 현재 로그인 사용자 정보가 들어 있다.
		// 여기서 userNo를 꺼내 "누구의 마이페이지인지" 서비스에 전달한다.
		//
		// 처음 보면 "왜 /home인데도 userNo를 URL로 안 받지?" 싶을 수 있다.
		// 여기선 현재 로그인한 사람 자신의 정보만 보여주면 되기 때문에,
		// URL로 userNo를 다시 받기보다 principal 안의 userNo를 쓰는 편이 더 자연스럽다.
		// 실무에서도 /me, /profile, /mypage 같은 API는 이런 패턴을 정말 자주 쓴다.
		return mypageService.getHome(requirePrincipal(principal).getUserNo());
	}

	@GetMapping("/profile")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.ProfileResponse getProfile(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 프로필 화면도 결국은 "현재 로그인한 사람" 기준 기능이다.
		// 그래서 userNo를 직접 URL에 노출하기보다 principal에서 꺼내오는 구조가 더 안전하고 덜 번거롭다.
		return mypageService.getProfile(requirePrincipal(principal).getUserNo());
	}

	@GetMapping("/bookings")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.BookingResponse getBookings(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 마이페이지 예약 탭이 호출하는 API라고 생각하면 편하다.
		// 프론트는 이 응답을 받아 예약 카드 목록이나 상태 배지를 렌더링한다.
		return mypageService.getBookings(requirePrincipal(principal).getUserNo());
	}

	@PostMapping("/bookings")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.BookingCreatedResponse createBooking(
			@AuthenticationPrincipal AuthUserPrincipal principal,
			@Valid @RequestBody MypageDTO.BookingCreateRequest request) {
		// 매개변수 의미:
		// principal -> "누가 예약하는가?"
		// request   -> "어떤 객실을 어떤 날짜로 예약하는가?"
		//
		// BookingCreateRequest 안에는 프론트가 보낸 JSON 값이 들어온다.
		// 예: roomNo, checkInDate, checkOutDate, guestCount, userCouponNo
		//
		// 반환값 BookingCreatedResponse는
		// 예약 생성이 끝난 뒤 프론트가 즉시 보여줄 bookingNo, 상태, 금액 등을 담는다.
		// @RequestBody는 프론트 JSON을 DTO 객체로 바꿔준다.
		// @Valid는 DTO에 붙은 검증 어노테이션(@NotNull, @Positive)을 실행한다.
		//
		// 초보자 때 여기서 많이 하는 실수가 하나 있다.
		// "컨트롤러에서 roomNo, 날짜, 가격 계산까지 다 하면 안 되나?" 하고 생각하는 경우다.
		// 그런데 예약은 충돌 검사, 쿠폰 적용, 금액 계산, 상태 저장이 다 얽혀 있어서
		// 이런 걸 컨트롤러에 두기 시작하면 금방 읽기 힘들고 테스트도 어려워진다.
		// 그래서 컨트롤러는 입력 연결만 하고, 실제 일은 서비스에 맡기는 습관이 정말 중요하다.
		return mypageService.createBooking(requirePrincipal(principal).getUserNo(), request);
	}

	@GetMapping("/coupons")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.CouponResponse getCoupons(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 회원이 보유한 쿠폰 목록/요약을 보는 API다.
		// 이 응답은 UserCoupon 엔티티 원본을 그대로 주기보다, 화면에 필요한 필드만 담은 DTO 구조로 내려갈 가능성이 크다.
		return mypageService.getCoupons(requirePrincipal(principal).getUserNo());
	}

	@GetMapping("/mileage")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.MileageResponse getMileage(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 마일리지는 총액 하나만 보여주면 끝나는 기능이 아니라,
		// 적립/사용/만료 이력까지 같이 보여주는 경우가 많아서 DTO 조립 감각을 익히기 좋다.
		return mypageService.getMileage(requirePrincipal(principal).getUserNo());
	}

	@GetMapping("/payments")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.PaymentResponse getPayments(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 결제 내역 탭에서 주로 쓰는 API다.
		// 예약 정보와 결제 정보가 같이 보이는 화면이 많아서, 서비스 안에서 두 엔티티를 엮는 흐름을 떠올리면 좋다.
		return mypageService.getPayments(requirePrincipal(principal).getUserNo());
	}

	@GetMapping("/wishlist")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.WishlistResponse getWishlist(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 위시리스트도 사실은 WishList 엔티티 하나만 보면 안 되고,
		// 숙소 이름, 주소, 이미지 같은 값을 같이 보여줘야 해서 연관 데이터 감각을 잡기 좋은 API다.
		return mypageService.getWishlist(requirePrincipal(principal).getUserNo());
	}

	@GetMapping("/inquiries")
//	@PreAuthorize("hasRole('USER')")
	public MypageDTO.InquiryResponse getInquiries(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// 문의 목록도 "현재 로그인한 사람의 데이터만" 보여주는 기능이라 principal 기반 패턴이 그대로 반복된다.
		return mypageService.getInquiries(requirePrincipal(principal).getUserNo());
	}

	private AuthUserPrincipal requirePrincipal(AuthUserPrincipal principal) {
		// principal이 null이면 "로그인하지 않은 요청"이므로 401을 반환한다.
		// 즉, 로그인 안 한 사용자가 마이페이지 API를 호출했을 때
		// 서비스까지 가지 않고 여기서 먼저 차단하는 안전장치다.
		if (principal == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인 후 이용 가능합니다.");
		}
		// 이런 작은 보호 메서드는 처음엔 별거 아닌 것처럼 보일 수 있다.
		// 그런데 실무에서는 null 체크를 메서드마다 흩뿌리기 시작하면 코드가 금방 지저분해진다.
		// 그래서 공통 방어 로직은 이렇게 한 군데 모아 두는 습관이 꽤 중요하다.
		return principal;
	}
}
