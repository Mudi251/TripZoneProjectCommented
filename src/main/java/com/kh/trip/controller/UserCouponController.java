package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.UserCouponDTO;
import com.kh.trip.service.UserCouponService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;



@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/usercoupon")
public class UserCouponController {
	// UserCouponController:
	// 실제 사용자에게 쿠폰을 발급하고, 보유 쿠폰 목록을 보여주는 입구다.
	// 쿠폰 원본 정책과 사용자 보유 쿠폰이 다르다는 감각을 익히기 좋은 컨트롤러다.
	//
	// 여기서 꼭 잡아야 할 큰 그림은 이거다.
	// Coupon은 "쿠폰 정책 원본"에 가깝고,
	// UserCoupon은 "어느 사용자에게 실제로 발급된 쿠폰 인스턴스"에 가깝다.
	// 초보자는 이 둘을 하나로 합치고 싶어질 수 있는데,
	// 그렇게 하면 발급일, 사용일, 상태 같은 사용자별 정보가 금방 꼬인다.
	private final UserCouponService service;
	
	@PostMapping("/")
	public Map<String, Long> save(@RequestBody UserCouponDTO userCouponDTO) {
		// 발급 요청:
		// 프론트가 유저 번호와 쿠폰 번호를 보내면, 서비스가 실제 발급 가능 여부를 검증한다.
		// @RequestBody 덕분에 JSON 본문 값이 userCouponDTO라는 자바 객체에 담겨 들어온다.
		// 여기서 DTO를 쓰는 이유도 중요하다.
		// 쿠폰 발급 화면은 "유저 번호"와 "쿠폰 번호" 정도만 알면 되는데,
		// 엔티티 전체를 그대로 받을 이유는 거의 없다.
		log.info("save() userCouponDTO = " + userCouponDTO);
		Long ucno = service.save(userCouponDTO);
		// Map.of("userCouponNo", ucno)는
		// "발급 결과로 새 userCoupon 번호만 간단히 알려주자"는 의도로 자주 쓰는 패턴이다.
		// 이런 작은 성공 응답은 프론트가 토스트 메시지를 띄우거나 목록을 다시 불러올 때 꽤 유용하다.
		return Map.of("userCouponNo", ucno);
	}
	
	@GetMapping("/list/{uno}")
	public PageResponseDTO<UserCouponDTO> findAll(@PathVariable(name = "uno") Long userNo , PageRequestDTO pageRequestDTO) {
		// "누구의 쿠폰인지"는 경로로 받고,
		// "몇 페이지를 볼지"는 pageRequestDTO로 받는 패턴이다.
		// PathVariable과 PageRequestDTO가 함께 들어오는 구조는 처음엔 조금 낯설 수 있다.
		// 그런데 실무에선 정말 자주 본다.
		// "대상 식별자"는 URL에서 받고,
		// "페이지/검색/정렬 조건"은 별도 요청 객체나 쿼리스트링으로 받는 식이다.
		log.info("findAll() = " + pageRequestDTO);
		return service.findAll(userNo, pageRequestDTO);
	}
}
