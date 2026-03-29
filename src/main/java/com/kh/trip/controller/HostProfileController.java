package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.HostProfileDTO;
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.service.HostProfileService;

import lombok.RequiredArgsConstructor;

// HostProfileController:
// 호스트 신청/승인/거절/조회 흐름의 입구다.
// 일반 사용자(User)와 호스트 확장 정보(HostProfile)를 연결해 주는 API라고 생각하면 이해가 쉽다.
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/hosts")
public class HostProfileController {

	private final HostProfileService hostProfileService;
	// 호스트 기능은 "일반 사용자"와 "판매자/호스트"가 분기되는 지점을 보여줘서 공부 가치가 꽤 크다.
	// 초보자 때 여기서 감을 잘 잡아두면,
	// 나중에 권한/승인/운영 흐름이 붙는 기능을 볼 때 훨씬 덜 낯설다.

	@PostMapping("/register")
	public Long register(@RequestBody HostProfileDTO hostProfileDTO) {
		// 호스트 신청 등록
		// 반환값 Long은 새로 생성된 hostNo라고 보면 된다.
		// 처음 공부할 땐 "왜 그냥 문자열 성공이 아니라 번호를 주지?" 싶을 수 있는데,
		// 생성 직후 상세 화면으로 가거나 후속 작업을 하려면 새 식별자가 유용할 때가 많다.
		// 호스트 신청은 보통 사업자 정보, 계좌 정보, 소개 문구 같은 값이 들어와서
		// 일반 회원 수정과는 또 다른 DTO가 필요해진다.
		// 이런 식으로 "같은 사람"이라도 일반 회원 정보와 호스트 확장 정보는 분리해서 보는 감각이 중요하다.
		return hostProfileService.register(hostProfileDTO);
	}

	@GetMapping
	public List<HostProfileDTO> getList() {
		// 심사 대상 목록이나 전체 사업자 정보 목록 화면과 연결되기 쉽다.
		// 운영 화면은 보통 "여러 건을 한 번에 보고 빠르게 판단"해야 해서
		// 이런 목록 API가 중요해진다.
		return hostProfileService.getList();
	}

	@GetMapping("/{hostNo}")
	public HostProfileDTO get(@PathVariable Long hostNo) {
		// 상세 조회는 운영자가 신청 내용을 꼼꼼히 검토할 때 중요하다.
		// 목록에서는 다 안 보이는 사업자 정보나 거절 사유 같은 값이 여기서 더 드러날 수 있다.
		return hostProfileService.get(hostNo);
	}

	@PatchMapping("/{hostNo}/approve")
	public Map<String, String> approve(@PathVariable Long hostNo, @AuthenticationPrincipal AuthUserPrincipal authUser) {
		// @AuthenticationPrincipal:
		// 현재 로그인한 사용자 정보를 SecurityContext에서 꺼내 authUser 변수에 넣어 준다.
		// 즉 "누가 승인 버튼을 눌렀는가"를 알 수 있게 해 준다.
		// 승인한 사람이 누구인지 남기기 위해 adminUserNo도 같이 넘긴다.
		// 이런 승인/거절 기능은 실무에서 감사 추적(audit) 때문에 꽤 중요하다.
		// 나중에 "누가 언제 승인했지?"를 따져야 하는 경우가 생각보다 자주 생긴다.
		// 이런 기록은 작은 팀 프로젝트에선 덜 체감돼도, 실무 운영으로 가면 꽤 중요해진다.
		hostProfileService.approve(hostNo, authUser.getUserNo());
		return Map.of("result", "SUCCESS");
	}

	@PatchMapping("/{hostNo}/reject")
	public Map<String, String> reject(@PathVariable Long hostNo, @RequestBody HostProfileDTO hostProfileDTO,
			@AuthenticationPrincipal AuthUserPrincipal authUser) {
		// 거절은 승인보다 입력값이 하나 더 필요하다.
		// 보통 거절 사유(rejectReason)를 같이 받아서 운영 이력으로 남긴다.
		// 거절은 그냥 NO가 아니라 이유가 중요하다.
		// 나중에 사용자가 왜 반려됐는지 알아야 다시 보완할 수 있기 때문이다.
		// 이런 건 UX와도 연결된다.
		// 이유 없이 거절만 해버리면 사용자는 뭘 고쳐야 할지 알 수 없기 때문이다.
		// 이게 바로 "데이터 필드 하나가 UX와 운영을 같이 좌우한다"는 좋은 예다.
		hostProfileService.reject(hostNo, authUser.getUserNo(), hostProfileDTO.getRejectReason());
		return Map.of("result", "SUCCESS");
	}

	@PatchMapping("/{hostNo}")
	public Map<String, String> update(@PathVariable Long hostNo, @RequestBody HostProfileDTO hostProfileDTO) {
		// 수정 API는 승인 전/후에 허용 범위가 달라질 수 있다.
		// 이런 정책은 보통 service 쪽에서 더 엄격하게 확인하는 경우가 많다.
		hostProfileService.update(hostNo, hostProfileDTO);
		return Map.of("result", "SUCCESS");
	}

	@PutMapping("/{hostNo}/delete")
	public Map<String, String> delete(@PathVariable Long hostNo) {
		// 여기 delete는 "행을 영구 삭제한다"보다
		// 상태를 비활성화하거나 soft delete 느낌으로 갈 수도 있는 자리다.
		// 실제 구현은 서비스와 엔티티를 같이 봐야 정확히 보인다.
		// 초보자 때는 메서드 이름만 보고 기능을 단정하기 쉬운데, 이럴수록 구현도 꼭 같이 보는 습관이 중요하다.
		hostProfileService.delete(hostNo);
		return Map.of("result", "SUCCESS");
	}

	@PutMapping("/{hostNo}/restore")
	public Map<String, String> restore(@PathVariable Long hostNo) {
		// restore는 "삭제/비활성화된 상태를 다시 되돌린다"는 뜻이다.
		// 이런 API가 있다는 건, 시스템이 단순 삭제보다 상태 기반 운영을 더 많이 고려하고 있다는 신호로 볼 수 있다.
		// 실무에서도 데이터는 지우는 것보다 "되돌릴 수 있게" 설계하는 쪽이 훨씬 안전한 경우가 많다.
		hostProfileService.restore(hostNo);
		return Map.of("result", "SUCCESS");
	}

}
