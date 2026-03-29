package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long>{
	// CommentRepository:
	// 댓글(Comment) 엔티티를 DB에서 읽고 쓰는 창구다.
	// 파일은 짧지만, Page와 Pageable 감각을 익히기엔 오히려 좋은 예제다.

	// findAll(Pageable pageable)은 댓글 전체를 페이지 단위로 조회하는 메서드다.
	// 입력값:
	// - pageable: 몇 페이지, 몇 개씩, 어떤 정렬로 볼지 담은 객체
	// 반환값:
	// - Page<Comment>: 댓글 목록 + 전체 페이지 정보
	//
	// 여기서 Page와 List를 구분하는 감각도 중요하다.
	// List는 그냥 여러 건 묶음이지만,
	// Page는 "현재 페이지 정보, 전체 개수, 다음 페이지 여부"까지 같이 담는 상자다.
	//
	// 초보자는 findAll이라는 이름만 보고 "그냥 전부 다 가져오나?" 하고 생각하기 쉬운데,
	// Pageable이 들어오면 실제로는 페이지 단위로 잘라서 가져온다고 이해하면 된다.
	Page<Comment> findAll(Pageable pageable);

}
