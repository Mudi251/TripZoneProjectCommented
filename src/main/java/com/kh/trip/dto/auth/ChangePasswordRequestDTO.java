package com.kh.trip.dto.auth;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordRequestDTO {
	// ChangePasswordRequestDTO:
	// 비밀번호 변경 화면에서 보내는 요청 DTO다.
	//
	// 현재 로그인한 사용자(userNo)는 principal에서 따로 오고,
	// 이 DTO는 "무슨 비밀번호로 바꿀지"만 담는 역할이다.
	// 이 분리가 중요한 이유:
	// "누가 바꾸는가"는 인증 정보(principal)에서 받아야 안전하고,
	// "무엇으로 바꾸는가"는 요청 본문 DTO에서 받는 편이 역할이 분명해지기 때문이다.

	@NotBlank(message = "새 비밀번호는 필수입니다.")
	@Size(min = 4, max = 20, message = "비밀번호는 4자 이상 20자 이하입니다.")
	// newPassword:
	// 새로 바꾸려는 비밀번호
	// @Size는 길이 제한 검증이다.
	// 이런 기본 규칙을 DTO에서 먼저 걸러 두면
	// 서비스는 "정상적인 형태의 값"을 전제로 업무 로직에 집중하기 쉬워진다.
	private String newPassword;
	@NotBlank(message = "비밀번호 확인은 필수입니다.")
	// newPasswordConfirm:
	// 사용자가 오타를 줄이도록 한 번 더 입력하는 확인값
	// 실제 일치 여부는 보통 서비스에서
	// newPassword.equals(newPasswordConfirm)처럼 다시 확인한다.
	// 즉 DTO는 "값을 담는 곳", 서비스는 "규칙을 판단하는 곳"이라는 분리가 여기서도 보인다.
	private String newPasswordConfirm;
}
