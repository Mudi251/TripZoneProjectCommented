package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] MemberGrade는 회원 등급 정책 자체를 표현하는 엔티티다.
// [study] 쉽게 말하면 "BASIC, SILVER, GOLD 같은 등급이 어떤 기준으로 올라가고, 어떤 혜택을 주는지"를 데이터로 들고 있는 테이블이라고 보면 된다.
// [study] 초보자는 등급을 그냥 문자열 하나로만 생각하기 쉬운데, 실제 서비스에서는 등급 기준과 혜택이 같이 바뀌기 때문에 이런 별도 엔티티가 꽤 중요하다.


import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.MemberGradeName;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 이 클래스가 MEMBER_GRADES 테이블과 연결된다는 뜻이다.
@Entity
// @Table(name = "MEMBER_GRADES"):
// 실제 DB 테이블 이름을 MEMBER_GRADES로 지정한다.
@Table(name = "MEMBER_GRADES")
// @Getter:
// getter 메서드를 자동 생성한다.
@Getter
// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// 기본 생성자를 만들되 protected로 제한하는 패턴이다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 자동 생성한다.
@AllArgsConstructor
// @Builder:
// 빌더 패턴 생성 지원
@Builder
public class MemberGrade extends BaseTimeEntity {
	// gradeName은 등급 이름 자체가 곧 식별자 역할을 한다.
	// 그래서 Long 번호 대신 enum 문자열을 PK처럼 쓰는 구조다.
	// 이런 설계는 값 종류가 많지 않고, 이름 자체가 의미를 가질 때 종종 쓴다.
	@Id
	// @Enumerated(EnumType.STRING):
	// enum 값을 문자열로 저장하겠다는 뜻이다.
	@Enumerated(EnumType.STRING)
	@Column(name = "GRADE_NAME")
	// @Builder.Default:
	// builder 생성 시 gradeName을 따로 안 넣으면 BASIC을 기본값으로 쓴다.
	@Builder.Default
	private MemberGradeName gradeName = MemberGradeName.BASIC;

	// minTotalAmount는 총 결제 금액 기준이다.
	// 설계자 관점에서 보면 "어느 정도 써야 등급이 오르는가?"를 코드가 아니라 데이터로 바꾸고 싶어서 이런 필드가 필요해진다.
	@Column(name = "MIN_TOTAL_AMOUNT", nullable = false) // 등급정렬에 쓰일 예정
	@Builder.Default
	// @Min(0):
	// 0 이상만 허용한다.
	// 최소 결제액이나 최소 횟수가 음수가 되면 정책 의미가 무너지기 때문에 이런 검증이 붙는다.
	@Min(0)
	private Long minTotalAmount = 0L;

	// minStayCount는 숙박 횟수 기준이다.
	// 총 결제액만으로 등급을 올릴지, 숙박 횟수도 같이 볼지 정책을 바꿀 수 있게 설계된 흔적이라고 보면 된다.
	@Column(name = "MIN_STAY_COUNT", nullable = false)
	@Builder.Default
	@Min(0)
	private Long minStayCount = 0L;

	// mileageRate는 이 등급 사용자가 적립받는 마일리지 비율이다.
	// 예를 들어 GOLD는 3%, BLACK은 5% 같은 정책으로 확장될 수 있다.
	// 이런 값이 DB에 있으면 운영 정책을 코드 수정 없이 바꿀 여지가 생긴다.
	@Column(name = "MILEAGE_RATE", nullable = false)
	@Builder.Default
	@Min(0)
	private Double mileageRate = 0.0;

	// benefitDESC는 화면에서 "이 등급은 어떤 혜택이 있는지" 설명 문구로 쓰기 좋다.
	// 이런 설명 필드가 없으면 프론트는 혜택 문구를 코드에 하드코딩하게 되기 쉽다.
	@Column(name = "BENEFIT_DESC", length = 500)
	private String benefitDESC;

	// status는 이 등급 정책을 현재 사용할지 여부를 뜻한다.
	// 실무에서는 정책을 아예 물리 삭제하기보다 비활성화로 돌려 두는 경우가 많다.
	@Column(name = "STATUS", nullable = false)
	@Builder.Default
	private boolean status = true; // 삭제시 false == 0

	public void changeName(MemberGradeName gradeName) {
		// changeName 같은 메서드는 단순 setter처럼 보여도,
		// "이 엔티티에서 어떤 변경을 허용하겠다"를 조금 더 명확하게 보여 주는 방식이다.
		this.gradeName = gradeName;
	}

	public void changeMinAmount(Long amount) {
		// 등급 승급에 필요한 최소 누적 결제 금액 기준을 바꾼다.
		this.minTotalAmount = amount;
	}

	public void changeMinStayCount(Long count) {
		// 등급 승급에 필요한 최소 숙박 횟수 기준을 바꾼다.
		this.minStayCount = count;
	}

	public void changeMileageRate(Double rate) {
		// 적립 비율을 바꾼다.
		// 이 값이 바뀌면 이후 결제 적립 계산에도 영향을 준다.
		this.mileageRate = rate;
	}

	public void changeBenefitDESC(String benefit) {
		// 프론트에 보여 줄 혜택 설명 문구를 바꾼다.
		this.benefitDESC = benefit;
	}

	public void changeStatus(boolean status) {
		// 등급 정책 자체를 활성/비활성 처리한다.
		this.status = status;
	}
}
