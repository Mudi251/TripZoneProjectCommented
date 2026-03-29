package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.CommentDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.service.CommentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

// @Log4j2:
// Lombok이 log 객체를 자동으로 만들어 준다.
// 로그는 "지금 어떤 요청이 들어왔고 어떤 값이 넘어왔는지" 추적할 때 꽤 중요하다.
@Log4j2

// @RestController:
// 이 컨트롤러의 메서드 반환값을 뷰 이름이 아니라 JSON 응답으로 처리하겠다는 뜻이다.
@RestController

// @RequiredArgsConstructor:
// final 필드(service)에 대한 생성자를 Lombok이 자동 생성한다.
// 덕분에 생성자 주입 코드를 직접 안 써도 된다.
@RequiredArgsConstructor

// @RequestMapping("api/comment"):
// 이 컨트롤러가 처리하는 기본 URL 앞부분이다.
@RequestMapping("api/comment")
public class CommentController {
	
	private final CommentService service;
	// 댓글 기능은 작아 보여도 꽤 좋은 연습 포인트다.
	// 왜냐하면 목록 조회, 등록, 수정, 삭제라는 CRUD 기본기가 전부 들어 있고,
	// 그 과정에서 DTO, 페이징, PathVariable, RequestBody 감각을 한 번에 볼 수 있기 때문이다.
	// 초보자 때 이런 "작은 기능 하나를 완전히 읽는 경험"이 생각보다 큰 도움이 된다.
	
	//댓글리스트
	@GetMapping("/list")
	public PageResponseDTO<CommentDTO> findAll(PageRequestDTO pageRequestDTO){
		// PageRequestDTO는 몇 페이지를 보고 싶은지, 페이지 크기는 얼마인지 같은 요청 조건을 담고 들어온다.
		// 반환값 PageResponseDTO<CommentDTO>는 댓글 목록 + 페이지 정보까지 같이 포장한 응답이다.
		// log.info(...):
		// 실제 개발할 때는 "무슨 값이 들어왔는지" 추적하려고 이런 로그를 자주 남긴다.
		// 다만 운영 환경에선 개인정보나 너무 많은 로그를 남기지 않게 조심해야 한다.
		// 댓글 목록처럼 단순해 보이는 API도
		// "몇 페이지를 볼지", "한 페이지에 몇 건을 볼지" 같은 조건이 붙으면
		// 금방 PageRequestDTO / PageResponseDTO 구조가 왜 필요한지 감이 오기 시작한다.
		log.info(pageRequestDTO);
		return service.findAll(pageRequestDTO);
	}
	
	//댓글저장
	@PostMapping("/")
	public Map<String, Object> save(@RequestBody CommentDTO commentDTO){
		// @RequestBody:
		// 프론트가 보낸 JSON 본문을 CommentDTO에 매핑한다.
		// 초보자는 "왜 매개변수 앞에 이걸 붙이지?" 싶을 수 있는데,
		// 이게 없으면 JSON 본문이 자동으로 DTO에 안 들어온다.
		// 댓글 등록 화면은 보통 본문, 작성자, 대상 게시글 번호 같은 몇 개 값만 보내면 된다.
		// 그래서 이런 순간에도 Entity 원본을 바로 받기보다 DTO가 더 자연스럽다.
		log.info("CommentDTO"+commentDTO);
		Long cno = service.save(commentDTO);
		Map<String, Object> result = new HashMap<>();
		// HashMap은 key/value 형태로 응답 데이터를 담는 자바 컬렉션이다.
		// 여기서는 방금 저장된 댓글 번호를 프론트에 간단히 돌려주려고 쓰고 있다.
		// Map은 JSON 객체와 감각이 비슷해서, 간단 응답을 만들 때 종종 쓴다.
		// 실무에선 이런 작은 응답 하나도 팀 스타일이 중요하다.
		// 어떤 팀은 201 + 본문 전체 DTO를 주고,
		// 어떤 팀은 번호만 주고 프론트가 다시 상세를 조회하게 하기도 한다.
		// 정답 하나보다 "일관성 있게 가는 것"이 더 중요하다는 감각도 같이 익혀두면 좋다.
		result.put("CNO", cno);
		return result;
	}
	
	//댓글수정
	@PutMapping("/{cno}")
	public Map<String, String> update(@PathVariable Long cno, @RequestBody CommentDTO commentDTO){
		// @PathVariable Long cno:
		// URL에 들어 있는 댓글 번호를 꺼내서 cno 변수에 넣는다.
		// 예: /api/comment/3 -> cno = 3
		commentDTO.setCommentNo(cno);
		// 프론트가 body에 commentNo를 안 넣었더라도,
		// URL에 있는 번호를 DTO에 다시 심어줘서 "어느 댓글을 수정하는지"를 명확히 맞춘다.
		// 이걸 대충 넘기면 "본문 내용은 왔는데 어떤 댓글을 바꿔야 하지?"가 흐려진다.
		// 실무에서 URL 식별자와 DTO 내용을 맞춰 주는 습관은 꽤 중요하다.
		log.info("Update:"+commentDTO);
		service.update(commentDTO);
		// Map.of(...)는 자바 표준 라이브러리의 정적 메서드다.
		// key/value를 받아 작은 Map 객체를 빠르게 만든다.
		// 여기서는 {"RESULT":"SUCCESS"} 같은 간단한 JSON 응답을 만들려고 쓴다.
		return Map.of("RESULT","SUCCESS");
	}
	//댓글삭제
	@DeleteMapping("/{cno}")
	public Map<String, String> delete(@PathVariable Long cno) {
		log.info("Delete:" + cno);
		// delete도 단순해 보여도,
		// 나중에 soft delete를 할지, 진짜 삭제를 할지, 작성자 권한 검사를 넣을지 같은 설계 고민으로 금방 이어진다.
		service.delete(cno);
		// Map.of(...)는 "작은 응답 JSON 하나 만들기"용으로 꽤 자주 보게 될 거다.
		return Map.of("RESULT","SUCCESS");
	}
}
