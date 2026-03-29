package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] HostProfile은 일반 사용자(User)가 "호스트 역할"로 확장될 때 필요한 사업자 정보를 담는 엔티티다.
// [study] 쉽게 말하면, 사용자 공통 정보는 User에 있고, 호스트 운영에 필요한 사업 정보는 HostProfile에 따로 둔 구조다.
// [study] 이런 분리는 실무에서도 자주 쓰인다. 공통 사용자 정보와 역할별 확장 정보를 한 테이블에 다 몰아넣기 시작하면 나중에 꽤 지저분해지기 때문이다.


import java.time.LocalDateTime;

import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.HostApprovalStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// 이 클래스가 HOST_PROFILES 테이블과 연결되는 엔티티라는 뜻이다.
@Entity
// @Table(name = "HOST_PROFILES"):
// 실제 DB 테이블 이름을 HOST_PROFILES로 지정한다.
@Table(name = "HOST_PROFILES")
// @Getter:
// getter 메서드를 Lombok이 자동 생성한다.
@Getter
// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// 기본 생성자를 만들되 protected로 제한한다.
// 여기서 access = ... 부분도 꼭 읽어야 한다.
// "생성자는 만들지만, 아무 데서나 함부로 쓰진 못하게 하자"는 의도가 들어 있다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 만들어 준다.
@AllArgsConstructor
// @Builder:
// builder 패턴으로 객체를 만들 수 있게 한다.
@Builder
public class HostProfile extends BaseTimeEntity {

	// hostNo는 호스트 프로필 자체의 기본 키다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_host_profiles")
	@SequenceGenerator(name = "seq_host_profiles", sequenceName = "SEQ_HOST_PROFILES", allocationSize = 1)
	// @Column(name = "HOST_NO"):
	// 이 필드가 DB의 HOST_NO 컬럼과 연결된다는 뜻이다.
	@Column(name = "HOST_NO")
	private Long hostNo;

	// user는 이 호스트 프로필의 주인인 사용자다.
	// @OneToOne인 이유는 "사용자 한 명당 호스트 프로필 하나" 구조를 만들기 위해서다.
	// 즉 모든 사용자가 호스트는 아니지만, 호스트가 된 사용자는 자기 프로필 하나를 가진다고 이해하면 된다.
	// @OneToOne:
	// 사용자 1명당 호스트 프로필 1개라는 관계를 뜻한다.
	@OneToOne
	// @JoinColumn(...):
	// - name = "USER_NO" : 외래키 컬럼 이름
	// - nullable = false : 반드시 값이 있어야 함
	// - unique = true : 같은 USER_NO가 두 번 들어오면 안 됨
	// 즉 "한 사용자당 호스트 프로필 하나"를 DB 차원에서도 강하게 보장하려는 의도가 있다.
	@JoinColumn(name = "USER_NO", nullable = false, unique = true)
	private User user;

	// businessName, businessNumber, ownerName은 호스트 심사/운영에 필요한 사업 정보다.
	@Column(name = "BUSINESS_NAME", nullable = false, length = 100)
	private String businessName;

	@Column(name = "BUSINESS_NUMBER", nullable = false, length = 50, unique = true)
	private String businessNumber;

	@Column(name = "OWNER_NAME", nullable = false, length = 100)
	private String ownerName;

	// approvalStatus는 호스트 승인이 어디까지 진행됐는지 보여 주는 핵심 상태값이다.
	// 이 값이 바뀌면 화면 문구도 달라지고, 실제 운영 가능 여부도 달라질 수 있다.
	// @Builder.Default:
	// Builder로 객체를 만들 때도 기본값을 유지하게 해 주는 Lombok 기능이다.
	// 이게 없으면 builder 사용 시 PENDING 기본값이 생각처럼 안 들어갈 수 있다.
	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(name = "APPROVAL_STATUS", nullable = false, length = 20)
	private HostApprovalStatus approvalStatus = HostApprovalStatus.PENDING;

	// approvedBy / approvedAt / rejectReason은 심사 흔적을 남기는 필드다.
	// 실무에서는 이런 기록이 나중에 "누가 왜 승인/거절했는지"를 추적하는 데 꽤 중요하다.
	@Column(name = "APPROVED_BY")
	private Long approvedBy;

	@Column(name = "APPROVED_AT")
	private LocalDateTime approvedAt;

	@Column(name = "REJECT_REASON", length = 300)
	private String rejectReason;

	@Builder.Default
	@Column(name = "ENABLED", nullable = false, length = 1)
	private String enabled = "1";

	public void changeEnabled(String enabled) {
		this.enabled = enabled;
	}

	public void approve(Long adminUserNo) {
		// approve(...)는 단순 상태 변경처럼 보여도,
		// 실제로는 승인 상태, 승인자, 승인시각, 거절사유 초기화까지 한 번에 묶어서 처리한다.
		// 이런 메서드를 보면 "업무 의미가 있는 변경은 한 메서드로 묶는구나" 하는 감각을 익히면 좋다.
		this.approvalStatus = HostApprovalStatus.APPROVED;
		this.approvedBy = adminUserNo;
		this.approvedAt = LocalDateTime.now();
		this.rejectReason = null;
	}

	public void reject(Long adminUserNo, String rejectReason) {
		// reject(...)도 마찬가지로 상태만 바꾸는 게 아니라,
		// 누가 거절했는지, 왜 거절했는지까지 같이 남긴다.
		// 실무에서는 이런 기록이 안 남으면 나중에 운영팀과 사용자 사이에서 꽤 난감한 상황이 생길 수 있다.
		this.approvalStatus = HostApprovalStatus.REJECTED;
		this.approvedBy = adminUserNo;
		this.approvedAt = LocalDateTime.now();
		this.rejectReason = rejectReason;
	}

	public void updateForResubmit(String businessName, String businessNumber, String ownerName) {
		// 재심사 요청 시에는 사업 정보만 다시 바꾸는 게 아니라,
		// 승인 상태를 다시 PENDING으로 돌리고, 이전 심사 흔적도 적절히 초기화한다.
		// 이런 흐름은 "상태 전이(state transition)" 감각으로 보면 이해가 더 잘 된다.
		this.businessName = businessName;
		this.businessNumber = businessNumber;
		this.ownerName = ownerName;
		this.approvalStatus = HostApprovalStatus.PENDING;
		this.approvedBy = null;
		this.approvedAt = null;
		this.rejectReason = null;

	}
}
