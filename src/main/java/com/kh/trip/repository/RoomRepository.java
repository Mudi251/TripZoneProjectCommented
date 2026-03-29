package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.kh.trip.domain.Room;
import com.kh.trip.domain.enums.RoomStatus;

import jakarta.persistence.LockModeType;

public interface RoomRepository extends JpaRepository<Room, Long> {
	// RoomRepository:
	// Room 엔티티 조회/저장을 담당한다.
	// 숙소 상세에서 객실 목록을 보여줄 때도 쓰고,
	// 예약 생성 시 roomNo로 실제 객실 엔티티를 찾을 때도 사용한다.

	// 특정 숙소 번호에 해당하는 객실 목록 조회
	// Lodging 1개에 여러 Room이 연결되므로, 숙소 상세 페이지에서 자주 필요한 조회다.
	List<Room> findByLodging_LodgingNo(Long lodgingNo);

	// roomNo 오름차순으로 전체 객실 조회
	// OrderByRoomNoAsc는 "roomNo 기준 오름차순 정렬"이라는 뜻이다.
	List<Room> findAllByOrderByRoomNoAsc();

	// 특정 상태에 해당하는 객실 목록을 roomNo 오름차순으로 조회
	List<Room> findByStatusOrderByRoomNoAsc(RoomStatus status);

	// 객실명에 keyword가 포함된 객실 목록을 roomNo 오름차순으로 조회
	List<Room> findByRoomNameContainingOrderByRoomNoAsc(String keyword);

	// 특정 숙소 번호 + 특정 상태에 해당하는 객실 목록을 roomNo 오름차순으로 조회
	// 메서드 이름이 길어도 겁먹을 필요 없다.
	// 엔티티 관계와 조건을 그대로 이어 붙였다고 생각하면 읽힌다.
	List<Room> findByLodging_LodgingNoAndStatusOrderByRoomNoAsc(Long lodgingNo, RoomStatus status);

	// 같은 객실에 동시에 예약 요청이 들어올 때 충돌을 줄이기 위해 row lock을 건다.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	// findByRoomNo():
	// 예약 생성 시 가장 중요한 조회 중 하나다.
	// roomNo로 실제 Room 엔티티를 찾고,
	// 동시에 비관적 락(PESSIMISTIC_WRITE)을 걸어 동시 예약 충돌 가능성을 줄인다.
	// 이걸 빼먹으면 마지막 1개 방에 두 명이 동시에 들어와 둘 다 성공하는 식의 오버부킹 문제가 날 수 있다.
	Optional<Room> findByRoomNo(Long roomNo);

}
