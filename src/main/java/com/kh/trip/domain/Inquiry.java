package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] Inquiry는 사용자가 남긴 문의 데이터를 표현하는 엔티티다.
// [study] 마이페이지 문의내역, 관리자 문의 처리 화면, 상태 추적 같은 기능이 결국 이 엔티티를 중심으로 움직인다.
// [study] 문의는 단순 게시글처럼 보여도, 작성자(user), 유형(type), 상태(status)가 같이 엮이기 때문에 생각보다 구조가 중요하다.


import com.kh.trip.domain.common.BaseTimeEntity;
import com.kh.trip.domain.enums.InquiryStatus;
import com.kh.trip.domain.enums.InquiryType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
// 이 클래스가 INQUIRIES 테이블과 연결되는 엔티티라는 뜻이다.
@Entity
// @Table(name = "INQUIRIES"):
// 실제 DB 테이블 이름을 INQUIRIES로 지정한다.
@Table(name = "INQUIRIES")
// @Getter:
// getter 메서드를 Lombok이 자동 생성한다.
@Getter
// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자를 만들되 protected로 제한하는 패턴이다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// @AllArgsConstructor:
// 모든 필드를 받는 생성자를 자동 생성한다.
@AllArgsConstructor
// @Builder:
// 빌더 패턴으로 객체를 생성할 수 있게 해 준다.
@Builder
public class Inquiry extends BaseTimeEntity {
	// inquiryNo는 문의 한 건을 구별하는 기본 키다.
	// @Id:
	// INQUIRY_NO를 기본 키로 사용한다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_inquiries")
	@SequenceGenerator(name = "seq_inquiries", sequenceName = "SEQ_INQUIRIES", allocationSize = 1)
	@Column(name = "INQUIRY_NO")
	private Long inquiryNo;

	// user는 "누가 이 문의를 작성했는지"를 뜻한다.
	// 나중에 마이페이지에서 "내 문의만 보기" 같은 기능은 결국 이 연관관계를 따라간다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 문의가 한 사용자에게 속할 수 있으니 다대일 관계다.
	// fetch = FetchType.LAZY 는 문의 목록을 읽을 때 사용자 전체 정보까지 바로 읽지 않겠다는 뜻이다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USER_NO", nullable = false)
	private User user;

	// inquiryType은 시스템문의인지, 운영문의인지 같은 분류다.
	// 유형이 있으면 관리자 화면에서 필터링하거나 담당 흐름을 나누기 쉬워진다.
	// @Enumerated(EnumType.STRING):
	// 문의 유형(enum)을 문자열로 저장한다.
	@Enumerated(EnumType.STRING)
	@Column(name = "INQUIRY_TYPE", nullable = false)
	private InquiryType inquiryType;

	// title, content는 사용자가 실제로 입력하는 핵심 본문이다.
	// 화면에서는 단순 텍스트지만, 길이 제한과 상태 흐름을 같이 고려해야 한다.
	@Column(name = "TITLE", nullable = false, length = 300)
	private String title;

	@Column(name = "CONTENT", nullable = false, length = 3000)
	private String content;

	// status는 InquiryStatus enum이다.
	// 사용자는 이 값으로 "아직 답변 전인지, 처리 완료인지"를 체감하게 된다.
	@Enumerated(EnumType.STRING)
	@Builder.Default
	@Column(name = "STATUS", nullable = false)
	private InquiryStatus status = InquiryStatus.PENDING;

	public void changeTitle(String title) {
		// changeTitle(...):
		// 문의 제목을 바꾸는 도메인 메서드다.
		// 단순 setter처럼 보여도, 엔티티가 자기 상태를 스스로 바꾸는 통로라고 생각하면 좋다.
		this.title = title;
	}

	public void changeContent(String content) {
		// changeContent(...):
		// 문의 본문 수정
		this.content = content;
	}

	public void changeStatus(InquiryStatus status) {
		// 상태 변경은 특히 중요하다.
		// 이 값 하나 잘못 바뀌면, 사용자 화면에서는 아직 대기 중인데 관리자 쪽은 완료처럼 보일 수도 있다.
		// 그래서 상태 관련 메서드는 단순 setter처럼 보여도 꽤 조심해서 보는 습관이 좋다.
		this.status = status;
	}

}
