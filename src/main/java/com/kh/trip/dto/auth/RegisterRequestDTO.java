package com.kh.trip.dto.auth;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {
	// RegisterRequestDTO:
	// 회원가입 화면에서 프론트가 보내는 요청 DTO다.
	//
	// 흐름:
	// 회원가입 폼 입력
	// -> AuthController.register(request)
	// -> AuthServiceImpl.register(request)
	// -> User / UserAuthProvider / UserRole 생성
	//
	// 즉 이 DTO는 "회원가입 폼 한 장의 입력값 묶음"이다.

	@NotBlank(message = "loginId is required")
	@Size(min = 4, max = 20, message = "loginId must be between 4 and 20 characters")
	// loginId:
	// 일반 로그인 때 사용할 아이디
	// @Size(min=4, max=20):
	// 길이 제한 검증이다.
	// 너무 짧거나 너무 긴 아이디를 미리 걸러 두면
	// 서비스 안쪽에서 괜히 이상한 값 처리하느라 복잡해지는 걸 줄일 수 있다.
	private String loginId;

	@NotBlank(message = "password is required")
	@Size(min = 4, max = 20, message = "password must be between 4 and 20 characters")
	// password:
	// 프론트가 보내는 원문 비밀번호
	// 서비스에서 PasswordEncoder로 해시 후 저장한다.
	// 초보자 때 자주 하는 오해:
	// "DTO에 password가 있으니 DB에도 그대로 저장되겠지?"
	// 실제로는 그렇지 않고,
	// AuthServiceImpl에서 encode(...)를 거친 뒤 해시 문자열로 저장된다.
	private String password;

	@NotBlank(message = "userName is required")
	@Size(max = 100, message = "userName must be 100 characters or less")
	// userName:
	// 화면에 보여줄 회원 이름
	private String userName;

	@NotBlank(message = "email is required")
	@Email(message = "email format is invalid")
	// email:
	// 연락용 이메일이자, 중복 검사 대상
	// @Email:
	// 이메일 형식인지 1차로 검사해 주는 애노테이션이다.
	// 이런 검증을 DTO에서 먼저 해두면,
	// 서비스는 "형식이 정상인 값"을 전제로 조금 더 업무 규칙에 집중할 수 있다.
	private String email;

	@NotBlank(message = "phone is required")
	// phone:
	// 연락처
	private String phone;
}
