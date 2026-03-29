package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.


import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.trip.dto.AdminUserSearchRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.UserDTO;
import com.kh.trip.dto.UserUpdateRequestDTO;
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
	// UserController:
	// 회원 본인 정보 조회/수정/탈퇴와 관리자 회원 조회 기능을 받는 컨트롤러다.
	//
	// 즉 이 컨트롤러 하나 안에
	// - 일반 사용자용 API
	// - 관리자용 API
	// 가 함께 들어 있다.
	//
	// 그래서 @PreAuthorize 와 본인 검증(userNo 비교)이 특히 중요하다.
	//
	// 초보자 때는 "권한 검사 한 번이면 충분한 거 아닌가?" 싶을 수 있다.
	// 그런데 실무에서는
	// - 역할(Role) 검사
	// - 본인 여부 검사
	// 둘 다 필요한 경우가 꽤 많다.
	//
	// 예를 들어 USER 권한이 있다고 해서
	// 다른 사람 userNo까지 수정 가능하면 바로 큰 사고다.
	// 그래서 이 컨트롤러는 "로그인했다"와 "그 사람이 자기 정보인지"를 둘 다 본다.

	private final UserService userService;

	@GetMapping("/me") // 로그인된 사용자 정보 가져오는거
	@PreAuthorize("hasRole('USER')")
	public UserDTO getMyInfo(@AuthenticationPrincipal AuthUserPrincipal principal) {
		// /me:
		// 경로 변수 없이 "현재 로그인한 사람 자신의 정보"를 가져오는 API다.
		// 프론트는 userNo를 몰라도 principal 안의 userNo를 이용해 자기 정보를 볼 수 있다.
		// 이런 /me 패턴은 실무에서도 정말 자주 나온다.
		// 프론트가 굳이 자기 userNo를 따로 들고 있지 않아도 되게 해 주기 때문이다.
		AuthUserPrincipal authUser = requirePrincipal(principal);

		// 여기서 반환값이 UserDTO라는 점도 중요하다.
		// User 엔티티 원본을 그대로 주지 않고,
		// 화면에 필요한 값만 담은 DTO로 응답하는 게 보통 더 안전하다.
		return userService.getUser(authUser.getUserNo());
	}

	private AuthUserPrincipal requirePrincipal(AuthUserPrincipal principal) {
		// "작지만 꽤 실무적인 메서드"라고 생각하면 좋다.
		// 같은 null 체크를 여기저기 흩뿌리는 대신 한 곳에 모아두면 읽기도 유지보수도 쉬워진다.
		if (principal == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인 후 이용 가능합니다.");
		}
		return principal;
	}

	// 회원 정보 수정
	@PatchMapping("/{userNo}/update")
	@PreAuthorize("hasRole('USER')")
	public Map<String, String> update(@PathVariable Long userNo, @RequestBody UserUpdateRequestDTO request,
			@AuthenticationPrincipal AuthUserPrincipal authUser) {
		// update():
		// URL의 userNo와 현재 로그인한 authUser.getUserNo()를 비교해서
		// 자기 자신의 정보만 수정하게 막는다.
		//
		// 여기서 @PathVariable userNo 는 URL에서 들어온 값이고,
		// request DTO는 수정하려는 값(예: 이름, 전화번호 등)을 담는다.
		// 실무에선 이런 "본인 검증" 하나 빠뜨리면 바로 권한 사고로 이어질 수 있어서 정말 중요하다.
		//
		// 초보자들이 여기서 자주 하는 실수는
		// "프론트에서 어차피 자기 번호만 보내겠지" 하고 믿어버리는 거다.
		// 그런데 백엔드는 프론트를 신뢰하면 안 된다.
		// 실제 보호는 서버에서 다시 확인해야 안전하다.
		if (!authUser.getUserNo().equals(userNo)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 정보만 수정할 수 있습니다.");
		}
		userService.update(userNo, request);
		return Map.of("result", "SUCCESS");
	}

	// 회원 탈퇴
	@PatchMapping("/{userNo}/delete")
	@PreAuthorize("hasRole('USER')")
	public Map<String, String> delete(@PathVariable Long userNo, @AuthenticationPrincipal AuthUserPrincipal authUser) {
		// delete():
		// 탈퇴도 마찬가지로 본인 계정만 가능해야 하므로 userNo 일치 여부를 먼저 본다.
		// 회원 탈퇴는 단순 버튼 같아 보여도,
		// 실무에서는 soft delete, 복구 가능 여부, 연관 데이터 보존 정책까지 이어지는 꽤 민감한 기능이다.

		if (!authUser.getUserNo().equals(userNo)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 계정만 탈퇴할 수 있습니다.");
		}
		userService.delete(userNo);
		return Map.of("result", "SUCCESS");
	}

	// 관리자 회원 목록 조회
	@GetMapping("/admin/userlist")
	@PreAuthorize("hasRole('ADMIN')")
	public PageResponseDTO<UserDTO> findUsers(AdminUserSearchRequestDTO request) {
		// findUsers():
		// 관리자 화면에서 회원 목록/검색/페이징에 사용하는 API다.
		//
		// request DTO 안에는 page, size, type, keyword, enabled 같은 검색 조건이 들어갈 수 있다.
		// 반환값은 PageResponseDTO<UserDTO> 이므로
		// "회원 목록 데이터 + 페이지 정보"가 함께 프론트로 간다.
		// 검색조건/페이징 DTO를 서비스로 전달해 회원 목록을 조회한다.
		// 검색 DTO를 따로 두는 이유는,
		// page, size, keyword, enabled 같은 값이 많아질수록 메서드 파라미터가 지저분해지기 때문이다.
		// 관리자 목록 화면은 실무에서도 "검색 + 필터 + 페이징"이 거의 세트처럼 붙는다.
		// 그래서 이런 DTO 패턴을 익혀두면 나중에 운영 화면을 볼 때 꽤 도움이 된다.
		return userService.findUsers(request);
	}

	// 관리자 회원 상세조회
	@GetMapping("/admin/{userNo}/detail")
	@PreAuthorize("hasRole('ADMIN')")
	public UserDTO getUserDetail(@PathVariable Long userNo) {
		// 관리자 권한으로 특정 회원 1명의 상세 정보를 본다.
		return userService.getUser(userNo);
	}

}
