package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.Inquiry;
import com.kh.trip.domain.User;
import com.kh.trip.domain.enums.InquiryStatus;
import com.kh.trip.dto.InquiryDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.repository.InquiryRepository;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class InquiryServiceImpl implements InquiryService {
	// InquiryServiceImpl:
	// 사용자가 남긴 문의를 저장하고, 목록으로 보여 주고, 수정/삭제까지 다루는 서비스다.
	// 겉으로 보기엔 게시판 비슷해 보이지만,
	// 실제로는 본인 문의만 보여야 하고, 삭제도 보통 상태값으로 관리하는 경우가 많다.
	private final InquiryRepository repository;
	private final UserRepository userRepository;

	@Override
	public Long save(InquiryDTO inquiryDTO) {
		// save():
		// 문의 등록.
		// DTO는 화면에서 넘어온 상자일 뿐이라, 실제 저장 전에 엔티티로 다시 바꿔야 한다.
		// 문의도 결국 사용자가 만든 기록이기 때문에
		// 누구 문의인지(User 연결)와 현재 상태(PENDING 시작)가 같이 저장돼야 운영 흐름이 자연스럽다.
		Inquiry inquiry = dtoToEntity(inquiryDTO);
		return repository.save(inquiry).getInquiryNo();
	}

	@Override
	public PageResponseDTO<InquiryDTO> findAll(PageRequestDTO pageRequestDTO) {
		// 전체 문의 목록:
		// 관리자 화면에서 자주 쓰일 가능성이 높다.
		// 여기서도 PageRequest.of(...)로 1페이지/2페이지 같은 화면 개념을
		// 스프링이 이해하는 Pageable 객체로 바꾸는 흐름이 반복된다.
		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("inquiryNo").descending());
		Page<Inquiry> result = repository.findAll(pageable);
		List<InquiryDTO> dtoList = entityToDTO(result);
		return PageResponseDTO.<InquiryDTO>withAll()
				.dtoList(dtoList)
				.pageRequestDTO(pageRequestDTO)
				.totalCount(result.getTotalElements())
				.build();
	}

	@Override
	public PageResponseDTO<InquiryDTO> findByUserId(Long userNo, PageRequestDTO pageRequestDTO) {
		// 사용자별 문의 목록:
		// 마이페이지의 "내 문의 보기" 같은 흐름에 해당한다.
		// DELETE 상태를 제외하는 이유는 이미 지운 문의를 기본 목록에 섞지 않기 위해서다.
		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("inquiryNo").descending());

		User user = userRepository.findById(userNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원 정보입니다."));
		// user를 여기서 직접 안 쓰는 것처럼 보여도,
		// 존재하지 않는 회원 번호를 초반에 막아 주는 방어 역할을 한다.
		// 초보자 때는 "안 쓰는데 왜 조회하지?" 싶을 수 있는데 이런 검증은 생각보다 중요하다.

		Page<Inquiry> result = repository.findByUserId(userNo, pageable, InquiryStatus.DELETE);
		List<InquiryDTO> dtoList = entityToDTO(result);
		return PageResponseDTO.<InquiryDTO>withAll()
				.dtoList(dtoList)
				.pageRequestDTO(pageRequestDTO)
				.totalCount(result.getTotalElements())
				.build();
	}

	@Override
	public void update(Long inquiryNo, InquiryDTO inquiryDTO) {
		// update():
		// 지금은 제목/내용 수정 정도만 하지만,
		// 이런 메서드를 서비스에 두는 이유는 나중에 권한 검증이나 상태 검증이 붙기 쉽기 때문이다.
		Inquiry inquiry = repository.findById(inquiryNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 문의 정보입니다."));
		inquiry.changeTitle(inquiryDTO.getTitle());
		inquiry.changeContent(inquiryDTO.getContent());
		repository.save(inquiry);
		// 지금은 단순 수정처럼 보이지만,
		// 나중엔 답변 완료 상태에서는 수정 금지 같은 규칙이 붙기 좋은 자리다.
	}

	@Override
	public void delete(Long inquiryNo) {
		// delete():
		// 여기서는 실제 DB 삭제가 아니라 상태를 DELETE로 바꾼다.
		// 이런 걸 soft delete라고 부르는데, 나중에 운영 이슈 추적이 필요해서 많이 쓴다.
		Inquiry inquiry = repository.findById(inquiryNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 문의 정보입니다."));
		inquiry.changeStatus(InquiryStatus.DELETE);
		repository.save(inquiry);
		// 상태값을 DELETE로 바꾸는 방식은 "기록은 남기되 화면에서는 숨기자"는 운영 감각과 연결된다.
	}

	@Override
	public InquiryDTO findById(Long inquiryNo) {
		// 상세 조회:
		// 문의 1건을 화면이 읽기 좋은 DTO로 바꿔 돌려준다.
		Inquiry inquiry = repository.findById(inquiryNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 문의 정보입니다."));
		return entityToDTO(inquiry);
	}

	public Inquiry dtoToEntity(InquiryDTO inquiryDTO) {
		// dtoToEntity():
		// DTO 안에는 userNo 같은 숫자만 들어 있지만,
		// 엔티티는 실제 User 객체와 연결되어야 하니 다시 조회해서 붙인다.
		User user = userRepository.findById(inquiryDTO.getUserNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원 번호입니다."));
		// 문의 DTO에는 userNo 숫자만 있지만,
		// 엔티티는 실제 User 객체를 들고 있어야 하니 여기서 한 번 더 조립하는 것이다.

		return Inquiry.builder()
				.user(user)
				.inquiryType(inquiryDTO.getInquiryType())
				.title(inquiryDTO.getTitle())
				.content(inquiryDTO.getContent())
				.status(InquiryStatus.PENDING)
				.build();
	}

	private List<InquiryDTO> entityToDTO(Page<Inquiry> result) {
		// entityToDTO(Page):
		// 페이지 조회 결과를 DTO 목록으로 바꾼다.
		// 결국 화면은 엔티티 컬렉션보다 DTO 리스트를 더 다루기 편하기 때문에
		// 이런 변환 메서드가 서비스에 반복해서 등장한다.
		return result.stream()
				.map(inquiry -> InquiryDTO.builder()
						.inquiryNo(inquiry.getInquiryNo())
						.userNo(inquiry.getUser().getUserNo())
						.inquiryType(inquiry.getInquiryType())
						.title(inquiry.getTitle())
						.content(inquiry.getContent())
						.status(inquiry.getStatus())
						.regDate(inquiry.getRegDate())
						.updDate(inquiry.getUpdDate())
						.build())
				.collect(Collectors.toList());
	}

	private InquiryDTO entityToDTO(Inquiry inquiry) {
		// entityToDTO(단건):
		// 엔티티 1건을 응답 DTO로 바꾸는 메서드다.
		// 단건 DTO 변환 메서드를 따로 두면,
		// 목록/상세가 같은 모양을 공유할 때 코드를 중복하지 않게 된다.
		return InquiryDTO.builder()
				.inquiryNo(inquiry.getInquiryNo())
				.userNo(inquiry.getUser().getUserNo())
				.inquiryType(inquiry.getInquiryType())
				.title(inquiry.getTitle())
				.content(inquiry.getContent())
				.status(inquiry.getStatus())
				.regDate(inquiry.getRegDate())
				.updDate(inquiry.getUpdDate())
				.build();
	}
}
