package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.trip.domain.HostProfile;
import com.kh.trip.domain.User;
import com.kh.trip.domain.enums.HostApprovalStatus;
import com.kh.trip.dto.HostProfileDTO;
import com.kh.trip.repository.HostProfileRepository;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class HostProfileServiceImpl implements HostProfileService {

	// HostProfileServiceImpl:
	// 일반 회원이 "호스트(판매자)"가 되기 위해 제출하는 사업자 정보를 다루는 서비스다.
	// 단순 회원정보 수정이 아니라 승인/반려/재신청/비활성화까지 포함되기 때문에
	// 운영 로직 느낌이 강한 파일이라고 생각하면 이해가 쉽다.
	private final HostProfileRepository hostProfileRepository;
	private final UserRepository userRepository;

	@Override
	public Long register(HostProfileDTO hostProfileDTO) {
		// register():
		// 회원이 처음 사업자 정보를 제출하는 단계다.
		// 중복 사용자, 중복 사업자번호를 여기서 막지 않으면 운영 데이터가 바로 꼬인다.
		if (hostProfileRepository.existsByUser_UserNo(hostProfileDTO.getUserNo())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 호스트 프로필이 등록된 사용자입니다.");
		}

		if (hostProfileRepository.existsByBusinessNumber(hostProfileDTO.getBusinessNumber())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 사업자등록번호입니다.");
		}
		// 사업자번호 중복은 생각보다 중요한 검증이다.
		// 이런 걸 놓치면 같은 사업자 정보가 여러 계정에 얹히는 식의 운영 사고로 이어질 수 있다.

		HostProfile hostProfile = dtoToEntity(hostProfileDTO);
		HostProfile savedHostProfile = hostProfileRepository.save(hostProfile);
		return savedHostProfile.getHostNo();
	}

	@Override
	public List<HostProfileDTO> getList() {
		// 전체 호스트 프로필 목록.
		// 관리자 심사 화면에서 자주 쓰일 가능성이 높다.
		List<HostProfile> hostProfileList = hostProfileRepository.findAll();
		return hostProfileList.stream().map(this::entityToDTO).toList();
	}

	@Override
	public HostProfileDTO get(Long hostNo) {
		HostProfile hostProfile = hostProfileRepository.findById(hostNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 호스트 프로필 입니다."));
		// 상세 조회는 "심사 화면에서 실제 어떤 정보가 들어왔는지" 확인하는 용도도 크다.
		return entityToDTO(hostProfile);
	}

	@Override
	public void approve(Long hostNo, Long adminUserNo) {
		// approve():
		// 운영자가 심사를 통과시킬 때 호출된다.
		// 이미 다른 상태인 프로필을 또 승인하게 두면 심사 흐름이 꼬이기 쉽다.
		HostProfile hostProfile = hostProfileRepository.findById(hostNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 호스트 프로필 입니다."));

		if (hostProfile.getApprovalStatus() != HostApprovalStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "대기 상태의 호스트 프로필만 승인할 수 있습니다.");
		}

		hostProfile.approve(adminUserNo);
		hostProfileRepository.save(hostProfile);
		// approve(...)가 엔티티 메서드로 빠진 건 좋은 포인트다.
		// 승인 상태 전환 규칙을 엔티티가 스스로 갖게 하면 service가 조금 더 읽기 좋아진다.
	}

	@Override
	public void reject(Long hostNo, Long adminUserNo, String rejectReason) {
		// reject():
		// 반려 사유까지 남겨 두는 이유는, 사용자가 나중에 왜 반려됐는지 알고 다시 보완할 수 있어야 하기 때문이다.
		HostProfile hostProfile = hostProfileRepository.findById(hostNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 호스트 프로필 입니다."));

		if (hostProfile.getApprovalStatus() != HostApprovalStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "대기 상태의 호스트 프로필만 반려할 수 있습니다.");
		}

		hostProfile.reject(adminUserNo, rejectReason);
		hostProfileRepository.save(hostProfile);
		// 반려도 단순 상태 변경이 아니라
		// "누가 반려했는지 + 왜 반려했는지"를 같이 남겨야 운영 설명력이 생긴다.
	}

	@Override
	public void update(Long hostNo, HostProfileDTO hostProfileDTO) {
		// update():
		// 여기서 update는 자유 수정이 아니라 "반려 후 재신청"에 가깝다.
		// 그래서 REJECTED 상태에서만 수정 가능하게 둔다.
		HostProfile hostProfile = hostProfileRepository.findById(hostNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 호스트 프로필 입니다."));

		if (hostProfile.getApprovalStatus() != HostApprovalStatus.REJECTED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "반려된 호스트 프로필만 수정 후 재신청할 수 있습니다.");
		}

		if (!hostProfile.getBusinessNumber().equals(hostProfileDTO.getBusinessNumber())
				&& hostProfileRepository.existsByBusinessNumber(hostProfileDTO.getBusinessNumber())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 사업자등록번호입니다.");
		}

		hostProfile.updateForResubmit(hostProfileDTO.getBusinessName(), hostProfileDTO.getBusinessNumber(),
				hostProfileDTO.getOwnerName());
		hostProfileRepository.save(hostProfile);
		// updateForResubmit(...)라는 메서드 이름도 잘 볼 필요가 있다.
		// 그냥 update가 아니라 "반려 후 다시 제출"이라는 맥락이 메서드 이름에 드러나 있어서
		// 나중에 코드를 읽을 때 의도를 파악하기가 훨씬 쉽다.
	}

	@Override
	public void delete(Long hostNo) {
		// delete():
		// 물리 삭제가 아니라 enabled를 0으로 내려 비활성화한다.
		// 실무에서는 복구나 감사 추적 때문에 이런 soft delete 패턴을 자주 쓴다.
		HostProfile hostProfile = hostProfileRepository.findById(hostNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 호스트 프로필 입니다."));

		if (hostProfile.getEnabled().equals("0")) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 비활성화 된 사업자정보입니다.");
		}

		hostProfile.changeEnabled("0");
		hostProfileRepository.save(hostProfile);
	}

	@Override
	public void restore(Long hostNo) {
		// restore():
		// 비활성화한 사업자정보를 다시 살리는 흐름이다.
		// delete와 restore를 같이 보면 실무에서 soft delete를 왜 많이 쓰는지 감이 잡힌다.
		HostProfile hostProfile = hostProfileRepository.findById(hostNo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 호스트 프로필 입니다."));

		if (hostProfile.getEnabled().equals("1")) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용중인 사업자정보입니다.");
		}

		hostProfile.changeEnabled("1");
		hostProfileRepository.save(hostProfile);
		// restore까지 있는 걸 보면,
		// 이 시스템은 처음부터 "되돌릴 수 있는 운영"을 고려하고 있다는 걸 알 수 있다.
	}

	private HostProfile dtoToEntity(HostProfileDTO hostProfileDTO) {
		// dtoToEntity():
		// DTO 안에는 userNo 숫자만 들어 있지만,
		// 엔티티는 실제 User 객체와 연결되어야 하니 다시 조회해 붙인다.
		User user = userRepository.findById(hostProfileDTO.getUserNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다. userNo=" + hostProfileDTO.getUserNo()));
		// userNo 숫자를 실제 User 엔티티로 바꾸는 과정은 DTO -> Entity 변환에서 계속 반복되는 핵심 패턴이다.

		return HostProfile.builder()
				.user(user)
				.businessName(hostProfileDTO.getBusinessName())
				.businessNumber(hostProfileDTO.getBusinessNumber())
				.ownerName(hostProfileDTO.getOwnerName())
				.approvalStatus(HostApprovalStatus.PENDING)
				.build();
	}

	private HostProfileDTO entityToDTO(HostProfile hostProfile) {
		// entityToDTO():
		// 운영/관리 화면에서 보기 편한 모양으로 다시 포장한다.
		// 원본 엔티티엔 연관 객체가 얽혀 있지만,
		// 화면 입장에선 필요한 값만 꺼낸 DTO가 훨씬 다루기 쉽다.
		return HostProfileDTO.builder()
				.hostNo(hostProfile.getHostNo())
				.userNo(hostProfile.getUser().getUserNo())
				.businessName(hostProfile.getBusinessName())
				.businessNumber(hostProfile.getBusinessNumber())
				.ownerName(hostProfile.getOwnerName())
				.approvalStatus(hostProfile.getApprovalStatus().name())
				.rejectReason(hostProfile.getRejectReason())
				.enabled(hostProfile.getEnabled())
				.build();
	}
}
