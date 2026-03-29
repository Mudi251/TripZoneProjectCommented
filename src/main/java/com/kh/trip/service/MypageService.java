package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import com.kh.trip.dto.MypageDTO;

public interface MypageService {

	// getHome(...)은 마이페이지 첫 화면에 필요한 요약 정보를 모아서 돌려주는 메서드다.
	// 입력값은 userNo 하나지만, 실제로는 예약/결제/쿠폰/찜 같은 여러 데이터를 함께 엮을 수 있다.
	// 그래서 "입력은 간단한데 내부 로직은 복잡할 수 있다"는 감각을 여기서 익혀 두면 좋다.
	MypageDTO.HomeResponse getHome(Long userNo);

	// getProfile(...)은 현재 사용자의 프로필 화면용 데이터를 반환한다.
	// Entity를 그대로 보내는 게 아니라 ProfileResponse DTO로 바꿔 보내는 이유는
	// 화면에 필요한 값만 안전하게 정리해서 주기 위해서다.
	MypageDTO.ProfileResponse getProfile(Long userNo);

	// getBookings(...)은 사용자의 예약 목록 화면용 응답을 만든다.
	// 이름만 보면 예약 목록 하나 가져오는 것 같지만,
	// 실제 구현에서는 상태값, 날짜, 숙소 정보, 가격 같은 걸 화면용으로 다시 조립하게 된다.
	MypageDTO.BookingResponse getBookings(Long userNo);

	// createBooking(...)은 마이페이지 흐름 안에서 예약을 새로 만드는 메서드다.
	// 입력값:
	// - userNo: 누가 예약하는지
	// - BookingCreateRequest: 어떤 방을 언제 몇 명이 예약하는지
	// 반환값:
	// - BookingCreatedResponse: 생성 결과를 화면에 알려 줄 응답
	//
	// 예약 생성은 실무에서 실수 포인트가 정말 많다.
	// 날짜 겹침, 방 상태, 가격 계산, 쿠폰/마일리지 적용, 동시성 문제가 같이 붙을 수 있어서
	// 이런 메서드는 "이름은 짧아도 중요한 업무 메서드"라고 생각하는 편이 좋다.
	MypageDTO.BookingCreatedResponse createBooking(Long userNo, MypageDTO.BookingCreateRequest request);

	// getCoupons(...)은 쿠폰 목록을 화면용 응답으로 만든다.
	// 그냥 쿠폰 테이블을 그대로 보여주는 게 아니라,
	// 사용자 입장에서 "지금 쓸 수 있는지", "언제까지인지" 같은 정보가 잘 보이게 다시 정리하는 경우가 많다.
	MypageDTO.CouponResponse getCoupons(Long userNo);

	// getMileage(...)은 마일리지 내역과 요약을 마이페이지에서 보여주기 위한 메서드다.
	// 마일리지는 적립/사용/환불 같은 상태 변화가 얽히기 쉬워서
	// 숫자만 보여주는 게 아니라 "왜 변했는지" 맥락까지 같이 보는 연습이 중요하다.
	MypageDTO.MileageResponse getMileage(Long userNo);

	// getPayments(...)은 결제 목록/결제 요약 화면용 데이터를 만든다.
	// 결제는 보통 Payment 엔티티만 보면 끝나지 않고,
	// Booking, User, 환불 상태 같은 정보와 같이 읽어야 화면이 완성된다.
	MypageDTO.PaymentResponse getPayments(Long userNo);

	// getWishlist(...)은 찜 목록 화면용 응답을 만든다.
	// 위시리스트는 데이터 구조 자체는 단순해 보여도,
	// 결국 화면에서는 숙소 이름, 가격, 상태, 썸네일 같은 부가 정보가 필요해져서
	// 서비스 계층에서 DTO 조립이 꽤 중요해진다.
	MypageDTO.WishlistResponse getWishlist(Long userNo);

	// getInquiries(...)는 문의 목록 화면용 응답을 만든다.
	// 사용자는 "내 문의가 접수인지, 답변완료인지"를 보고 싶어 하기 때문에
	// 상태값(enum)과 날짜, 제목 같은 표시용 데이터가 잘 정리되어야 한다.
	MypageDTO.InquiryResponse getInquiries(Long userNo);
}
