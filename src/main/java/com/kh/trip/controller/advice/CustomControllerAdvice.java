package com.kh.trip.controller.advice;

// [study] 이 파일은 예외 처리 전용 Controller Advice 계층이다.
// [study] 쉽게 말하면, 여러 Controller에서 공통으로 터지는 예외를 한곳에서 받아서 정리해 주는 안전망이다.
// [study] 풀스택 큰그림으로 보면 Controller에서 예외 발생 -> CustomControllerAdvice가 가로채서 -> HTTP 상태코드와 JSON 응답으로 정리 -> 프론트가 에러 메시지를 받는 흐름이다.
// [study] 초보자가 이 개념을 놓치면 "에러가 왜 컨트롤러 밖에서 잡히지?" 하고 많이 헷갈린다.
// [study] 실무에서도 예외 처리를 각 컨트롤러마다 중복 작성하기 시작하면, 나중에 메시지 형식과 상태코드가 들쭉날쭉해져서 관리가 꽤 힘들어진다.


import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CustomControllerAdvice {
	// [study] 이 파일은 컨트롤러 바깥에서 예외를 정리해 주는 공통 창구다.
	// [study] 프론트 입장에선 여기 덕분에 에러 응답 모양이 일정해지고,
	// [study] 백엔드 입장에선 예외 처리 코드를 컨트롤러마다 복붙하지 않아도 된다.
	// [study] 실무에서는 이런 공통 예외 처리 파일이 없으면,
	// [study] 어떤 API는 {"msg":"..."}를 주고 어떤 API는 {"error":"..."}를 주고 어떤 API는 그냥 500이 터지는 식으로 모양이 쉽게 흩어진다.
	// [study] 그러면 프론트도 매번 분기 처리를 따로 해야 해서 생각보다 피곤해진다.

	@ExceptionHandler(NoSuchElementException.class)
	protected ResponseEntity<?> notExist(NoSuchElementException e) {
		// @ExceptionHandler는
		// "특정 예외가 터졌을 때 이 메서드가 대신 처리해라" 라고 스프링에게 알려주는 애노테이션이다.
		// 여기서는 NoSuchElementException, 즉 "찾아야 할 데이터가 없을 때" 나는 예외를 잡는다.
		//
		// 초보자는 종종 Service에서 예외가 터지면 프로그램이 그냥 죽는다고 생각하기 쉬운데,
		// 이렇게 Advice에서 받아주면 사용자는 "404 Not Found + 메시지" 형태로 더 정리된 응답을 받게 된다.

		// getMessage()는 Exception 클래스가 제공하는 메서드다.
		// 입력값은 없고, 반환값은 예외 객체 안에 들어 있는 설명 문자열이다.
		// 여기서는 "무슨 데이터를 못 찾았는지" 프론트에 알려 줄 메시지를 꺼내는 용도로 쓴다.
		String msg = e.getMessage();
		// 이런 식으로 예외 메시지를 꺼내서 프론트에 전달하면,
		// 화면에서 "데이터가 없습니다", "찾을 수 없습니다" 같은 안내를 조금 더 자연스럽게 줄 수 있다.

		// ResponseEntity.status(...).body(...)는
		// 스프링이 제공하는 응답 조립 메서드다.
		// 여기서는 HTTP 상태코드를 404로 정하고,
		// body에는 Map 형태의 간단한 JSON을 넣는다.
		//
		// Map.of("msg", msg)는 자바 표준 라이브러리 메서드로,
		// "msg"라는 이름표와 실제 메시지 값을 짝지은 작은 Map을 바로 만들어 준다.
		// 결과적으로 프론트는 { "msg": "..." } 형태의 응답을 받는다.
		//
		// 여기서 404를 주는 이유도 중요하다.
		// 데이터를 못 찾은 상황은 "서버가 고장"난 게 아니라,
		// "찾으려던 대상이 없다"는 의미에 가깝기 때문에 404가 더 자연스럽다.
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("msg", msg));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	protected ResponseEntity<?> handleIllegalArgumentException(MethodArgumentNotValidException e) {
		// MethodArgumentNotValidException은
		// @Valid, @NotBlank, @NotNull 같은 검증에서 실패했을 때 자주 발생하는 예외다.
		// 즉, 사용자가 보낸 요청값이 규칙을 만족하지 못했다는 뜻이다.
		//
		// 이런 예외를 안 잡아주면 프론트 입장에서는
		// "입력값이 잘못된 건지, 서버가 고장 난 건지" 구분하기 어려워질 수 있다.
		// 사용자 경험 관점에서도 이런 구분은 꽤 중요하다.
		// 입력 실수면 "비밀번호는 8자 이상이어야 합니다" 같은 안내를 줘야 하고,
		// 서버 고장이면 "잠시 후 다시 시도해 주세요" 같은 안내를 줘야 하기 때문이다.

		// getBindingResult()는 검증 결과 묶음을 꺼내는 메서드다.
		// 그 안의 getFieldError()는 어떤 필드에서 문제가 났는지 꺼내고,
		// getDefaultMessage()는 우리가 애노테이션에 적어둔 기본 에러 문구를 반환한다.
		//
		// 이 흐름을 이해해 두면 나중에
		// "왜 화면에 한글 검증 메시지가 뜨는지"도 자연스럽게 연결된다.
		String msg = e.getBindingResult().getFieldError().getDefaultMessage();
		// 이 흐름을 이해해 두면, DTO에 붙인 검증 문구가 왜 그대로 응답 메시지가 되는지도 연결된다.
		//
		// 여기서 400 BAD_REQUEST를 쓰는 것도 이유가 있다.
		// 요청은 서버까지 정상적으로 왔지만,
		// 그 안의 값이 약속한 규칙을 만족하지 못했기 때문이다.
		// 초보자 때 이런 상태코드 감각을 잡아두면,
		// 프론트-백 협업할 때 어디서 문제인지 훨씬 빨리 찾는다.

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("msg", msg));
	}
}
