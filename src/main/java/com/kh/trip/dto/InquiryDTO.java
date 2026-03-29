package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.time.LocalDateTime;

import com.kh.trip.domain.enums.InquiryStatus;
import com.kh.trip.domain.enums.InquiryType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InquiryDTO {
	// InquiryDTO:
	// 문의 등록, 문의 목록, 문의 상세에서 쓰는 DTO다.
	//
	// Inquiry 엔티티에서 필요한 필드를 꺼내 화면/API용으로 옮긴 구조라고 보면 된다.
	// 특히 title, type, content, status, regDate는 문의 화면에서 거의 기본 세트처럼 같이 움직인다.
	//
	// 문의 기능은 처음엔 단순 게시판처럼 보여도,
	// 실제로는 문의 유형, 처리 상태, 수정 시각 같은 운영 포인트가 같이 들어온다.
	// 이런 DTO를 잘 보면 "운영 기능이 붙은 게시판" 감각을 익히기 좋다.

	// inquiryNo:
	// 문의 식별 번호
	private Long inquiryNo;
	// userNo:
	// 문의 작성자 번호
	private Long userNo;
	// title:
	// 문의 제목
	private String title;
	// inquiryType:
	// 문의 종류. 예: 예약, 결제, 계정 등
	private InquiryType inquiryType;
	// content:
	// 문의 본문
	private String content;
	// status:
	// 문의 상태. 처리 전/처리 중/완료 같은 흐름이 될 수 있다.
	private InquiryStatus status;
	// regDate:
	// 문의 등록 시각
	private LocalDateTime regDate;
	// updDate:
	// 문의 수정 시각
	private LocalDateTime updDate;
	//
	// regDate, updDate:
	// 문의가 언제 등록됐고 언제 수정됐는지 보여주기 위한 값이다.
	// 사용자 입장에서는 "내가 언제 남긴 문의지?"가 꽤 중요해서 이런 시간 필드도 자주 화면에 노출된다.
}
