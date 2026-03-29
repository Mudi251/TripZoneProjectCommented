package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HostProfileDTO {
	// HostProfileDTO:
	// 호스트 신청/승인/조회 화면에서 쓰는 DTO다.
	//
	// User와 HostProfile 엔티티를 처음 배우는 사람은
	// "왜 회원(User) 말고 호스트 프로필이 또 있지?"에서 많이 멈춘다.
	// 쉽게 말하면 User는 공통 회원 본체이고,
	// HostProfile은 판매자/호스트에게만 필요한 사업자 정보 확장판이라고 보면 된다.
	//
	// 이 DTO는 특히 "회원 정보"와 "판매자 심사 정보"를 분리해 보는 연습에 좋아요.
	// 서비스를 조금만 키워보면 모든 사용자가 같은 정보를 갖는 게 아니라,
	// 특정 역할을 가진 사용자만 추가 정보가 필요한 경우가 꽤 자주 나오거든요.

	// hostNo:
	// 호스트 프로필 식별 번호
	private Long hostNo;
	// userNo:
	// 이 호스트 프로필이 연결된 회원 번호
	private Long userNo;
	// @NotBlank:
	// null도 안 되고, 빈 문자열(""), 공백만 있는 문자열도 안 된다는 검증이다.
	// 사업자명/사업자번호/대표자명 같은 건 비어 있으면 호스트 심사 자체가 어려워져서 이런 검증이 붙는다.
	@NotBlank
	private String businessName;
	@NotBlank
	private String businessNumber;
	@NotBlank
	private String ownerName;
	// approvalStatus:
	// 현재 심사 상태. PENDING / APPROVED / REJECTED 같은 값
	private String approvalStatus;
	// rejectReason:
	// 거절 시 왜 거절됐는지 남기는 사유
	private String rejectReason;
	// enabled:
	// 이 호스트 프로필을 현재 사용할 수 있는지 여부
	private String enabled;
	//
	// approvalStatus, rejectReason:
	// 단순 입력 폼이 아니라 "승인 흐름"이 있는 기능이라는 걸 보여주는 필드다.
	// 이런 필드가 있으면 사용자 신청 -> 관리자 심사 -> 승인/거절까지 한 흐름으로 읽을 수 있다.
}
