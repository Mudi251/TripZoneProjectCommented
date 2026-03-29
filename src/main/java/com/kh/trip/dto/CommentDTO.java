package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentDTO {
	// CommentDTO:
	// 문의 답변(Comment) 등록/수정/조회에 쓰는 DTO다.
	//
	// Comment 엔티티의 핵심은
	// "어느 문의에 달린 답변인가(inquiryNo), 누가 썼는가(userNo), 내용이 무엇인가(content)"
	// 이 세 가지라고 보면 된다.
	// 그래서 DTO도 딱 그 흐름에 맞춰 단순하게 구성되어 있다.
	//
	// 초보자 포인트:
	// 답변(Comment)은 짧아 보여도, 실제로는 문의(Inquiry)와 연결돼 있다는 점이 중요하다.
	// 그래서 commentNo만 보는 게 아니라 inquiryNo를 같이 보는 습관을 들이면
	// "이 답변이 어느 질문 아래에 붙는지" 흐름이 더 잘 잡힌다.
	//
	// 실무에선 여기서 자주 실수하는 게
	// "답변 내용만 바꾸면 되겠지" 하고 inquiry 연결을 가볍게 보는 경우다.
	// 그런데 문의 시스템은 누가 어떤 문의에 답했는지가 꽤 중요해서
	// 관계를 같이 보는 감각이 꼭 필요하다.

	// commentNo:
	// 답변 식별 번호
	private Long commentNo;
	// inquiryNo:
	// 이 답변이 달린 문의 번호
	private Long inquiryNo;
	// userNo:
	// 답변 작성자 번호
	private Long userNo;
	// content:
	// 실제 답변 본문
	private String content;
}
