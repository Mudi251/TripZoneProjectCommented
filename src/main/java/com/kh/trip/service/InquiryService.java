package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import com.kh.trip.dto.InquiryDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;

public interface InquiryService {
	// InquiryService:
	// 문의 기능의 저장, 목록, 수정, 삭제, 상세 조회를 정의한 계약서다.
	// 문의는 단순 게시글처럼 보여도
	// 작성자, 상태, 답변 여부, soft delete 같은 운영 흐름이 붙기 쉬워서
	// 생각보다 서비스 규칙이 중요한 영역이다.

	// save(...)는 새 문의를 저장한다.
	// 입력값 InquiryDTO 안에는 제목, 내용, 작성자 번호 같은 정보가 들어갈 수 있다.
	// 반환값 Long은 새 문의 번호다.
	// 프론트 입장에서는 "문의 등록 성공"처럼 보이지만,
	// 서비스 안에서는 누가 작성했는지, 어떤 타입의 문의인지 같은 규칙이 같이 엮일 수 있다.
	Long save(InquiryDTO inquiryDTO);

	// findAll(...)은 전체 문의 목록을 페이지 단위로 조회한다.
	// 관리자 화면이나 운영 목록 화면과 잘 연결되는 메서드다.
	// 반환값 PageResponseDTO<InquiryDTO>를 보면
	// "문의 여러 건 + 페이지 정보"를 함께 준다고 읽으면 된다.
	PageResponseDTO<InquiryDTO> findAll(PageRequestDTO pageRequestDTO);

	// findByUserId(...)는 특정 사용자의 문의만 따로 보는 메서드다.
	// 입력값 userNo는 누구의 문의를 볼지 나타내고,
	// pageRequestDTO는 페이지 조건을 담는다.
	// 같은 Inquiry 기능이라도 "전체 목록"과 "사용자별 목록"을 분리하는 이유는
	// 실제 화면 목적이 다르기 때문이다.
	PageResponseDTO<InquiryDTO> findByUserId(Long userNo, PageRequestDTO pageRequestDTO);

	// update(...)는 특정 문의를 수정한다.
	// inquiryNo로 수정 대상을 식별하고,
	// inquiryDTO로 변경 내용을 전달한다.
	// 수정 기능은 겉보기엔 단순해도 "답변 전까지만 수정 가능" 같은 정책이 붙을 수 있다.
	void update(Long inquiryNo, InquiryDTO inquiryDTO);

	// delete(...)는 문의를 삭제하거나 비활성화한다.
	// 실제 구현이 soft delete인지 물리 삭제인지는 구현체를 같이 봐야 정확하다.
	// 실무에서는 고객 문의 이력을 남겨야 할 때가 많아서 soft delete가 꽤 자주 쓰인다.
	void delete(Long inquiryNo);

	// findById(...)는 문의 한 건 상세 조회다.
	// 목록은 여러 건이라 페이지 응답이 필요하지만,
	// 상세는 InquiryDTO 하나면 충분하다는 점도 같이 보자.
	InquiryDTO findById(Long inquiryNo);
}
