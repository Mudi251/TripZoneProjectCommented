package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import com.kh.trip.dto.AdminUserSearchRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.UserDTO;
import com.kh.trip.dto.UserUpdateRequestDTO;

public interface UserService {
	// UserService 인터페이스:
	// 회원 관련 기능의 "업무 목록"을 선언하는 계약서다.
	//
	// 이 인터페이스를 기준으로 보면
	// "회원 1명 조회", "회원 수정", "회원 탈퇴", "회원 복구", "회원 목록 검색"
	// 같은 기능이 있다는 것을 한 번에 파악할 수 있다.
	//
	// Controller는 보통 이 인터페이스 타입에 의존하고,
	// 실제 구현은 UserServiceImpl이 담당한다.
	
	// getUser(...)는 회원 1명 정보를 가져오는 메서드다.
	// 입력값 userNo는 누구를 조회할지 나타내는 식별자다.
	// 반환값 UserDTO는 화면에 필요한 회원 정보만 담은 응답 상자다.
	// 여기서 Entity가 아니라 DTO를 쓰는 이유는,
	// 회원 원본 데이터를 그대로 노출하기보다 화면 목적에 맞게 정리하는 편이 안전하기 때문이다.
	UserDTO getUser(Long userNo);

	// update(...)는 회원 정보를 수정하는 메서드다.
	// 입력값이 둘인 이유는
	// - userNo: 어떤 회원을 바꿀지
	// - request DTO: 무엇을 어떻게 바꿀지
	// 를 분리하기 위해서다.
	// 실무에서는 이 두 개를 분리해 두는 편이 권한 검사나 로그 추적에도 더 유리하다.
	void update(Long userNo, UserUpdateRequestDTO request);

	// delete(...)는 회원 탈퇴 처리다.
	// 여기 주석처럼 enabled -> 0 식의 soft delete를 떠올리면 이해가 쉽다.
	// 즉 DB에서 행을 바로 지우기보다, "더 이상 활성 회원이 아니다"라고 표시하는 방식이다.
	// 이런 구조는 복구 기능이 필요할 때 특히 유용하다.
	void delete(Long UserNo);

	// restore(...)는 탈퇴/비활성화된 회원을 다시 복구한다.
	// delete와 restore가 같이 있다는 건,
	// 이 시스템이 회원을 영구 삭제하기보다 상태 기반으로 관리한다는 뜻으로 읽으면 좋다.
	void restore(Long userNo);

	// findUsers(...)는 관리자 화면용 회원 목록/검색/페이징 메서드다.
	// 입력값 AdminUserSearchRequestDTO 안에는 page, size, keyword, enabled 같은 검색 조건이 들어갈 수 있다.
	// 반환값 PageResponseDTO<UserDTO>는
	// "회원 목록 + 페이지 정보"를 함께 담은 응답이라고 생각하면 된다.
	// 운영 화면은 보통 목록/검색/필터/페이징이 세트처럼 붙기 때문에 이런 메서드가 중요하다.
	PageResponseDTO<UserDTO> findUsers(AdminUserSearchRequestDTO request);
}
