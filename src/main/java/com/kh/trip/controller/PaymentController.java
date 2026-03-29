package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.PaymentDTO;
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
	// PaymentController:
	// 결제 생성, 예약별 결제 조회, 결제 단건 조회, 결제 완료 처리, 결제 취소를 받는 컨트롤러다.
	//
	// 이 컨트롤러는 결제 자체만 다루는 것처럼 보여도
	// 실제로는 예약(Booking), 사용자(principal), 권한(USER/ADMIN)과 함께 움직인다.
	// 초보자 관점에선 "결제 요청의 입구"라고 생각하면 제일 이해가 쉽다.
	// 그리고 결제는 실무에서 특히 조심해야 하는 영역이다.
	// 금액, 상태, 환불, 권한, 외부 PG 연동까지 한꺼번에 얽힐 수 있어서
	// 겉보기보다 훨씬 민감한 기능이라는 감각을 같이 가져가면 좋다.

	private final PaymentService paymentService;

	@PostMapping
	@PreAuthorize("hasRole('USER')")
	public Map<String, Long> save(@AuthenticationPrincipal AuthUserPrincipal authUser,
			@Valid @RequestBody PaymentDTO paymentDTO) {
		// @PreAuthorize("hasRole('USER')"):
		// 이 메서드는 USER 권한이 있는 사람만 들어올 수 있게 막는 보안 장치다.
		// 인증은 됐어도 권한까지 맞지 않으면 여기서 차단된다고 이해하면 된다.
		//
		// @Valid:
		// PaymentDTO에 붙은 검증 규칙을 실행하겠다는 뜻이다.
		// 이걸 안 붙이면 DTO에 애써 적어둔 필수값 검증이 조용히 안 돌 수 있다.
		//
		// @AuthenticationPrincipal:
		// SecurityContext 안에 들어 있는 현재 로그인 사용자 정보를 꺼내 authUser 변수에 넣어 준다.
		// 즉 "누가 결제하려고 했는지"를 알 수 있게 해 준다.
		//
		// @RequestBody PaymentDTO:
		// 프론트가 보낸 JSON 본문을 PaymentDTO로 바꿔 받는다.
		// 이런 DTO가 바로 프론트와 백엔드 사이의 중간 상자 역할을 한다.
		// 결제 화면도 결국은 "예약 번호, 결제 수단, 금액" 같은 일부 값만 보내는 경우가 많아서
		// DTO가 훨씬 자연스럽다. Entity 원본을 그대로 받을 이유는 거의 없다.
		// save():
		// 로그인한 사용자(authUser)가 보낸 결제 요청(paymentDTO)을 받아
		// 실제 결제 엔티티 저장을 서비스에 맡긴다.
		//
		// return Map<String, Long>:
		// {"result": paymentNo} 형태로 새 결제 번호를 돌려준다.
		// 초보자 때는 "왜 DTO를 다시 안 돌려주고 번호만 주지?" 싶을 수 있다.
		// 그런데 저장 직후엔 식별자만 있으면 충분한 화면도 많고,
		// 이후 상세 조회 API를 따로 두는 편이 더 단순할 때도 있다.
		Long paymentNo = paymentService.save(paymentDTO, authUser.getUserNo());
		return Map.of("result", paymentNo);
	}

	@GetMapping("/booking/{bookingNo}")
	@PreAuthorize("hasRole('USER')")
	public PageResponseDTO<PaymentDTO> getPaymentsByBooking(@AuthenticationPrincipal AuthUserPrincipal authUser,
			@PathVariable Long bookingNo, PageRequestDTO pageRequestDTO) {
		// bookingNo:
		// 어떤 예약의 결제 목록을 보고 싶은지 나타내는 URL 값
		//
		// pageRequestDTO:
		// 몇 페이지를 몇 개씩 볼지에 대한 요청 정보
		// 여기엔 @RequestBody가 없는데, 이런 값은 보통 쿼리스트링으로 들어오고
		// 스프링이 자동으로 DTO 필드에 채워 준다고 이해하면 된다.
		// 이런 API는 "예약 상세 화면 안 결제 내역 탭" 같은 UI를 떠올리면 이해가 쉽다.
		// 하나의 예약에도 결제 시도/환불 이력이 여러 건 생길 수 있다는 점도 같이 기억해 두면 좋다.
		return paymentService.getPaymentsByBooking(bookingNo, authUser.getUserNo(), pageRequestDTO);
	}

	@GetMapping("/{paymentNo}")
	@PreAuthorize("hasRole('USER')")
	public PaymentDTO getPaymentById(@AuthenticationPrincipal AuthUserPrincipal authUser,
			@PathVariable Long paymentNo) {
		// 결제 1건 상세 조회
		// 이 메서드는 "결제 상세 화면"이나 "결제 영수증 보기" 같은 UI를 떠올리면 이해가 쉽다.
		// 중요한 건 paymentNo만 보는 게 아니라,
		// 현재 로그인한 사용자의 userNo도 같이 서비스에 넘겨서
		// 남의 결제를 보지 못하게 막는다는 점이다.
		return paymentService.getPaymentById(paymentNo, authUser.getUserNo());
	}

	@PutMapping("/{paymentNo}/complete")
	@PreAuthorize("hasRole('ADMIN')")
	public Map<String, String> complete(@PathVariable Long paymentNo) {
		// complete():
		// 관리자 권한으로 결제를 최종 완료 처리한다.
		// USER가 아니라 ADMIN 권한인 이유를 같이 보면 권한 분리 감각이 더 잘 잡힌다.
		// 실무에서는 이런 "최종 승인" 성격의 API가 일반 사용자 API와 섞이면 위험해진다.
		// 그래서 권한 분리와 URL 구조를 같이 보는 습관이 중요하다.
		paymentService.complete(paymentNo);
		return Map.of("result", "SUCCESS");
	}

	@PutMapping("/{paymentNo}/cancel")
	@PreAuthorize("hasRole('USER')")
	public Map<String, String> cancel(@AuthenticationPrincipal AuthUserPrincipal authUser,
			@PathVariable Long paymentNo) {
		// cancel():
		// 본인 결제만 취소 가능하도록 userNo를 함께 서비스로 넘긴다.
		// 이런 식으로 컨트롤러가 "누가 요청했는지"를 서비스에 같이 전달하는 패턴이 실무에서 자주 나온다.
		// 결제 취소는 더더욱 "누가 요청했는지"가 중요하다.
		// 금전과 연결된 기능이라, 본인 검증과 권한 검증을 대충 넘기면 큰 사고로 이어질 수 있다.
		paymentService.cancel(paymentNo, authUser.getUserNo());
		return Map.of("result", "SUCCESS");
	}
}
