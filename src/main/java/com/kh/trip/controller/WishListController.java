package com.kh.trip.controller;

// [study] 이 파일은 공용 위시리스트 API의 입구입니다.
// [study] 사용자가 숙소를 찜하거나, 찜 목록을 보거나, 찜을 취소할 때 이 컨트롤러가 요청을 받습니다.
// [study] 전체 그림으로 보면
// [study] 프론트 위시리스트 화면/버튼 -> WishListController -> WishListService -> WishListRepository -> DB
// [study] 흐름의 시작점입니다.
// [study] 마이페이지 전용 위시리스트 API는 별도 MypageController 흐름이 있을 수 있으니,
// [study] 초보자는 "공용 위시리스트 API"와 "마이페이지 위시리스트 API"를 구분해서 읽는 습관을 들이면 좋습니다.

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.WishListDTO;
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.service.WishListService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wishList")
public class WishListController {
	
	// [study] 실제 찜 저장/조회/삭제 규칙은 WishListService가 처리합니다.
	// [study] Controller는 현재 로그인 사용자 정보, URL, 요청 바디를 Service에 연결해 주는 역할입니다.
	private final WishListService service;

	// 리스트
	@GetMapping("/list/{wno}")
	public PageResponseDTO<WishListDTO> findAll(@AuthenticationPrincipal AuthUserPrincipal authUser, PageRequestDTO pageRequestDTO){
		// [study] 이 API는 구조상 살짝 어색한 편이라서,
		// [study] 나중에 리팩터링할 때 경로와 실제 사용값이 잘 맞는지 꼭 다시 보는 게 좋다.
		// [study] 이런 감각도 실무에서 중요하다. "동작은 하는데 API 모양이 어색하다"를 알아채는 힘 말이다.
		// [study] @AuthenticationPrincipal 은 스프링 시큐리티가 만들어 둔 현재 로그인 사용자 정보를 꺼내는 방법입니다.
		// [study] 즉 JWT 인증이 끝난 뒤, filter가 SecurityContext에 넣어둔 principal이 여기 authUser 변수로 들어옵니다.
		// [study] authUser.getUserNo() 는 "지금 로그인한 사용자의 번호"를 뜻한다.
		// [study] getUserNo()를 더 쉽게 풀면,
		// [study] - 누가 가진 메서드인가: authUser 객체
		// [study] - 입력값은 있는가: 없다
		// [study] - 반환값은 무엇인가: Long 타입 userNo
		// [study] - 왜 쓰나: 지금 로그인한 사람이 누구인지 알아야 그 사람의 찜 목록만 조회할 수 있기 때문이다.
		log.info(pageRequestDTO);
		// [study] 로그인 사용자 번호는 authUser에서,
		// [study] 페이지 조건은 pageRequestDTO에서 온다는 점도 같이 익혀두면 좋다.
		return service.findAll(authUser.getUserNo(),pageRequestDTO);
	}

	// 찜 저장
	@PostMapping("/")
	public Map<String, Long> save(@RequestBody WishListDTO wishListDTO){
		// [study] 프론트가 보낸 찜 대상 정보(예: 사용자 번호, 숙소 번호)가 WishListDTO로 들어옵니다.
		// [study] service.save(wishListDTO)를 읽을 때도 같은 틀로 보면 좋다.
		// [study] - 입력값: wishListDTO
		// [study] - 하는 일: 찜 데이터를 저장한다
		// [study] - 반환값: 새 위시리스트 번호 wno
		// [study] - 흐름: Controller -> Service -> Repository -> DB -> 새 번호 반환
		// [study] 그런데 실제 구현은 toggle에 더 가깝다.
		// [study] 이런 건 꼭 서비스 구현까지 같이 봐야 진짜 동작을 이해할 수 있다.
		log.info("WishListDTO"+wishListDTO);
		Long wno = service.save(wishListDTO);

		// [study] Map.of("WNO", wno)도 자바 표준 라이브러리 메서드다.
		// [study] 입력값은 key "WNO" 와 value wno 이고,
		// [study] 반환값은 {"WNO": 55} 같은 모양의 작은 Map 객체다.
		// [study] 프론트는 이 값을 보고 찜 상태를 갱신하거나, 필요하면 후속 작업에 쓸 수 있다.
		return Map.of("WNO",wno);
	}

	// 찜 삭제
	@DeleteMapping("/{wno}")
	public Map<String, String> delete(@PathVariable Long wno){
		// [study] URL 경로의 wno는 위시리스트 테이블의 식별자 역할을 한다.
		// [study] 삭제라고 쓰여 있지만, 실제 구현은 서비스 정책에 따라 물리 삭제일 수도 있고 상태 변경일 수도 있다.
		// [study] 이런 부분은 실무에서도 꼭 직접 확인해야 한다. 메서드 이름만 보고 섣불리 단정하면 안 된다.
		log.info("Delete:"+wno);
		service.delete(wno);
		// [study] 여기서도 Map.of는 "간단한 결과 JSON"을 만드는 데 쓰인다.
		return Map.of("RESULT","SUCCESS");
	}
}
