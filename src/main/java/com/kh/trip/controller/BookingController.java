package com.kh.trip.controller;

// [study] 이 파일은 Booking(예약) 기능의 HTTP 요청 입구입니다.
// [study] 프론트 화면 또는 다른 클라이언트가 예약을 생성/조회/취소할 때 가장 먼저 이 컨트롤러를 만납니다.
// [study] 초보자 입장에서는 "예약 기능의 문지기"라고 생각하면 이해가 쉽습니다.
// [study] 중요한 점은, Controller는 직접 DB를 뒤지지 않는다는 것입니다.
// [study] 이 클래스는 요청을 받고, 필요한 값을 Service에 넘기고, Service가 만든 결과를 다시 JSON으로 돌려주는 역할에 집중합니다.
// [study] 즉 전체 그림으로 보면
// [study] 프론트 -> BookingController -> BookingService -> Repository -> DB
// [study] 순서에서 "컨트롤러 구간"을 담당합니다.

import java.util.Map;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.BookingDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.service.BookingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RestController
@RequiredArgsConstructor
@Log4j2
@EnableScheduling
@RequestMapping("/api/booking")
public class BookingController {
	// [study] 예약은 초보자들이 특히 많이 헷갈리는 기능이다.
	// [study] 날짜, 객실, 사용자, 가격, 상태가 한 번에 움직이기 때문이다.
	// [study] 그래서 이 컨트롤러를 읽을 땐 "무슨 버튼이 어떤 URL을 치고 들어오나"를 같이 떠올리는 게 도움이 된다.
	// [study] 그리고 예약은 실무에서도 사고가 나기 쉬운 영역이다.
	// [study] 날짜 겹침, 가격 계산, 쿠폰, 상태 변경, 취소/환불이 한꺼번에 얽히기 때문이다.
	// [study] 그래서 코드가 조금 길어 보이더라도 흐름을 나눠 읽는 습관이 중요하다.

	// [study] BookingService는 예약 업무 규칙을 실제로 처리하는 계층입니다.
	// [study] Controller는 "어떻게 응답할까"보다 "누구에게 일을 맡길까"에 더 가깝습니다.
	private final BookingService service;

	@PostMapping("/")
	public Map<String, Long> save(@RequestBody BookingDTO bookingDTO) {
		// [study] @RequestBody 는 프론트가 보낸 JSON 요청 본문을 BookingDTO에 자동으로 담아 줍니다.
		// [study] 즉 프론트가 보낸 예약 정보(checkIn, checkOut, roomNo, userNo 등)가 bookingDTO 변수로 들어옵니다.
		// [study] 여기서 bookingDTO는 아직 DB 엔티티가 아니라, "예약 요청 전달 상자"에 가깝습니다.
		// [study] DTO를 이런 순간에 잘 이해해 두면,
		// [study] 나중에 "왜 엔티티를 바로 안 받고 DTO를 쓰지?"라는 의문도 훨씬 빨리 풀린다.
		// [study] 예약 요청 화면은 사실 roomNo, 날짜, 인원수 같은 일부 값만 보내면 된다.
		// [study] 이런 순간에 Entity 전체를 그대로 받을 이유는 거의 없어서 DTO가 더 잘 맞는다.
		log.info("save()" + bookingDTO);

		// [study] 실제 예약 생성 로직은 Service가 처리합니다.
		// [study] 왜냐하면 예약 가능 여부 검사, 가격 계산, 중복/충돌 확인 같은 업무 규칙은 Controller보다 Service에 있어야 유지보수가 쉽기 때문입니다.
		// [study] service.save(bookingDTO) 를 더 천천히 읽어보자.
		// [study] 1. service 는 BookingService 타입의 객체다.
		// [study] 2. save(...) 는 그 객체가 가진 메서드다.
		// [study] 3. 입력값은 bookingDTO, 즉 프론트가 보낸 예약 요청 데이터다.
		// [study] 4. 반환값은 새 예약 번호(Long)다.
		// [study] 5. 이 번호는 나중에 프론트가 "어떤 예약이 만들어졌는지" 식별할 때 쓸 수 있다.
		Long bno = service.save(bookingDTO);

		// [study] Map.of(...)는 자바 표준 라이브러리(java.util.Map)의 정적 메서드다.
		// [study] 정적 메서드라는 건 객체를 먼저 new로 만들지 않아도 바로 부를 수 있다는 뜻이다.
		// [study] 여기서는 입력값이 2개다.
		// [study] - 첫 번째: "result" -> key 이름
		// [study] - 두 번째: bno -> 실제 값
		// [study] 반환값은 Map<String, Long> 객체다.
		// [study] Spring은 이 Map 객체를 보고 JSON으로 바꿔 준다.
		// [study] 그래서 최종적으로 프론트는 {"result": 123} 같은 응답을 받게 된다.
		return Map.of("result", bno);
	}

	@GetMapping("/{bookingNo}")
	public BookingDTO findById(@PathVariable Long bookingNo) {
		// [study] @PathVariable 은 URL 경로의 값을 메서드 파라미터로 꺼내는 문법입니다.
		// [study] 예를 들어 /api/booking/15 로 요청이 오면 bookingNo 변수에는 15가 들어옵니다.
		log.info("findById()" + bookingNo);

		// [study] service.findById(bookingNo)도 같은 방식으로 읽으면 된다.
		// [study] - 입력값: bookingNo
		// [study] - 하는 일: 그 번호의 예약을 찾는다
		// [study] - 반환값: BookingDTO
		// [study] 즉 DB 엔티티를 그대로 던지는 게 아니라, 화면에 맞는 DTO로 바꾼 결과를 돌려준다.
		// [study] 여기서도 핵심은 "컨트롤러는 조회 요청을 연결만 한다"는 점이다.
		// [study] 예약 상세를 어떻게 보여줄지는 서비스와 DTO 쪽에서 결정된다.
		return service.findById(bookingNo);
	}

	@GetMapping("/userlist/{userNo}")
	public PageResponseDTO<BookingDTO> findByUserId(@PathVariable Long userNo, PageRequestDTO pageRequestDTO) {
		// [study] 이 메서드는 특정 사용자의 예약 목록을 페이지 단위로 보여주기 위한 API입니다.
		// [study] userNo는 "누구의 예약인가"를 뜻하고,
		// [study] pageRequestDTO는 "몇 페이지, 몇 개씩, 어떤 정렬/검색 조건으로 볼 것인가"를 담는 요청 객체입니다.
		log.info("findByUserId() userNo= " + userNo);

		// [study] 반환 타입이 PageResponseDTO<BookingDTO> 인 이유는,
		// [study] 예약 목록(List)만 주면 프론트가 "다음 페이지가 있는지", "전체가 몇 건인지" 알기 어렵기 때문이다.
		// [study] 그래서 목록 데이터 + 페이징 정보까지 같이 담아 보내는 전용 응답 상자를 쓴다.
		return service.findByUserId(userNo, pageRequestDTO);
	}

	@GetMapping("/hostlist/{hostNo}")
	public PageResponseDTO<BookingDTO> findByHostNo(@PathVariable Long hostNo, PageRequestDTO pageRequestDTO) {
		// [study] 이 메서드는 숙소 호스트(판매자) 기준으로 예약 목록을 보는 API입니다.
		// [study] 사용자 입장 예약 목록과 비슷하지만, 관점이 "예약자"가 아니라 "호스트"라는 점이 다릅니다.
		// [study] 같은 Booking 데이터라도 누가 보느냐에 따라 완전히 다른 화면이 된다는 점이 실무에서는 꽤 중요하다.
		log.info("findByHostNo() hostNo= " + hostNo);
		return service.findByHostNo(hostNo, pageRequestDTO);
	}

	@DeleteMapping("/{bookingNo}")
	public Map<String, String> cancelBooking(@PathVariable Long bookingNo) {
		// [study] 예약 취소도 URL에서 bookingNo를 받아 어떤 예약을 취소할지 결정합니다.
		log.info("cancelBooking() = " + bookingNo);

		// [study] 취소는 단순 삭제가 아니라,
		// [study] 실제로는 상태 변경, 환불 연결, 객실 재고 복구 등과 이어질 수 있는 중요한 로직입니다.
		// [study] 그래서 이런 로직은 역시 Service에서 처리해야 합니다.
		// [study] 실무에서 취소 버튼은 생각보다 위험하다.
		// [study] 여기서 한 단계라도 빠지면 방 상태나 환불 금액이 꼬이는 일이 진짜 자주 생긴다.
		// [study] 그래서 초보자일수록 "DELETE니까 그냥 지우겠지"라고 읽지 않는 연습이 중요하다.
		// [study] 실제 서비스에선 삭제보다 상태 전환과 후속 처리 쪽이 더 중요한 경우가 많다.
		service.cancelBooking(bookingNo);

		// [study] 여기의 Map.of("result", "SUCCESS")도 위와 같은 감각이다.
		// [study] 아주 작은 JSON 응답을 빠르게 만들고 싶을 때 자주 쓰는 패턴이다.
		// [study] 프론트는 이 값을 보고 "취소 성공" 메시지를 띄우거나 목록을 다시 불러오면 된다.
		return Map.of("result", "SUCCESS");
	}

}
