package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.util.List;

import com.kh.trip.dto.LodgingDTO;

public interface LodgingService {

	// LodgingService:
	// 숙소 등록, 조회, 수정, 삭제, 검색을 다루는 계약서다.
	// 숙소는 단일 엔티티처럼 보여도 이미지, 객실, 호스트, 위치 정보가 다 얽혀 있어서
	// 생각보다 역할이 큰 서비스다.

	// createLodging(...)은 새 숙소를 등록한다.
	// 입력값 LodgingDTO 안에는 숙소 본체 정보뿐 아니라 이미지 파일, 객실 목록까지 같이 들어올 수 있다.
	// 반환값도 LodgingDTO인데, 저장 후 정리된 형태의 화면용 응답이라고 보면 된다.
	LodgingDTO createLodging(LodgingDTO lodgingDTO);

	// getLodging(...)은 숙소 한 건을 조회한다.
	// 상세 보기나 수정 화면 진입 때 자주 쓰이는 메서드다.
	LodgingDTO getLodging(Long lodgingNo);

	// getAllLodgings()는 전체 숙소 목록 조회다.
	// 메인 목록 화면이나 운영 목록 화면과 잘 연결되는 기본 메서드다.
	List<LodgingDTO> getAllLodgings();

	// getLodgingsByRegion(...)은 지역 필터 기반 조회다.
	// 사용자는 "서울", "부산"처럼 지역을 먼저 고르는 경우가 많아서 실제 서비스에서도 자주 쓰인다.
	List<LodgingDTO> getLodgingsByRegion(String region);

	// searchLodgingsByName(...)은 키워드 검색 메서드다.
	// 검색은 처음엔 단순해 보여도 나중에 조건이 늘어나면서 금방 복잡해질 수 있는 영역이다.
	List<LodgingDTO> searchLodgingsByName(String keyword);

	// updateLodging(...)은 기존 숙소를 수정한다.
	// 파일, 이미지 유지/삭제, 상태 변경까지 함께 얽힐 수 있어서
	// 단순 텍스트 수정보다 생각보다 무거운 기능이다.
	LodgingDTO updateLodging(Long lodgingNo, LodgingDTO lodgingDTO);
	
	// deleteLodging(...)은 숙소 삭제 또는 비활성화 흐름을 맡는다.
	// 실제 구현을 보면 파일 정리나 상태 전환까지 같이 봐야 할 수 있다.
	void deleteLodging(Long lodgingNo);
	
	// getLodgingDetail(...)은 상세 전용 조회 메서드다.
	// 목록용 조회와 상세용 조회를 나누는 이유는,
	// 화면에 필요한 정보량이 다를 수 있기 때문이다.
	LodgingDTO getLodgingDetail(Long lodgingNo);

}
