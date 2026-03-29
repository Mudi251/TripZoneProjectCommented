package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.
// [study] InquiryController는 문의 기능의 HTTP 입구다.
// [study] 사용자가 문의를 등록하고, 목록을 보고, 상세를 보고, 수정/삭제할 때 요청이 이쪽으로 들어온다.
// [study] 컨트롤러 파일은 겉보기엔 "서비스 호출만 하는 얇은 파일" 같지만, URL 설계와 요청/응답 모양을 정하는 입구라서 꽤 중요하다.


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

import com.kh.trip.dto.BookingDTO;
import com.kh.trip.dto.InquiryDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.service.InquiryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RestController
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/api/inquiry")
public class InquiryController {
	// service는 문의 관련 실제 업무 로직을 처리하는 InquiryService다.
	// 컨트롤러는 직접 DB를 건드리지 않고, 이런 서비스에 일을 맡긴다.
	// 문의 기능은 겉으로는 단순 게시판처럼 보일 수 있다.
	// 그런데 실무에서는 상태(대기/답변완료), 작성자 권한, soft delete, 운영 답변 흐름까지 붙으면서
	// 생각보다 금방 복잡해진다.
	private final InquiryService service;

	@PostMapping("/")
	public Map<String, Long> save(@RequestBody InquiryDTO inquiryDTO) {
		// @RequestBody는 프론트가 보낸 JSON 본문을 InquiryDTO로 바꿔 받겠다는 뜻이다.
		// 즉 화면에서 사용자가 입력한 문의 제목/내용 등이 DTO 안에 담겨 들어온다.
		// 문의 등록도 결국 "화면 입력값을 DTO로 받고 -> 서비스에 넘겨 저장"하는 전형적인 패턴이다.
		// 이런 기본 흐름이 익숙해지면 다른 CRUD 컨트롤러도 훨씬 빨리 읽힌다.
		//
		// save(...)는 문의를 저장한 뒤 새 문의 번호를 돌려준다.
		// 그 번호를 Map.of("result", ino) 형태로 감싸서 프론트에 JSON 응답으로 돌려준다.
		// 여기서 Map.of(...)는 자바 표준 라이브러리 메서드다.
		// 입력값으로 key와 value를 받아 작은 Map 객체를 즉석에서 만들어 준다.
		// 컨트롤러에서는 "result", "message"처럼 간단한 응답을 만들 때 종종 이런 방식을 쓴다.
		log.info("inquiry:save()" + inquiryDTO);
		Long ino = service.save(inquiryDTO);
		return Map.of("result", ino);
	}

	@GetMapping("/list")
	public PageResponseDTO<InquiryDTO> findAll(PageRequestDTO pageRequestDTO) {
		// 이 메서드는 문의 전체 목록을 페이지 단위로 조회한다.
		// PageRequestDTO가 들어오는 순간, 초보자는 "왜 @RequestBody가 없지?" 하고 헷갈릴 수 있는데,
		// 이런 값은 보통 쿼리스트링으로 들어와 스프링이 자동 바인딩해 주는 경우가 많다.
		// 초보자 때는 "매개변수 앞에 어노테이션이 없는데 값이 왜 들어오지?" 하고 많이 멈춘다.
		// 이런 자동 바인딩 감각은 한 번 잡히면 훨씬 편해진다.
		log.info("inquiry:findByAll()");
		return service.findAll(pageRequestDTO);
	}

	@GetMapping("/list/{uno}")
	public PageResponseDTO<InquiryDTO> findByUserId(@PathVariable(name = "uno") Long userNo,
			PageRequestDTO pageRequestDTO) {
		// @PathVariable은 URL 경로에 들어 있는 값을 꺼내 받는 방식이다.
		// 예를 들어 /list/3 이 들어오면 userNo에 3이 들어온다.
		// 이런 흐름을 잘못 이해하면 "왜 메서드 매개변수에 값이 자동으로 들어오지?" 하고 자주 막힌다.
		log.info("inquiry:findByUserId(userNo) = " + userNo);
		// 여기서 userNo는 URL에서, page/size는 쿼리스트링에서 들어올 수 있다.
		// 초보자가 가장 헷갈려 하는 "값이 서로 다른 위치에서 한 메서드로 모인다"는 감각을 잘 보여주는 예다.
		// 이런 구조를 이해하면 프론트가 어디에 어떤 값을 넣어 보내야 하는지도 훨씬 잘 보인다.
		return service.findByUserId(userNo, pageRequestDTO);
	}
	
	@GetMapping("/{ino}")
	public InquiryDTO findById(@PathVariable(name = "ino") Long inquiryNo) {
		// findById는 문의 한 건 상세 조회다.
		// 여러 건이면 List나 PageResponseDTO가 필요하지만, 한 건이라 InquiryDTO 하나만 반환한다.
		// 상세 조회는 목록보다 더 많은 필드를 보여주는 경우가 많기 때문에,
		// 같은 InquiryDTO라도 화면마다 실제 사용하는 필드가 달라질 수 있다는 점도 같이 떠올려 보면 좋다.
		log.info("inquiry:findById(inquiryNo) = " + inquiryNo);
		return service.findById(inquiryNo);
	}
	

	@PatchMapping("/{ino}")
	public void update(@PathVariable(name = "ino") Long inquiryNo, @RequestBody InquiryDTO inquiryDTO) {
		// PATCH는 "일부 수정" 의미로 자주 쓰는 HTTP 메서드다.
		// 여기서는 특정 문의 번호의 내용을 수정하는 흐름으로 이해하면 된다.
		// 문의 수정도 실무에선 보통 "답변 전까지만 가능" 같은 규칙이 붙기 쉽다.
		// 컨트롤러는 그 규칙을 직접 처리하진 않지만, 이런 입구를 볼 때 뒤 서비스 규칙도 같이 떠올려 보면 좋다.
		// 초보자 때 자주 하는 실수는 "컨트롤러에서 다 검증하고 다 처리하려는 것"인데,
		// 그러면 로직이 여러 컨트롤러에 흩어져서 금방 지저분해진다.
		// 그래서 정책 검증은 보통 service로 넘기는 습관을 들이는 게 좋다.
		log.info("inquiry:update(inquiryNo) = " + inquiryNo);
		service.update(inquiryNo, inquiryDTO);
	}
	
	@DeleteMapping("/{ino}")
	public void delete(@PathVariable(name = "ino") Long inquiryNo) {
		// DELETE는 삭제 요청이다.
		// 실무에서는 진짜 물리 삭제인지, 상태값만 바꾸는 논리 삭제인지도 항상 같이 봐야 한다.
		// 이 프로젝트는 service를 같이 보면 soft delete에 가깝다는 걸 알 수 있다.
		// 이런 건 꼭 기억해 두면 좋다.
		// 화면에 "삭제" 버튼이 있다고 해서 DB에서 진짜 행을 지우는 건 아니라는 점이다.
		// 이런 감각은 정보처리기사 DB 문제나 실무 soft delete 설계에서도 계속 반복해서 나온다.
		log.info("inquiry:delete(inquiryNo) = " + inquiryNo);
		service.delete(inquiryNo);
	}
	
}
