package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.WishListDTO;

public interface WishListService {
	// WishListService:
	// 찜 목록 조회, 찜 추가/취소, 삭제를 다루는 계약서다.
	// 위시리스트는 작아 보여도 사용자 행동 데이터를 다루는 중요한 기능이다.
	// 사용자가 무엇을 찜했는지는 나중에 추천, 재방문 유도, 마케팅과도 연결될 수 있다.

	// 특정 사용자의 위시리스트 목록을 페이지 단위로 조회한다.
	// 입력값:
	// - userNo: 누구의 찜 목록인지
	// - pageRequestDTO: 몇 페이지를 볼지
	// 반환값:
	// - PageResponseDTO<WishListDTO>: 목록 + 페이지 정보
	//
	// 위시리스트도 한 건이 아니라 여러 건일 수 있으니 List/페이지 감각이 중요하다.
	PageResponseDTO<WishListDTO> findAll(Long userNo, PageRequestDTO pageRequestDTO);

	// 이름은 save지만, 구현체에서는 toggle처럼 동작할 수 있다.
	// 즉 "없으면 추가하고, 이미 있으면 취소"처럼 설계하는 팀도 많다.
	// 초보자 때는 save라는 이름 하나만 보고 단순 insert라고 생각하기 쉬운데,
	// 실제 구현체를 같이 보면 서비스 메서드 이름과 내부 동작이 꼭 1대1은 아니라는 걸 배우게 된다.
	Long save(WishListDTO wishListDTO);

	// delete(...)는 특정 찜 데이터를 제거한다.
	// 다만 실무에선 save를 toggle처럼 쓴다면 이 메서드가 꼭 화면에서 직접 쓰이지 않을 수도 있다.
	// 그래서 인터페이스는 "가능한 동작 목록"이라고 보는 편이 좋다.
	void delete(Long wno);
}
