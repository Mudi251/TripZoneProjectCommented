package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.RoomImage;

public interface RoomImageRepository extends JpaRepository<RoomImage, Long> {
	// RoomImageRepository:
	// 객실 이미지 테이블을 담당한다.
	// Room 본체와 이미지를 따로 관리하는 구조를 이해하는 데 좋은 예제다.
	// "객실 정보"와 "객실 이미지"를 굳이 분리하는 이유는 실무에서 이미지가 늘 가변적이기 때문이다.
	// 객실 하나에 이미지가 여러 장 붙을 수 있고, 순서도 바뀌고, 일부만 삭제되기도 한다.
	// 이런 걸 Room 엔티티 한쪽에 문자열 몇 개로 우겨 넣기 시작하면 나중에 유지보수가 금방 힘들어진다.
	// 처음엔 번거로워 보여도 이렇게 repository를 따로 두는 편이 훨씬 덜 꼬인다.

	// 특정 객실 번호의 이미지들을 정렬 순서대로 조회
	// sortOrder까지 같이 읽는 이유는 프론트에서 같은 순서로 보여줘야 하기 때문이다.
	// 메서드 이름을 끊어 읽으면:
	// findBy = 조회한다
	// Room_RoomNo = 연관된 room의 roomNo를 조건으로 삼는다
	// OrderBySortOrderAsc = sortOrder 오름차순으로 정렬한다
	// 초보자 때는 이런 메서드 이름이 너무 길어서 겁먹기 쉬운데,
	// JPA가 "메서드 이름 자체를 쿼리 문장처럼 해석한다"는 감각을 여기서 익혀 두면 정말 편하다.
	List<RoomImage> findByRoom_RoomNoOrderBySortOrderAsc(Long roomNo);

	// 특정 객실 번호의 이미지 전체 삭제
	// 객실 수정 시 "기존 이미지 전부 갈아끼우기" 패턴에서 자주 쓴다.
	// 다만 여기서 주의할 점이 있다.
	// DB 행만 지우고 실제 파일 삭제를 빼먹으면 서버 디스크에는 안 쓰는 이미지 찌꺼기가 계속 남는다.
	// 그래서 실무에서는 "DB 삭제"와 "실제 파일 삭제"가 항상 같이 가는지 꼭 확인해야 한다.
	void deleteByRoom_RoomNo(Long roomNo);

}
