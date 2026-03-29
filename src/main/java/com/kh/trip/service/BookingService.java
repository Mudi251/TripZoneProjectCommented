package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import com.kh.trip.dto.BookingDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;

public interface BookingService {

	// save(...)는 예약 생성 요청을 받아 실제 예약을 저장하고,
	// 최종적으로 새 예약 번호를 돌려주는 메서드다.
	// 입력값은 BookingDTO인데, 이 안에는 보통 방 번호, 날짜, 인원 같은 예약 정보가 담긴다.
	// 반환값은 Long 타입의 bookingNo다.
	//
	// 초보자가 여기서 자주 하는 오해는
	// "컨트롤러가 바로 Repository.save() 하면 안 되나?" 하는 건데,
	// 예약은 날짜 겹침, 방 상태, 가격 계산, 취소 정책처럼 중간 규칙이 많아서
	// 보통 Service 계층에서 처리하는 게 맞다.
	Long save(BookingDTO bookingDTO);

	// findById(...)는 예약 번호로 예약 한 건을 찾는 메서드다.
	// 입력값은 bookingNo, 즉 예약을 구별하는 번호다.
	// 반환값은 BookingDTO 하나다.
	//
	// "한 건 조회"이기 때문에 List가 아니라 DTO 하나를 돌려준다는 점도 같이 보면 좋다.
	BookingDTO findById(Long bookingNo);
	
	// findByUserId(...)는 "이 사용자의 예약 목록"을 페이지 단위로 조회하는 메서드다.
	// 입력값:
	// - userNo: 어떤 사용자의 예약을 볼지
	// - pageRequestDTO: 몇 페이지, 몇 개씩 볼지
	// 반환값:
	// - PageResponseDTO<BookingDTO>: 예약 목록 + 페이지 정보
	//
	// 여기서 제네릭이 왜 중요한지도 같이 보면 좋다.
	// PageResponseDTO라는 공통 상자 안에 이번에는 BookingDTO 목록이 들어간다는 뜻이다.
	PageResponseDTO<BookingDTO> findByUserId(Long userNo,PageRequestDTO pageRequestDTO);

	// findByHostNo(...)는 숙소 판매자(호스트) 입장에서 예약 목록을 조회할 때 쓰는 메서드다.
	// 사용자용 조회와 비슷해 보여도, 실제로는 조회 조건과 권한 관점이 다를 수 있다.
	// 이런 차이를 구분해서 메서드를 나누는 습관이 실무에서 꽤 중요하다.
	PageResponseDTO<BookingDTO> findByHostNo(Long hostNo, PageRequestDTO pageRequestDTO);

	// cancelBooking(...)은 특정 예약을 취소 처리하는 메서드다.
	// 반환값은 없지만, "일이 없다는 뜻"은 아니다.
	// 실제로는 예약 상태 변경, 결제 상태 확인, 환불 여부 판단 같은 후속 로직이 붙을 수 있다.
	//
	// 초보자는 반환값이 void면 단순하다고 생각하기 쉬운데,
	// 실무에서는 오히려 상태를 많이 건드리는 메서드가 void인 경우도 많다.
	void cancelBooking(Long bookingNo);
	
	// complete(...)는 숙박 완료 같은 최종 상태 전환에 쓰이는 메서드다.
	// 예약은 생성만 중요한 게 아니라,
	// 대기 -> 승인 -> 취소/완료 같은 상태 흐름을 끝까지 관리해야 한다.
	// 그래서 이런 상태 전환 메서드가 따로 존재한다.
	void complete(Long bookingNo);

}
