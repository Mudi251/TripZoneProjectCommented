package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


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

import com.kh.trip.domain.enums.MemberGradeName;
import com.kh.trip.dto.MemberGradeDTO;
import com.kh.trip.service.MemberGradeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RestController
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/api/membergrade")
public class MemberGradeController {
	
	private final MemberGradeService service;
	// 회원 등급은 처음엔 "문자열 몇 개 관리하는 기능"처럼 보여도,
	// 실제론 승급 기준, 혜택, 마일리지 적립률, 운영 정책이 다 연결되는 꽤 중요한 영역이다.
	// 그래서 이 컨트롤러는 단순 CRUD 예제를 넘어서 "정책 데이터도 API로 관리한다"는 감각을 익히기 좋다.
	// 초보자 때는 보통 예약, 결제처럼 눈에 보이는 기능만 중요하게 느껴진다.
	// 그런데 이런 "운영 정책 데이터"가 한번 꼬이면 화면 전체 계산 결과가 다 틀어질 수 있어서 꽤 중요하다.
	
	@PostMapping("/")
	public Map<String, MemberGradeName> save(@RequestBody MemberGradeDTO memberGradeDTO) {
		// 등급 정책 등록
		// 반환값의 value는 생성된 등급 이름(예: SILVER, GOLD)이다.
		// 등급 정책은 숫자 하나만 저장하는 기능이 아니라,
		// 어느 조건에서 승급하고 어떤 혜택을 줄지 운영 규칙을 담는 기능에 가깝다.
		log.info("MemberGradeDTO = " + memberGradeDTO);
		MemberGradeName mgn = service.save(memberGradeDTO);
		// MemberGradeName이 enum이라, 응답 JSON에는 보통 문자열처럼 보이게 내려간다.
		// 여기서도 Map.of(...)를 쓰는 이유는 응답 모양을 간단하게 맞추기 위해서다.
		return Map.of("result",mgn);
	}
	
	@GetMapping("/list")
	public List<MemberGradeDTO> findAll() {
		// 운영 화면에서 전체 등급 정책을 보는 흐름으로 이해하면 쉽다.
		// 이런 "설정성 데이터 목록"도 실무에서는 꽤 자주 등장한다.
		// 정책 목록은 일반 사용자 눈에는 잘 안 보여도,
		// 운영자가 나중에 규칙을 점검하거나 수정할 때 꼭 필요한 화면이 된다.
		log.info("MemberGradeFindAll()");
		return service.findAll();
	}
	
	@GetMapping("/{gno}")
	public MemberGradeDTO findById(@PathVariable(name = "gno") MemberGradeName gradeName) {
		// 여기서는 숫자 PK가 아니라 enum 값 자체를 경로값으로 받는다.
		// 예: /api/membergrade/GOLD
		// 초보자에게는 낯설 수 있는데, 등급명이 곧 식별자 역할을 하는 설계이기 때문이다.
		log.info("MemberGradeFindById()"+ gradeName);
		// path variable을 enum으로 직접 받는 예제라서 꽤 교육적으로 좋다.
		// 문자열이 자동 변환되는 감각을 여기서 익혀두면 다른 enum들도 덜 무섭다.
		// 등급명이 곧 식별자 역할을 하니까 숫자 id 없이도 설계할 수 있다는 점도 같이 눈여겨보면 좋다.
		// 다만 이런 설계는 값 이름을 바꿀 일이 거의 없을 때 더 잘 맞는다.
		return service.findById(gradeName);
	}
	
	@DeleteMapping("/{gno}")
	public Map<String, String> delete(@PathVariable(name = "gno") MemberGradeName gradeName) {
		log.info("MemberGradeDelete" + gradeName);
		// 정책 데이터 삭제는 실무에선 더 조심해야 한다.
		// 이미 기존 회원들에게 적용된 등급이면 완전 삭제보다 비활성화가 더 안전할 수도 있다.
		// 이런 API는 "기능 구현"보다 "운영 안전장치" 관점으로 읽는 습관을 들이면 훨씬 좋다.
		service.delete(gradeName);
		return Map.of("result","SUCCESS");
	}
	
	@PatchMapping("/{gno}")
	public Map<String, String> update(@PathVariable(name = "gno") MemberGradeName gradeName, @RequestBody MemberGradeDTO memberGradeDTO) {
		// URL의 등급명과 본문 DTO를 맞춰 주는 것도 작은 방어 코드라고 보면 된다.
		// 이런 습관은 "수정 대상 식별자"와 "수정 내용"을 헷갈리지 않게 해 줘서 생각보다 중요하다.
		// 실무에서 이걸 대충 두면, URL은 GOLD인데 본문은 SILVER 같은 이상한 요청이 들어왔을 때 꽤 곤란해진다.
		memberGradeDTO.setGradeName(gradeName);
		log.info("MemberGradeUpdate" + gradeName);
		service.update(memberGradeDTO);
		return Map.of("result","SUCCESS");
	}
}
