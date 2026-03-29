package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.trip.domain.User;
import com.kh.trip.dto.AdminUserSearchRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.UserDTO;
import com.kh.trip.dto.UserUpdateRequestDTO;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
	// UserServiceImpl:
	// 회원 관련 실제 비즈니스 로직을 담당하는 구현체다.
	//
	// 이 클래스가 주로 다루는 Entity:
	// - User
	//
	// 이 클래스가 주로 반환하는 DTO:
	// - UserDTO
	// - PageResponseDTO<UserDTO>
	//
	// 즉 "DB의 User 원본 데이터"를 읽어서
	// 프론트/관리자 화면에서 쓰기 좋은 UserDTO 형태로 바꾸는 중심 서비스라고 이해하면 된다.

	private final UserRepository userRepository;

	@Override
	public UserDTO getUser(Long userNo) {
		// getUser():
		// 회원 번호(userNo)를 받아 User 엔티티를 조회하고,
		// 그 결과를 화면용 UserDTO로 바꿔 반환한다.
		// Service는 단순 DB 조회에서 끝나지 않고,
		// 그 결과를 프론트가 보기 좋은 모양으로 바꾸는 역할도 같이 맡는다는 점을 여기서 잘 볼 수 있다.
		User user = userRepository.findById(userNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));

		return entityToDTO(user);
	}

	private UserDTO entityToDTO(User user) {
		// entityToDTO():
		// User 엔티티를 UserDTO로 바꾸는 공통 변환 메서드다.
		//
		// 왜 필요한가?
		// Entity(User)는 DB 구조 중심이고,
		// UserDTO는 프론트/관리자 화면 응답 중심이기 때문이다.
		//
		// 예를 들어 gradeName은 User 안의 memberGrade 연관 객체에서 꺼내고 있다.
		// 즉 DTO는 엔티티를 그대로 복사하는 게 아니라,
		// 필요한 값만 납작하게 펴서 프론트가 바로 쓰기 좋게 만드는 작업이라고 이해하면 좋다.
		return UserDTO.builder().userNo(user.getUserNo()).userName(user.getUserName()).email(user.getEmail())
				.phone(user.getPhone())
				.gradeName(user.getMemberGrade() != null ? user.getMemberGrade().getGradeName() : null)
				.mileage(user.getMileage()).enabled(user.getEnabled()).build();
	}

	@Override
	public void delete(Long userNo) {
		// delete():
		// 회원 엔티티를 실제 DB에서 삭제(delete)하는 것이 아니라,
		// enabled 값을 "0"으로 바꿔 비활성/탈퇴 상태로 처리한다.
		// 이런 방식을 "소프트 삭제"라고 부른다.
		User user = userRepository.findById(userNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));

		if ("0".equals(user.getEnabled())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 탈퇴 처리된 사용자입니다.");
		}
		user.changeEnabled("0");
		userRepository.save(user);
	}

	@Override
	public void update(Long userNo, UserUpdateRequestDTO request) {
		// update():
		// 수정 요청 DTO에서 바꿀 값만 꺼내 User 엔티티 상태를 변경한다.
		//
		// 현재는 phone만 수정하고 있지만,
		// 같은 패턴으로 이름/이메일 등도 확장할 수 있다.
		User user = userRepository.findById(userNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."

				));

		if (request.getPhone() != null && !request.getPhone().isBlank()) {
			// 입력값이 비어 있지 않을 때만 반영하는 이유:
			// 빈 문자열로 기존 값을 덮어써 버리는 실수를 막기 위해서다.
			user.changePhone(request.getPhone());
		}
		userRepository.save(user);
	}

	@Override
	public PageResponseDTO<UserDTO> findUsers(AdminUserSearchRequestDTO request) {
		// findUsers():
		// 관리자 회원 목록/검색/페이징의 핵심 메서드다.
		//
		// 프론트 관리자 화면에서 type, keyword, enabled, page, size를 보내면
		// 이 메서드가 그 조건을 정리해서 Repository 검색으로 넘긴다.
		//
		// 반환값:
		// PageResponseDTO<UserDTO>
		// = 회원 목록(dtoList) + 페이지 번호 목록(pageNumList) + 이전/다음 여부(prev/next)
		int page = request.getPage() <= 0 ? 1 : request.getPage();
		int size = request.getSize() <= 0 ? 10 : request.getSize();

		// PageRequest:
		// 스프링이 제공하는 Pageable 구현체다.
		// 여기서는 "현재 페이지, 한 페이지 크기, 정렬 기준"을 한 번에 만든다.
		Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "userNo"));

		String type = request.getType() == null ? "all" : request.getType().trim().toLowerCase();
		if (!type.equals("name") && !type.equals("email") && !type.equals("all")) {
			type = "all";
		}

		String keyword = request.getKeyword() == null ? "" : request.getKeyword().trim();

		// 0(탈퇴), 1(활성), all(전체)
		String enabled = request.getEnabled() == null ? "all" : request.getEnabled().trim().toLowerCase();
		if (!enabled.equals("0") && !enabled.equals("1") && !enabled.equals("all")) {
			enabled = "all";
		}

		Page<User> result = userRepository.searchUsers(type, keyword, enabled, pageable);
		// result는 Page<User> 이다.
		// 즉 User 엔티티 목록 + 전체 개수 + 현재 페이지 정보가 함께 들어 있는 스프링 표준 페이지 결과다.

		List<UserDTO> dtoList = result.stream().map(this::entityToDTO).toList();
		// 엔티티 목록을 프론트 응답용 DTO 목록으로 변환
		return PageResponseDTO.<UserDTO>withAll().dtoList(dtoList).pageRequestDTO(request)
				.totalCount(result.getTotalElements()).build();
	}

	@Override
	public void restore(Long userNo) {
		// restore():
		// 탈퇴 처리된 회원(enabled = 0)을 다시 활성 상태(enabled = 1)로 되돌린다.
		// 관리자 탈퇴 회원 복구 기능에서 사용할 수 있다.
		User user = userRepository.findById(userNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));

		if ("1".equals(user.getEnabled())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 활성화된 사용자입니다.");
		}

		user.changeEnabled("1");
		userRepository.save(user);
	}
}
