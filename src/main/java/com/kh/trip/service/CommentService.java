package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import com.kh.trip.dto.CommentDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;

import jakarta.transaction.Transactional;

@Transactional
public interface CommentService {
	// @Transactional:
	// 이 서비스 메서드들이 하나의 트랜잭션 경계 안에서 동작하게 하겠다는 뜻이다.
	// 댓글은 비교적 단순해 보여도, 저장/수정/삭제가 DB 작업과 바로 연결되므로 이런 경계가 중요하다.

	// findAll(...)은 댓글 목록을 페이지 단위로 조회한다.
	// 입력값 PageRequestDTO 안에는 page, size 같은 조회 조건이 들어간다.
	// 반환값 PageResponseDTO<CommentDTO>는 댓글 목록과 페이지 정보를 함께 돌려준다.
	// 초보자라면 "댓글 여러 건 + 페이지 정보"가 한 응답 상자 안에 담긴다고 생각하면 편하다.
	PageResponseDTO<CommentDTO> findAll(PageRequestDTO pageRequestDTO);

	// save(...)는 새 댓글을 저장한다.
	// 입력값 CommentDTO는 화면에서 받은 댓글 내용, 작성자 정보, 대상 글 번호 같은 값을 담을 수 있다.
	// 반환값 Long은 새 댓글 번호다.
	// 겉보기에 작은 기능이라도, 실제론 어떤 대상에 달리는 댓글인지 연결 관계가 중요하다.
	Long save(CommentDTO commentDTO);

	// update(...)는 기존 댓글 내용을 수정한다.
	// 반환값은 없지만, "일이 단순하다"는 뜻은 아니다.
	// 수정 대상 식별과 내용 변경이 함께 맞물리기 때문에, 구현체를 읽으면 방어 로직이 꽤 중요하다.
	void update(CommentDTO commentDTO);

	// delete(...)는 댓글을 삭제한다.
	// 이런 메서드는 실무에서 물리 삭제인지 soft delete인지도 같이 봐야 한다.
	// 화면에선 "삭제" 버튼 하나지만, 실제 정책은 프로젝트마다 꽤 다르다.
	void delete(Long cno);

}
