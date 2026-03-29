package com.kh.trip.controller;

// [study] 이 파일은 숙소(Lodging) 관련 HTTP 요청을 받는 컨트롤러입니다.
// [study] 사용자가 숙소 목록을 보거나, 상세를 보거나, 숙소를 등록/수정/삭제할 때 이 컨트롤러가 입구가 됩니다.
// [study] 전체 그림으로 보면
// [study] React 숙소 화면 -> LodgingController -> LodgingService -> LodgingRepository/RoomRepository -> DB
// [study] 흐름에서 "컨트롤러 구간"을 맡고 있습니다.
// [study] 초보자라면 먼저 이 파일을 보며 "숙소 화면에서 어떤 URL이 호출될까?"를 연결해서 읽어보면 좋습니다.

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.LodgingDTO;
import com.kh.trip.service.LodgingService;
import com.kh.trip.util.CustomFileUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/lodgings")
@RequiredArgsConstructor
public class LodgingController {
	// [study] 숙소 기능은 이 프로젝트에서 프론트와 가장 자주 맞닿는 영역 중 하나다.
	// [study] 목록 화면, 상세 화면, 검색, 필터, 이미지 보기까지 다 여기에 걸쳐 있다.
	// [study] 그래서 이 컨트롤러를 잘 읽으면
	// [study] "프론트 화면 하나가 백엔드에서 어떤 입구와 연결되는지"
	// [study] 감을 잡기 꽤 좋다.

	// [study] LodgingService는 숙소 비즈니스 로직을 담당합니다.
	// [study] 숙소 생성, 수정, 목록 조회, 상세 조회 같은 실제 처리 책임은 서비스에 있습니다.
	private final LodgingService lodgingService;

	// [study] CustomFileUtil은 숙소 이미지 같은 파일을 응답으로 내려줄 때 사용하는 도구입니다.
	// [study] 즉 이 컨트롤러는 JSON만 반환하는 게 아니라, 파일(Resource)도 반환할 수 있습니다.
	private final CustomFileUtil fileUtil; 

	@PostMapping("/")
	@ResponseStatus(HttpStatus.CREATED)
	public LodgingDTO createLodging(@ModelAttribute LodgingDTO lodgingDTO) {
		// [study] @ModelAttribute 는 폼 데이터나 multipart 요청을 객체에 묶어주는 데 자주 쓰입니다.
		// [study] 숙소 등록은 텍스트 정보 + 파일 업로드가 같이 오는 경우가 많아서 @RequestBody 대신 이런 방식이 잘 맞습니다.
		// [study] 프론트에서 보낸 숙소 정보는 lodgingDTO 변수에 담겨 들어옵니다.
		// [study] 파일 업로드가 껴 있는 요청은 처음엔 헷갈릴 수 있는데,
		// [study] "JSON만 오는 요청"과 "파일+텍스트가 섞여 오는 요청"을 구분해서 보는 연습이 중요하다.
		// [study] 실무에서도 이 구분을 대충 넘기면 프론트는 FormData를 보내는데
		// [study] 백엔드는 JSON 받는다고 생각하는 식의 어긋남이 정말 자주 난다.
		return lodgingService.createLodging(lodgingDTO);
	}

	@GetMapping("/view/{fileName}")
	public ResponseEntity<Resource> viewFileGET(@PathVariable String fileName) {
		// [study] 이 메서드는 이미지/파일 미리보기용 응답입니다.
		// [study] JSON 데이터가 아니라 실제 파일 내용을 HTTP 응답 바디에 담아 내려줍니다.
		// [study] 초보자는 컨트롤러가 무조건 JSON만 돌려준다고 생각하기 쉬운데,
		// [study] 실제론 파일(Resource), 상태코드, 헤더까지 모두 다룰 수 있다.
		// [study] 파일 보기 API를 이해해 두면,
		// [study] "DB에는 왜 이미지 파일 자체 대신 경로나 파일명만 저장하나?"도 훨씬 자연스럽게 연결된다.
		return fileUtil.getFile(fileName);
	}

	@GetMapping("/{lodgingNo}")
	public LodgingDTO getLodging(@PathVariable Long lodgingNo) {
		// [study] 숙소 번호로 단건 조회를 합니다.
		// [study] 프론트의 상세 페이지나 수정 폼 진입 시 이런 API가 자주 필요합니다.
		return lodgingService.getLodging(lodgingNo);
	}

	@GetMapping("/list")
	public List<LodgingDTO> getAllLodgings() {
		// [study] 숙소 목록 화면의 가장 기본이 되는 API입니다.
		// [study] 반환 타입이 List<LodgingDTO> 라는 건, 숙소 여러 건을 DTO 리스트로 프론트에 내려준다는 뜻입니다.
		return lodgingService.getAllLodgings();
	}

	@GetMapping("/region")
	public List<LodgingDTO> getLodgingsByRegion(@RequestParam String region) {
		// [study] @RequestParam 은 URL 쿼리스트링 값을 꺼내는 데 씁니다.
		// [study] 예: /api/lodgings/region?region=서울
		// [study] 이 요청이 오면 region 변수에는 "서울"이 들어옵니다.
		return lodgingService.getLodgingsByRegion(region);
	}

	@GetMapping("/search")
	public List<LodgingDTO> searchLodgingsByName(@RequestParam String keyword) {
		// [study] 검색창에서 입력한 keyword를 받아 숙소 이름 검색을 합니다.
		// [study] 초보자는 이 메서드를 보며 "프론트 입력값이 어떻게 백엔드 변수로 들어오는가"를 익히기 좋습니다.
		return lodgingService.searchLodgingsByName(keyword);
	}

	@PatchMapping("/{lodgingNo}")
	public LodgingDTO updateLodging(@PathVariable Long lodgingNo, @ModelAttribute LodgingDTO lodgingDTO) {
		// [study] 수정 API에서는 URL의 숙소 번호와, 폼으로 들어온 수정 내용이 함께 필요합니다.
		// [study] lodgingDTO.setLodgingNo(lodgingNo); 는 URL 경로에서 온 식별자와 DTO를 맞춰 주기 위한 코드입니다.
		// [study] 이런 코드를 귀찮다고 빼먹으면, 수정 대상이 엇갈려서 나중에 진짜 골치 아픈 버그가 난다.
		// [study] 이런 건 초보자 때는 사소해 보여도,
		// [study] 실무에선 "A 숙소를 수정하려 했는데 B 숙소가 바뀜" 같은 꽤 무서운 문제로 이어질 수 있다.
		lodgingDTO.setLodgingNo(lodgingNo);
		return lodgingService.updateLodging(lodgingNo, lodgingDTO);
	}

	@DeleteMapping("/{lodgingNo}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteLodging(@PathVariable Long lodgingNo) {
		// [study] 숙소 삭제는 보통 호스트나 관리자 기능과 연결됩니다.
		// [study] 응답 본문 없이 상태코드만 돌려주기 위해 NO_CONTENT(204)를 사용합니다.
		lodgingService.deleteLodging(lodgingNo);
	}

	@GetMapping("/{lodgingNo}/detail") // 상세보기 전용 API
	public LodgingDTO getLodgingDetail(@PathVariable Long lodgingNo) {
		// [study] 같은 숙소 조회라도 "목록용 데이터"와 "상세용 데이터"는 필요한 정보 양이 다를 수 있습니다.
		// [study] 그래서 실무에서는 이런 식으로 목적별 API를 나누는 경우가 많습니다.
		return lodgingService.getLodgingDetail(lodgingNo); // 상세 DTO 반환
	}
}
