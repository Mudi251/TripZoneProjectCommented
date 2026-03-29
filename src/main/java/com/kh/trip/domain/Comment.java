package com.kh.trip.domain;

// [study] 이 파일은 Domain(Entity) 계층이다.
// [study] 보통 DB 테이블 한 장과 연결되며, 컬럼 값은 필드로 매핑되고 연관관계는 다른 Entity와 연결된다.
// [study] Repository와 Service를 거쳐 조회/저장되며, 필요하면 DTO로 변환되어 화면으로 나간다.
// [study] Comment는 문의(Inquiry)에 달리는 답변/댓글 엔티티다.
// [study] 사용자가 문의를 남기고, 관리자나 운영자가 답변을 다는 흐름을 떠올리면 이해가 쉽다.
// [study] 이런 엔티티가 있으면 "문의 본문"과 "답변 내용"을 분리해서 관리할 수 있어서 운영 흐름이 더 깔끔해진다.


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
// 문의 답변/댓글 데이터를 DB 엔티티로 관리하겠다는 뜻이다.
@Entity

// @Table(name = "COMMENTS"):
// 실제 테이블 이름을 COMMENTS로 지정한다.
@Table(name = "COMMENTS")

// @Getter:
// getter 자동 생성
@Getter

// @NoArgsConstructor(access = AccessLevel.PROTECTED):
// JPA용 기본 생성자 자동 생성
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// @AllArgsConstructor:
// 모든 필드 생성자 자동 생성
@AllArgsConstructor

// @Builder:
// builder 생성 지원
@Builder
public class Comment extends BaseTimeEntity {

	// commentNo는 댓글 한 건의 번호다.
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_comments")
	@SequenceGenerator(name = "seq_comments", sequenceName = "SEQ_COMMENTS", allocationSize = 1)
	@Column(name = "COMMENT_NO")
	private Long commentNo;

	// inquiry는 이 댓글이 어떤 문의에 달린 것인지 가리킨다.
	// 문의 하나에 댓글/답변이 붙는 구조를 만들기 위한 연관관계다.
	// @ManyToOne(fetch = FetchType.LAZY):
	// 여러 댓글이 하나의 문의에 달릴 수 있으니 다대일 관계다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "INQUIRY_NO", nullable = false)
	private Inquiry inquiry;

	// user는 이 댓글을 작성한 사용자다.
	// 여기서는 관리자 답변처럼 쓰일 가능성이 커 보이지만, 구조상 작성 주체를 남기는 게 중요하다.
	// user:
	// 댓글 작성 주체다.
	// 컬럼명이 ADMIN_NO라서 운영자 답변을 주 용도로 보는 설계임을 짐작할 수 있다.
	// 이런 네이밍은 나중에 일반 사용자 댓글 기능까지 붙일지 여부를 설계할 때도 기준이 된다.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ADMIN_NO", nullable = false)
	private User user;

	// content는 실제 답변 본문이다.
	// 화면에서는 단순 텍스트지만, 운영 입장에서는 "문의에 어떤 답을 했는가"라는 기록 자체가 중요하다.
	@Column(name = "CONTENT", nullable = false)
	private String content;

	public void changeContent(String content) {
		// 답변 수정도 업무상 의미가 있다.
		// 오탈자 수정일 수도 있고, 잘못된 답변을 바로잡는 것일 수도 있어서
		// 이런 변경 메서드도 생각보다 자주 쓰이게 된다.
		this.content = content;
	}
}
