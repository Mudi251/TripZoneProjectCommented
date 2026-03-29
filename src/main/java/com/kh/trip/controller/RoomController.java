package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.domain.enums.RoomStatus;
import com.kh.trip.dto.RoomDTO; 
import com.kh.trip.service.RoomService;

import lombok.RequiredArgsConstructor;

@RequestMapping("/api/rooms")
@RestController
@RequiredArgsConstructor
public class RoomController {
	// RoomController:
	// 객실 생성/조회/수정/삭제 요청의 입구다.
	// 프론트에서 객실 관리 화면을 만든다면 거의 반드시 이쪽을 보게 된다.
	// 그리고 객실은 숙소 시스템에서 진짜 중요한 단위다.
	// 예약은 결국 "숙소"가 아니라 "객실" 기준으로 잡히는 경우가 많아서,
	// 이 컨트롤러를 읽을 때는 숙소와 객실을 구분하는 감각을 꼭 같이 가져가면 좋다.

	private final RoomService roomService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public RoomDTO createRoom(@RequestBody RoomDTO roomDTO) { 
		// 객실 등록
		// RoomDTO를 받아 서비스에 넘기고, 저장된 결과를 다시 RoomDTO로 돌려준다.
		// 여기서도 DTO는 화면 입력값을 모으는 상자 역할을 한다.
		// 객실 등록 화면은 보통 이름, 가격, 최대 인원, 상태, 숙소 번호 같은 일부 값만 보내기 때문에
		// Entity보다 DTO가 훨씬 자연스럽다.
		// 그리고 @ResponseStatus(HttpStatus.CREATED)는 "새로 생성됐다"는 의미의 201 상태코드를 돌려주겠다는 뜻이다.
		// 초보자 때는 200만 성공이라고 생각하기 쉬운데, 생성 성공은 201로 구분하는 습관도 중요하다.
		return roomService.createRoom(roomDTO); 
	}

	@GetMapping("/lodging/{lodgingNo}")
	public List<RoomDTO> getRoomsByLodgingNo(@PathVariable Long lodgingNo) { 
		// 특정 숙소 상세 화면에서 "이 숙소의 방 목록"을 그릴 때 자주 쓰는 흐름이다.
		// 숙소 하나 안에 객실이 여러 개 있을 수 있다는 점이 여기서 자연스럽게 보인다.
		// 그래서 반환 타입도 RoomDTO 하나가 아니라 List<RoomDTO> 다.
		return roomService.getRoomsByLodgingNo(lodgingNo); 
	}

	@GetMapping("/{roomNo}")
	public RoomDTO getRoomDetail(@PathVariable Long roomNo) { 
		// 단건 상세는 "식별자 하나 -> DTO 하나" 패턴의 가장 전형적인 예다.
		// 이런 기본 패턴을 여러 controller에서 계속 반복해서 보면 URL 설계 감각도 같이 좋아진다.
		return roomService.getRoomDetail(roomNo); 
	}

	@PatchMapping("/{roomNo}")
	public RoomDTO updateRoom(@PathVariable Long roomNo, @RequestBody RoomDTO roomDTO) { 
		// PATCH는 일부 수정 의미로 많이 쓰인다.
		// PUT과 PATCH 차이는 팀마다 다르게 쓰기도 하지만, 보통 PATCH가 부분 수정에 더 가깝다.
		// 여기서도 URL의 roomNo와 본문 DTO를 함께 쓰는 패턴이 반복된다.
		// 이런 구조는 다른 수정 API에서도 계속 나오니까 눈에 익혀두면 좋다.
		// 실무에서는 여기서 권한 검증이나 "이미 예약 중인 객실은 일부 속성 수정 제한" 같은 규칙이 붙기도 한다.
		return roomService.updateRoom(roomNo, roomDTO); 
	}

	@DeleteMapping("/{roomNo}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteRoom(@PathVariable Long roomNo) {
		// 객실 삭제도 실제 서비스에선 신중해야 한다.
		// 이미 예약 기록과 연결된 객실이면 진짜 삭제보다 상태 비활성화가 더 나을 수도 있기 때문이다.
		// @ResponseStatus(HttpStatus.NO_CONTENT)는 성공했지만 응답 본문은 없다는 뜻이다.
		// 삭제 API에서 자주 보이는 패턴이라 익숙해져 두면 좋다.
		roomService.deleteRoom(roomNo);
	}

	@GetMapping
	public List<RoomDTO> getAllRooms() { 
		// 관리 화면용 전체 목록 조회로 보면 이해하기 쉽다.
		return roomService.getAllRooms(); 
	}

	@GetMapping("/status/{status}")
	public List<RoomDTO> getRoomsByStatus(@PathVariable RoomStatus status) { 
		// @PathVariable RoomStatus status:
		// 경로 문자열을 enum으로 바로 변환해서 받는 방식이다.
		// 예: /api/rooms/status/AVAILABLE
		// 이런 enum 바인딩은 처음엔 신기하게 느껴질 수 있는데,
		// 문자열을 아무 값이나 받지 않고 정해진 상태값으로 제한하는 데 도움이 된다.
		// 이런 enum 바인딩은 "입력값을 자유 문자열로 풀어두지 않는다"는 점에서 꽤 안전한 선택이다.
		return roomService.getRoomsByStatus(status); 
	}

	@GetMapping("/search")
	public List<RoomDTO> searchRoomsByName(@RequestParam String keyword) {
		// @RequestParam:
		// URL 쿼리스트링 값을 꺼내는 방식이다.
		// 예: /api/rooms/search?keyword=스위트
		// 검색은 대부분 "부분 문자열"이나 "조건 조합"으로 커지기 쉬워서,
		// 처음엔 단순해 보여도 나중에 복잡해질 가능성이 높은 API다.
		// 그래서 이런 메서드는 나중에 필터가 더 붙을 여지가 있는 자리라고 생각하면 좋다.
		return roomService.searchRoomsByName(keyword); 
	}

	@GetMapping("/lodging/{lodgingNo}/status/{status}")
	public List<RoomDTO> getRoomsByLodgingNoAndStatus(@PathVariable Long lodgingNo,
			@PathVariable RoomStatus status) { 
		// 경로 변수 2개를 동시에 받는 예제다.
		// URL 설계를 잘 보면 "어떤 숙소의 어떤 상태 객실"인지 읽히게 만들려는 의도가 보인다.
		// 이런 URL은 처음엔 길어 보여도, 의미가 드러나는 경로를 만드는 훈련으로 보면 꽤 좋다.
		return roomService.getRoomsByLodgingNoAndStatus(lodgingNo, status); 
	}
}
