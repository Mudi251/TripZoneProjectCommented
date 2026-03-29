
package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.

import com.kh.trip.domain.common.BaseTimeEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// @Entity:
// JPA에게 "이 클래스는 DB 테이블과 연결되는 엔티티다" 라고 알려주는 애노테이션이다.
// 이게 있어야 스프링/JPA가 이 클래스를 테이블처럼 다룰 수 있다.
@Entity
// @Table(name = "USERS"):
// 실제 DB 테이블 이름이 USERS 라는 뜻이다.
// 클래스 이름이 User여도 테이블 이름은 다를 수 있기 때문에 이렇게 명시해 두는 경우가 많다.
@Table(name = "USERS")
// @Getter:
// Lombok이 getter 메서드를 자동으로 만들어 준다.
// 예를 들어 getUserNo(), getEmail() 같은 메서드를 직접 안 써도 쓸 수 있게 된다.
@Getter
// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// 매개변수 없는 기본 생성자를 Lombok이 자동 생성해 준다.
// access = PROTECTED 라는 건 JPA가 엔티티를 만들 때는 쓸 수 있게 두되,
// 바깥 코드에서 아무 생각 없이 new User()를 남발하지 못하게 조금 제한하는 설계다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// @AllArgsConstructor:
// 모든 필드를 매개변수로 받는 생성자를 자동으로 만들어 준다.
// 다만 실무에서는 이 생성자를 직접 막 쓰기보다 Builder 쪽을 더 많이 쓰는 편이다.
@AllArgsConstructor
// @Builder:
// 필요한 값만 골라서 보기 좋게 객체를 만들 수 있게 도와주는 Lombok 기능이다.
// 필드가 많아질수록 생성자보다 Builder가 훨씬 읽기 편해지는 경우가 많다.
@Builder
public class User extends BaseTimeEntity {
	// User 엔티티:
	// 회원 한 명의 핵심 계정 정보를 담는 클래스다.
	// 회원 리스트, 관리자 회원 상세, 마이페이지, 예약자 정보 등 많은 기능의 출발점이 된다.
	//
	// 이 클래스가 BaseTimeEntity를 상속받기 때문에
	// regDate/updDate도 함께 가진다.
	//
	// 설계자 관점에서 보면,
	// User는 "공통 회원 본체"다.
	// 로그인 방식(password, social provider)이나 권한(role), 호스트 확장 정보는 따로 떼어 두고
	// 여기에는 대부분의 화면과 업무에서 공통으로 참조할 핵심 신원 정보를 두는 식이다.

	// @Id:
	// 이 필드가 USERS 테이블의 기본키(PK)라는 뜻이다.
	@Id
	// @GeneratedValue(...):
	// userNo 값을 직접 넣지 않아도 DB 시퀀스로 자동 생성하겠다는 뜻이다.
	// strategy = GenerationType.SEQUENCE 는 Oracle에서 자주 쓰는 시퀀스 전략이다.
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_users")
	// name 은 JPA 내부 생성기 이름, sequenceName 은 실제 DB 시퀀스 이름이다.
	@SequenceGenerator(name = "seq_users", sequenceName = "SEQ_USERS", allocationSize = 1)
	@Column(name = "USER_NO")
	// userNo:
	// 프로젝트 전체에서 회원을 식별하는 가장 중요한 번호다.
	// JWT 토큰에도 이 값이 들어가고, 예약/결제/위시리스트/문의가 모두 이 회원 번호와 연결된다.
	private Long userNo;

	@Column(name = "USER_NAME", nullable = false, length = 100)
	// userName:
	// 화면에 보여줄 회원 이름이다.
	private String userName;

	@Column(name = "EMAIL", nullable = false, length = 100, unique = true)
	// email:
	// 일반 로그인 식별자 또는 연락용 메일 주소로 쓰인다.
	// unique=true 이므로 같은 이메일은 두 번 저장할 수 없다.
	// 실무에서는 이메일이 로그인 ID인지, 단순 연락처인지 정책이 갈릴 수 있다.
	// 그래서 이 필드를 볼 때는 "우리 서비스는 이메일을 어떤 용도로 쓰는가?"를 같이 보는 습관이 좋다.
	private String email;

	@Column(name = "PHONE", nullable = false, length = 20)
	// phone:
	// 회원 연락처다. 내 정보 수정, 관리자 상세 조회 등에서 사용된다.
	private String phone;

	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 사용자가 하나의 회원등급을 공유할 수 있으니 다대일 관계다.
	// fetch = FetchType.LAZY 는 User를 읽는 순간 등급 정책 전체를 바로 읽지 않게 하려는 선택이다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "GRADE_NAME")
	// memberGrade:
	// 회원 등급 정보를 다른 테이블(MemberGrade)과 연결한다.
	// 예: BRONZE, SILVER, GOLD
	//
	// ManyToOne인 이유:
	// 여러 회원이 같은 등급을 가질 수 있기 때문이다.
	private MemberGrade memberGrade;

	@Builder.Default
	@Column(name = "MILEAGE", nullable = false)
	// mileage:
	// 현재 사용 가능한 마일리지 잔액이다.
	// 마이페이지와 결제/적립 로직에서 자주 조회한다.
	// 이 값 하나만 믿고 끝내지 않고, MileageHistory 같은 이력 테이블과 같이 보는 구조가 안정적이다.
	private Long mileage = 0L;

	@Builder.Default
	@Column(name = "TOTAL_SPENT", nullable = false)
	// totalSpent:
	// 누적 결제 금액이다.
	// 회원 등급 산정, 관리자 통계, 고객 가치 판단 등에 활용할 수 있다.
	// 설계자 입장에서는 "등급 계산을 매번 결제 테이블 전체 합산으로 할지, 누적값을 둘지"를 고민하게 되는데,
	// 누적값을 두면 조회는 빨라지지만 동기화 책임이 생긴다는 점도 같이 기억하면 좋다.
	private Long totalSpent = 0L;

	@Builder.Default
	@Column(name = "STAY_COUNT", nullable = false)
	// stayCount:
	// 숙박 완료 횟수다.
	// 충성 고객 판단이나 등급 계산 기준으로 사용할 수 있다.
	// 이 값이 있으면 "얼마를 썼는가"와 "얼마나 자주 왔는가"를 분리해서 볼 수 있다.
	private Long stayCount = 0L;

	@Builder.Default
	@Column(name = "ENABLED", nullable = false, length = 1)
	// enabled:
	// "1"이면 활성 회원, "0"이면 탈퇴/비활성 회원처럼 사용하는 상태값이다.
	// 관리자 회원 리스트에서 활성/비활성 필터링할 때 쓰인다.
	// 실무에서는 물리 삭제보다 이런 논리 삭제(soft delete) 방식을 자주 쓴다.
	// 그래야 예약/결제/문의 같은 과거 기록과의 연결이 덜 깨진다.
	private String enabled = "1";

	public void changePhone(String phone) {
		// changePhone():
		// 엔티티 내부 상태를 변경하는 메서드다.
		// 보통 마이페이지 내 정보 수정 서비스가 이 메서드를 부른다.
		// 실무에서는 이런 단순 변경도 검증 없이 막 열어두면 형식이 잘못된 값이 쌓일 수 있어서,
		// 실제 검증은 DTO/Service 쪽에서 같이 걸어주는 경우가 많다.
		this.phone = phone;
	}

	public void addMileage(Long amount) {
		// addMileage(amount):
		// 매개변수 amount 만큼 현재 마일리지를 늘린다.
		// 적립 이벤트, 결제 적립, 관리자 수동 지급 같은 흐름에서 호출될 수 있다.
		// 이런 누적 메서드는 편하지만, 이력(MileageHistory)을 같이 남기지 않으면 나중에 왜 늘었는지 설명하기 어려워진다.
		this.mileage += amount;
	}

	public void useMileage(Long amount) {
		// useMileage(amount):
		// 결제에서 쓴 마일리지만큼 차감한다.
		// 여기서 음수 방어를 안 하면 잔액이 마이너스로 내려가는 버그가 날 수 있으니,
		// 실제 안전장치는 보통 서비스 계층에서 잔액 검증과 함께 둔다.
		this.mileage -= amount;
	}

	public void changeEnabled(String enabled) {
		// 회원 탈퇴/복구 기능에서 활성 상태를 바꿀 때 사용한다.
		// 실무에서는 진짜 삭제보다 이런 논리 삭제를 많이 쓰는데,
		// 이유는 예약/결제/문의 같은 과거 데이터와 연결이 깨지지 않게 하려는 것이다.
		this.enabled = enabled;
	}

	public void addTotalSpent(Long totalSpent) {
		// 결제 완료 후 누적 결제 금액을 증가시킬 때 사용할 수 있다.
		// 등급 계산이나 VIP 판단이 이 값에 의존하면, 이 값이 틀어졌을 때 생각보다 영향이 크다.
		this.totalSpent += totalSpent;
	}

	public void addStayCount(Long stayCount) {
		// 숙박 완료 처리 후 누적 숙박 횟수를 증가시킬 때 사용할 수 있다.
		// "돈은 많이 안 썼지만 자주 오는 고객"을 분리해서 보고 싶을 때 이 값이 꽤 유용하다.
		this.stayCount += stayCount;
	}

	public void changeMemberGrade(MemberGrade memberGrade) {
		// 회원 등급 재산정 시 새로운 등급 엔티티를 연결한다.
		// 보통 결제 완료, 숙박 완료 뒤에 등급 재평가 로직이 이 메서드를 부를 수 있다.
		this.memberGrade = memberGrade;
	}
}
