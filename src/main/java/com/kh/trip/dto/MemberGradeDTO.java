package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import com.kh.trip.domain.enums.MemberGradeName;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberGradeDTO {
	// MemberGradeDTO:
	// 회원 등급 정책을 화면이나 관리자 API에서 주고받기 위한 DTO다.
	//
	// 왜 Entity를 그대로 안 쓰고 DTO를 따로 둘까?
	// 등급 정책은 DB 원본(`MemberGrade`) 자체보다
	// "관리자 화면에서 어떤 값들을 보고 수정할 것인가"가 더 중요하기 때문이다.
	// 그래서 여기서는 화면/요청 중심으로 필요한 필드만 꺼내 담는다.
	//
	// 이 DTO가 주로 연결되는 곳:
	// - MemberGradeController
	// - MemberGradeServiceImpl
	// - 관리자 등급 정책 관리 화면

	// gradeName:
	// 어떤 등급인지 나타내는 enum 값이다.
	// 예: BRONZE, SILVER, GOLD 같은 식의 정책 이름
	private MemberGradeName gradeName;
	// minTotalAmount:
	// 이 등급이 되려면 누적 결제 금액이 최소 얼마여야 하는지
	private Long minTotalAmount;
	// minStayCount:
	// 이 등급이 되려면 숙박 횟수가 최소 몇 번이어야 하는지
	private Long minStayCount;
	// mileageRate:
	// 이 등급 사용자가 결제할 때 몇 퍼센트 적립받는지
	private double mileageRate;
	// benefitDESC:
	// 관리자나 사용자 화면에서 보여줄 혜택 설명 문구
	private String benefitDESC;
	// status:
	// 이 등급 정책을 현재 사용 중인지 여부
	private boolean status;
}
