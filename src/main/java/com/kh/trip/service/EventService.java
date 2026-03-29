package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import org.modelmapper.internal.bytebuddy.asm.Advice.Return;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.dto.EventDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;

@Transactional
public interface EventService {
	// EventService:
	// 이벤트 콘텐츠의 목록, 저장, 수정, 삭제, 상세 조회를 다루는 계약서다.
	// 이벤트는 텍스트 본문만 있는 게 아니라 썸네일 파일, 노출 기간, 연결 쿠폰 같은 운영 요소가 붙기 쉬워서
	// 생각보다 서비스 책임이 꽤 분명한 편이다.

	// findAll(...)은 이벤트 목록을 페이지 단위로 조회한다.
	// 입력값 PageRequestDTO 안에는 page, size 같은 목록 조회 조건이 들어간다.
	// 반환값 PageResponseDTO<EventDTO>는 이벤트 목록과 페이지 정보를 함께 담는다.
	// 운영 콘텐츠 목록 화면을 떠올리면 이해가 쉽다.
	PageResponseDTO<EventDTO> findAll(PageRequestDTO pageRequestDTO);

	// save(...)는 새 이벤트를 저장한다.
	// 입력값 EventDTO 안에는 제목, 본문, 썸네일, 연결 쿠폰 정보 같은 값이 들어갈 수 있다.
	// 반환값 Long은 새 이벤트 번호다.
	// 이벤트는 파일 저장과 DB 저장이 같이 엮일 수 있어서, 겉보기보다 실무 포인트가 많다.
	Long save(EventDTO eventDTO);

	// update(...)는 기존 이벤트를 수정한다.
	// 파일 교체, 노출 기간 변경, 연결 정보 수정처럼 한 번에 여러 가지가 바뀔 수 있는 자리라고 생각하면 좋다.
	// 그래서 이벤트 수정은 단순 제목 변경보다 조금 더 무거운 기능으로 보는 게 맞다.
	void update(EventDTO eventDTO);

	// delete(...)는 이벤트를 삭제한다.
	// 실제 구현을 보면 DB 데이터뿐 아니라 연결 파일 정리까지 같이 생각해야 할 수 있다.
	// 실무에서 콘텐츠 삭제는 파일 찌꺼기 문제와 자주 연결된다.
	void delete(Long eno);

	// findById(...)는 이벤트 한 건 상세 조회다.
	// 목록은 여러 건이지만 상세는 한 건만 필요하므로 EventDTO 하나를 돌려준다.
	// 프론트 상세 화면이나 수정 폼 진입 때 자주 쓰인다고 생각하면 된다.
	EventDTO findById(Long eno);
	
	
}
