package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusResponseDTO {
	// UserStatusResponseDTO:
	// 사용자 상태 요약만 간단히 응답할 때 쓰는 DTO다.
	//
	// 예를 들어 전체 회원 상세를 다 줄 필요는 없고,
	// "이 사용자 누구고, 현재 상태가 뭐냐" 정도만 빠르게 알려주고 싶을 때 유용하다.
	// 이런 작은 DTO는 짧아서 쉬워 보여도,
	// 화면/API 목적이 분명하다는 점에서 오히려 꽤 좋은 설계 습관이 될 수 있다.

	// userId:
	// 사용자 식별 번호
	// 이런 식별값이 있어야 프론트가 "어느 사용자 상태 응답인지" 안정적으로 구분할 수 있다.
	private Long userId;
	// name:
	// 사용자 이름
    private String name;
    // email:
    // 사용자 이메일
    private String email;
    // status:
    // 현재 상태값. 예를 들어 활성/비활성, 탈퇴 여부 등을 표현할 수 있다.
    // 화면에서는 이 값을 보고 배지 색상, 안내 문구, 버튼 노출을 분기할 수 있다.
    // 즉 상태 문자열 하나가 생각보다 UI/운영 판단에 큰 영향을 준다.
    private String status;
}
