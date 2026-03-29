package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;

import com.kh.trip.domain.enums.RoomStatus;
import com.kh.trip.dto.RoomDTO;

public interface RoomService {
	// RoomService:
	// 객실 CRUD와 검색/상태조회 기능을 정의한 계약서다.
	// 메서드 목록만 봐도 객실이 단순한 테이블이 아니라 이미지, 상태, 숙소 연결까지 함께 관리된다는 걸 느낄 수 있다.
	//
	// 객실은 초보자 입장에선 "숙소 안에 붙은 하위 데이터"처럼 보이기 쉽다.
	// 그런데 실제 예약은 숙소 전체가 아니라 객실 단위로 잡히는 경우가 많아서,
	// 생각보다 서비스 책임이 분명한 편이다.

	// createRoom(...)은 새 객실을 만드는 메서드다.
	// 입력값 RoomDTO 안에는 객실명, 가격, 수용 인원, 상태, 어떤 숙소에 속하는지 같은 정보가 들어갈 수 있다.
	// 반환값도 RoomDTO인데, 보통 저장 후 생성된 roomNo나 정리된 필드가 담긴 결과라고 생각하면 된다.
	// 이런 "입력도 DTO, 출력도 DTO" 패턴은 화면 친화적인 구조를 유지하는 데 도움이 된다.
	RoomDTO createRoom(RoomDTO createDTO);

	// getRoomsByLodgingNo(...)는 특정 숙소에 속한 객실 목록을 조회한다.
	// 입력값 lodgingNo는 "어느 숙소의 방을 볼지"를 뜻하고,
	// 반환값은 여러 객실이므로 List<RoomDTO>다.
	// 숙소 상세 페이지에서 객실 카드 목록을 그릴 때 자주 연결되는 메서드라고 생각하면 쉽다.
	List<RoomDTO> getRoomsByLodgingNo(Long lodgingNo);

	// getRoomDetail(...)은 객실 한 건 상세 조회다.
	// roomNo 하나를 받아 RoomDTO 하나를 돌려준다.
	// 목록 화면이 아니라 "객실 상세"나 "수정 폼 진입" 같은 흐름과 잘 연결된다.
	RoomDTO getRoomDetail(Long roomNo);

	// updateRoom(...)은 기존 객실을 수정한다.
	// 입력값이 둘인 이유는
	// - roomNo: 무엇을 수정할지
	// - updateDTO: 무엇으로 바꿀지
	// 를 분리해서 보기 위해서다.
	// 실무에서는 식별자와 변경 내용을 이렇게 나눠 보는 습관이 꽤 중요하다.
	RoomDTO updateRoom(Long roomNo, RoomDTO updateDTO);

	// deleteRoom(...)은 객실을 삭제하거나 비활성화하는 역할을 맡는다.
	// 실제 구현이 물리 삭제인지 상태 변경인지는 구현체를 같이 봐야 한다.
	// 객실은 예약과 연결되기 쉬워서, 실무에서는 진짜 삭제보다 상태 전환이 더 안전할 때가 많다.
	void deleteRoom(Long roomNo);

	// getAllRooms()는 전체 객실 목록 조회다.
	// 관리자 화면이나 운영 도구 쪽에서 더 자주 쓸 가능성이 크다.
	List<RoomDTO> getAllRooms();

	// getRoomsByStatus(...)는 특정 상태의 객실만 조회한다.
	// 예를 들어 AVAILABLE, HIDDEN, SOLD_OUT 같은 enum 상태값을 기준으로 걸러볼 수 있다.
	// 이런 메서드를 보면 "상태값이 왜 중요한지"도 같이 보이기 시작한다.
	List<RoomDTO> getRoomsByStatus(RoomStatus status);

	// searchRoomsByName(...)은 키워드로 객실명을 검색한다.
	// 입력값 keyword는 보통 프론트 검색창에서 들어온 문자열이다.
	// 검색 기능은 처음엔 단순해 보여도 나중에 조건이 많아지면서 금방 복잡해질 수 있다.
	List<RoomDTO> searchRoomsByName(String keyword);

	// getRoomsByLodgingNoAndStatus(...)는 두 조건을 함께 보는 메서드다.
	// "어느 숙소의", "어떤 상태 객실인지"를 동시에 좁혀서 조회한다.
	// 이런 식으로 조건이 2개, 3개 붙기 시작하면 서비스/리포지토리 역할 분리가 왜 중요한지도 더 잘 보인다.
	List<RoomDTO> getRoomsByLodgingNoAndStatus(Long lodgingNo, RoomStatus status);
}
