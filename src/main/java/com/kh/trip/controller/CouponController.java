package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.
// [study] CouponController는 쿠폰 등록/조회/수정/삭제 기능의 HTTP 입구다.
// [study] 쿠폰은 화면에선 단순 목록처럼 보이지만, 실제로는 기간, 할인 방식, 상태값이 얽혀 있어서 흐름을 천천히 보는 게 좋다.


import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.CouponDTO;
import com.kh.trip.service.CouponService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RestController
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/api/coupon")
public class CouponController {
	// service는 쿠폰 관련 실제 업무를 처리하는 CouponService다.
	// 쿠폰은 처음엔 "할인율 하나 저장하면 끝 아닌가?" 싶을 수 있다.
	// 그런데 실제로는 기간, 중복 가능 여부, 상태, 할인 방식, 발급 정책이 다 얽혀서
	// 생각보다 금방 복잡해지는 영역이다.
	// 그래서 이 컨트롤러를 읽을 때도 "단순 CRUD처럼 보여도 뒤에는 정책 로직이 숨어 있다"
	// 는 감각을 같이 가져가면 좋다.
	private final CouponService service;
	
	@PostMapping("/")
	public Map<String, Long> save(@RequestBody CouponDTO couponDTO) {
		// save(...)는 프론트가 보낸 CouponDTO를 받아 새 쿠폰을 만든다.
		// 반환값으로 새 쿠폰 번호를 Map에 담아 돌려주는데,
		// 이런 패턴은 "간단한 성공 결과 + 번호"를 줄 때 자주 쓴다.
		// 쿠폰 등록 화면은 보통 할인 방식, 할인값, 시작일, 종료일 같은 필드 몇 개를 입력받는다.
		// 그래서 여기서도 DTO가 잘 어울린다.
		// 프론트가 보내는 값과 백엔드가 실제 저장할 구조 사이를 한 번 완충해 주기 때문이다.
		log.info("couponSave() = "+ couponDTO);
		Long cno = service.save(couponDTO);
		// 이런 응답은 프론트에서 "등록 성공 후 새 쿠폰 번호로 이동" 같은 후속 처리에 쓸 수 있다.
		return Map.of("result",cno);
	}
	
	@GetMapping("/list")
	public List<CouponDTO> findAll() {
		// 전체 쿠폰 목록 조회다.
		// 여기서는 페이지 대신 List를 바로 반환하는 구조인데,
		// 데이터가 많아지면 나중에 Page 구조로 바뀔 가능성도 있다는 점을 같이 생각해 보면 좋다.
		// 실무에선 초반엔 List로 시작했다가,
		// 운영 데이터가 많아지면서 검색/필터/페이징이 뒤늦게 붙는 경우가 정말 많다.
		// 그래서 이런 API를 볼 때도 "나중에 커지면 뭐가 먼저 바뀔까?"를 떠올리는 습관이 좋다.
		log.info("CouponDTOFindAll()");
		// List<CouponDTO>라는 건 쿠폰이 여러 건이라는 뜻이고,
		// DTO라는 건 화면에 맞게 다듬은 데이터 상자라는 뜻이다.
		return service.findAll();
	}
	
	@PatchMapping("/{cno}")
	public Map<String, String> update(@PathVariable(name = "cno") Long couponNo, @RequestBody CouponDTO couponDTO) {
		// update에서는 URL의 couponNo와 요청 본문 DTO를 같이 쓴다.
		// 이런 패턴은 꽤 자주 나오는데,
		// 초보자는 "번호는 URL에서 받고, 실제 수정할 내용은 본문에서 받는구나" 하고 구분해서 보면 훨씬 덜 헷갈린다.
		// 이 패턴은 쿠폰뿐 아니라 회원, 숙소, 객실 수정 같은 곳에서도 거의 반복된다.
		// 그래서 여기서 감을 잡아두면 다른 컨트롤러 읽을 때도 훨씬 편해진다.
		log.info("update() couponNo= " + couponNo);
		couponDTO.setCouponNo(couponNo);
		service.update(couponDTO);
		return Map.of("result","SUCCESS");
	}
	
	@DeleteMapping("/{cno}")
	public Map<String, String> delete(@PathVariable(name = "cno") Long couponNo) {
		// 삭제 결과를 "SUCCESS" 문자열로 감싸 주는 것도 일종의 API 응답 설계다.
		// 실무에서는 상태코드만으로 충분한지, JSON 메시지도 줄지 팀 스타일에 따라 달라질 수 있다.
		// 이런 건 절대 정답 하나가 있는 게 아니라 팀 합의와 일관성이 더 중요하다.
		// 쿠폰 삭제도 실제론 "진짜 삭제"보다 "더 이상 쓰지 못하게 상태만 바꾸기"를 택하는 팀이 많다.
		// 왜냐하면 이미 발급된 사용자 쿠폰과 이력이 엮여 있을 수 있기 때문이다.
		log.info("delete() couponNo = " + couponNo);
		service.delete(couponNo);
		return Map.of("result","SUCCESS");
	}
}
