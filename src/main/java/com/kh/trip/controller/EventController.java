package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.
// [study] EventController는 이벤트 콘텐츠를 등록/조회/수정/삭제하는 입구다.
// [study] 여기서는 일반 JSON 처리뿐 아니라 파일 업로드/파일 조회 흐름도 함께 나오기 때문에 초보자에게 꽤 좋은 학습 포인트가 된다.
// [study] 실무에서도 "DB 데이터 + 파일 저장"이 같이 얽히는 순간 코드가 갑자기 복잡해지기 쉬우니, 이 컨트롤러는 천천히 읽는 편이 좋다.


import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kh.trip.dto.EventDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.service.EventService;
import com.kh.trip.util.CustomFileUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/event")
public class EventController {

	private final EventService service;
	private final CustomFileUtil fileUtil; 
	// fileUtil은 파일 저장/조회/삭제를 도와주는 유틸 객체다.
	// 이벤트 썸네일은 DB 컬럼 하나만으로 끝나는 게 아니라, 실제 파일 시스템과도 연결되기 때문에 이런 도구가 필요해진다.
	
	// 가로로 보이는 이벤트 리스트
	@GetMapping("/list")
	public PageResponseDTO<EventDTO> findAll(PageRequestDTO pageRequestDTO) {
		// 이벤트 목록 조회다.
		// 페이지 요청값은 보통 쿼리스트링으로 들어오고, 서비스가 PageResponseDTO로 정리해 준다.
		// 이벤트는 운영자가 많이 만지는 콘텐츠라서,
		// 실무에서는 "목록/상세/등록/수정/삭제" 흐름이 관리자 화면 쪽과 자주 연결된다.
		// 이런 컨트롤러를 읽을 때는 "운영툴에서 어떤 버튼이 이 URL을 칠까?"를 같이 상상해 보면 좋다.
		log.info(pageRequestDTO);
		return service.findAll(pageRequestDTO);
	}

	@GetMapping("/view/{fileName}")
	public ResponseEntity<Resource> viewFileGET(@PathVariable String fileName) {
		// 이 메서드는 이벤트 썸네일 파일 자체를 내려주는 흐름이다.
		// 즉 JSON이 아니라 이미지/파일 리소스를 응답으로 주는 케이스다.
		// 초보자는 컨트롤러가 항상 DTO/JSON만 돌려준다고 생각하기 쉬운데, 실제로는 파일 응답도 꽤 자주 나온다.
		return fileUtil.getFile(fileName);
	}
	
	// 이벤트변경,새로운거 저장
	@PostMapping("/")
	public Map<String, Long> save(EventDTO eventDTO) {
		// 이 메서드는 EventDTO 안에 들어온 파일(MultipartFile)을 먼저 저장하고,
		// 저장된 파일 이름을 다시 DTO에 넣은 뒤, 그다음 서비스로 이벤트 자체를 저장한다.
		//
		// 이 흐름이 중요한 이유는
		// "파일 저장"과 "DB 저장"이 따로 움직인다는 걸 보여주기 때문이다.
		// 실무에서는 이 둘 중 하나만 성공하고 하나가 실패하면 정리 로직이 필요해질 수 있다.
		// 이건 초보자들이 특히 많이 놓치는 부분이다.
		// "DB 저장"만 생각하고 끝내면, 실제 서버 디스크에 남는 파일과의 관계를 놓치기 쉽다.
		// 콘텐츠 기능은 파일 시스템까지 같이 봐야 비로소 전체가 보인다.
		log.info("EventDTO:" + eventDTO);
		MultipartFile file = eventDTO.getFile();
		String uploadFileName = fileUtil.saveFile(file);
		eventDTO.setThumbnailUrl(uploadFileName);
		
		Long eno = service.save(eventDTO);
		return Map.of("ENO", eno);
	}

	// 수정
	@PutMapping("/{eno}")
	public Map<String, String> update(@PathVariable Long eno,  EventDTO eventDTO) {
		// update는 새 파일이 왔는지 확인하고,
		// 새 파일이 있으면 저장 후 기존 파일과 교체한다.
		// 그리고 예전 파일이 더 이상 필요 없으면 deleteFile로 정리한다.
		//
		// 이런 부분이 실무에서 진짜 자주 꼬인다.
		// DB는 수정됐는데 예전 파일이 서버에 남아 떠다니는 "파일 찌꺼기" 문제가 생기기 쉽기 때문이다.
		// 그래서 여기선 "새 파일 저장 -> DB 업데이트 -> 이전 파일 정리" 흐름을 잘 보는 게 중요하다.
		// 순서 하나만 잘못 잡아도 파일 유실이나 찌꺼기 문제가 생길 수 있다.
		eventDTO.setEventNo(eno);
		log.info("Update:" + eventDTO);
		
		EventDTO oldEventDTO = service.findById(eno);
		String oldFileName = oldEventDTO.getThumbnailUrl();
		MultipartFile file = eventDTO.getFile();
		String currentUploadFileName = null;
		if(file != null && !file.isEmpty()) currentUploadFileName = fileUtil.saveFile(file);
		String uploadedFileName = eventDTO.getThumbnailUrl();
		if(currentUploadFileName != null && !currentUploadFileName.isEmpty()) uploadedFileName = currentUploadFileName;
		eventDTO.setThumbnailUrl(uploadedFileName);
		
		service.update(eventDTO);
		
		if(oldFileName != null && !oldFileName.isEmpty() && !oldFileName.equals(uploadedFileName)) {
			fileUtil.deleteFile(oldFileName);
		}
		return Map.of("RESULT", "SUCCESS");
	}

	// 삭제
	@DeleteMapping("/{eno}")
	public Map<String, String> delete(@PathVariable Long eno) {
		// 이벤트 삭제도 DB 삭제만 하고 끝내면 안 된다.
		// 연결된 썸네일 파일이 있다면 같이 지워야 저장소가 불필요하게 불어나지 않는다.
		// 이런 "DB + 파일 같이 정리" 감각은 실무에서 꽤 중요하다.
		// 초보자 때는 삭제를 너무 가볍게 보기 쉬운데,
		// 실무에선 삭제가 오히려 생성보다 더 민감할 때가 많다.
		// 특히 파일, 외부 스토리지, 연관 데이터가 얽힌 경우엔 더 그렇다.
		log.info("Delete: " + eno);
		String oldFileName = service.findById(eno).getThumbnailUrl();
		service.delete(eno);
		fileUtil.deleteFile(oldFileName);
		return Map.of("RESULT", "SUCCESS");
	}
	//하나의 이벤트만 가져옴
		@GetMapping("/{eno}")
		public EventDTO findById(@PathVariable Long eno) {
			// 상세 조회는 한 건만 가져오기 때문에 EventDTO 하나를 반환한다.
			// 목록과 상세가 왜 다른 DTO/응답 구조가 될 수 있는지도 같이 생각해 보면 좋다.
			// 목록 화면은 요약 정보만, 상세 화면은 본문/이미지/연결 쿠폰까지 더 많이 필요할 수 있다.
			// 그래서 "같은 이벤트인데도 화면 목적에 따라 응답 구조가 달라질 수 있다"는 감각이 중요하다.
			return service.findById(eno);
		}
}
