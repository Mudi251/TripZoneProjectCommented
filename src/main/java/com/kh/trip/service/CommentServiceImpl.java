package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.kh.trip.domain.Comment;
import com.kh.trip.domain.Inquiry;
import com.kh.trip.domain.User;
import com.kh.trip.dto.CommentDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.repository.CommentRepository;
import com.kh.trip.repository.InquiryRepository;
import com.kh.trip.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Service
@Slf4j
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
	// CommentServiceImpl:
	// 문의 답변(Comment) 등록/수정/삭제/목록 기능을 담당한다.
	// 이름은 댓글이지만, 실제론 문의에 달리는 답변 성격으로 보면 이해가 더 쉽다.

	private final CommentRepository commentRepository;
	private final UserRepository userRepository;
	private final InquiryRepository inquiryRepository;

	// findAll
	@Override
	public PageResponseDTO<CommentDTO> findAll(PageRequestDTO pageRequestDTO) {
		// 댓글 목록 + 페이지 정보 응답 만들기
		//
		// PageRequestDTO:
		// 프론트가 "몇 페이지를 보고 싶은지, 한 페이지에 몇 개를 볼지" 보내는 상자다.
		// 목록 화면에서는 이런 페이징 DTO가 거의 기본처럼 따라다닌다.

		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("commentNo").descending());
		// PageRequest.of(...):
		// Spring Data가 제공하는 정적 메서드다.
		// 입력값:
		// - 0부터 시작하는 페이지 번호
		// - 페이지 크기
		// - 정렬 조건
		//
		// 초보자가 자주 헷갈리는 포인트:
		// 화면은 1페이지부터 보이는데, 내부 라이브러리는 0부터 계산하는 경우가 많다.
		// 그래서 `page - 1` 같은 보정이 자주 들어간다.

		Page<Comment> result = commentRepository.findAll(pageable);

		List<CommentDTO> dtoList = result.getContent().stream().map(comment -> {
			return CommentDTO.builder().commentNo(comment.getCommentNo()).userNo(comment.getUser().getUserNo())
					.inquiryNo(comment.getInquiry().getInquiryNo()).content(comment.getContent()).build();
		}).collect(Collectors.toList());
		// 여기서는 Comment 엔티티를 그대로 안 보내고 CommentDTO로 다시 포장한다.
		// 이유는 프론트가 필요한 값만 깔끔하게 받게 하려는 목적도 있고,
		// 엔티티 구조를 그대로 노출하지 않으려는 목적도 있다.

		Long totalCount = result.getTotalElements();

		return PageResponseDTO.<CommentDTO>withAll().dtoList(dtoList) // 위에서 만든 dtoList를 담아줍니다
				.totalCount(totalCount).pageRequestDTO(pageRequestDTO).build();
	}

	// save
	@Override
	public Long save(CommentDTO commentDTO) {
		log.info(".............");
		// 저장 전에 실제 사용자와 문의가 존재하는지 먼저 확인한다.
		// 이런 확인이 없으면 존재하지 않는 문의에 댓글이 달리는 이상한 데이터가 생길 수 있다.
		User user = userRepository.findById(commentDTO.getUserNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 유저입니다."));
		Inquiry inquiry = inquiryRepository.findById(commentDTO.getInquiryNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 문의입니다."));
		// 이 검증을 왜 서비스에서 하느냐?
		// 컨트롤러는 "요청을 받는 입구"에 더 가깝고,
		// 실제로 저장 가능한 데이터인지 판단하는 건 서비스 책임에 더 가깝기 때문이다.

		Comment comment = Comment.builder().user(user).inquiry(inquiry).content(commentDTO.getContent()).build();
		Comment result = commentRepository.save(comment);
		// save(...) 반환값은 "저장된 엔티티"다.
		// 여기서 commentNo가 채워져 돌아오므로, 새 식별자를 바로 응답에 쓸 수 있다.
		return result.getCommentNo();
	}

	// update
	@Override
	public void update(CommentDTO commentDTO) {
		Optional<Comment> result = commentRepository.findById(commentDTO.getCommentNo());
		Comment comment = result.orElseThrow(() -> new RuntimeException("해당 댓글없음:" + commentDTO.getCommentNo()));

		comment.changeContent(commentDTO.getContent());
		// changeContent(...):
		// 엔티티 내부 메서드로 값을 바꾸는 방식이다.
		// 이런 패턴을 보면 "엔티티도 자기 상태를 바꾸는 책임을 어느 정도 가진다"는 감각을 익히기 좋다.
		log.info("DB 새로운 업데이트 번호" + commentDTO.getCommentNo());
		commentRepository.save(comment);
	}

	// delete
	@Override
	public void delete(Long cno) {
		// 여기서는 댓글을 물리 삭제한다.
		// 기능마다 soft delete / hard delete 선택이 다를 수 있다는 점도 같이 보면 좋다.
		Optional<Comment> result = commentRepository.findById(cno);
		Comment comment = result.orElseThrow(() -> new RuntimeException("해당 댓글 없음" + cno));
		commentRepository.delete(comment);
		log.info("댓글 완전 삭제 완료" + cno);
	}

}
