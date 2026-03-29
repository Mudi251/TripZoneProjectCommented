package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;

import com.kh.trip.dto.HostProfileDTO;

public interface HostProfileService {
	// HostProfileService:
	// 회원이 호스트가 되기 위한 제출/심사/복구 흐름을 다루는 계약서다.
	// 일반 사용자 정보와 호스트 신청 정보를 분리해서 다루는 이유도 여기서 드러난다.
	// 호스트는 단순 회원 수정이 아니라 심사/승인 흐름이 붙기 때문이다.

	// register(...)는 새 호스트 신청을 등록한다.
	// 입력값 HostProfileDTO 안에는 사업자 정보, 소개, 계좌, 제출 서류 관련 값이 들어갈 수 있다.
	// 반환값 Long은 새 hostNo다.
	// 신청 직후 상세 화면으로 이동하거나 운영 심사 대상으로 연결할 때 이런 식별자가 유용하다.
	Long register(HostProfileDTO hostProfileDTO);

	// getList()는 전체 호스트 신청/프로필 목록을 조회한다.
	// 운영자 심사 화면이나 관리자 목록 화면과 잘 연결되는 메서드다.
	List<HostProfileDTO> getList();

	// get(...)은 hostNo 기준 단건 조회다.
	// 심사 상세 화면이나 수정 화면 진입 때 자주 쓰인다고 생각하면 쉽다.
	HostProfileDTO get(Long hostNo);

	// approve(...)는 호스트 신청을 승인한다.
	// 입력값:
	// - hostNo: 어떤 신청을 승인할지
	// - adminUserNo: 누가 승인했는지
	// 승인자 번호를 같이 받는 건 운영 이력 추적 측면에서 꽤 중요하다.
	void approve(Long hostNo, Long adminUserNo);

	// reject(...)는 호스트 신청을 반려한다.
	// rejectReason까지 같이 받는 이유는,
	// 단순 NO보다 "왜 반려됐는지"를 남겨야 다시 보완 요청을 할 수 있기 때문이다.
	void reject(Long hostNo, Long adminUserNo, String rejectReason);

	// update(...)는 반려 후 내용 보완이나 재신청 흐름과 연결되기 쉽다.
	// 즉 단순 프로필 수정이 아니라 "심사 대상 정보 갱신"이라고 보는 편이 더 자연스럽다.
	void update(Long hostNo, HostProfileDTO hostProfileDTO);

	// delete(...)는 호스트 프로필을 비활성화하거나 논리 삭제하는 역할을 맡을 수 있다.
	// 실제 구현을 같이 보면 상태 기반 운영 감각을 더 잘 잡을 수 있다.
	void delete(Long hostNo);

	// restore(...)는 비활성화된 호스트 프로필을 다시 복구한다.
	// 이런 메서드가 있다는 건 이 시스템이 "지우고 끝"보다 상태 기반 복원을 고려하고 있다는 뜻이다.
	void restore(Long hostNo);
}
