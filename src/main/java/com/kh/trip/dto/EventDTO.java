package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.



import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.kh.trip.domain.enums.EventStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventDTO {
	// EventDTO:
	// 이벤트 등록/수정/목록/상세 화면에서 쓰는 DTO다.
	//
	// 이 DTO를 보면 풀스택 흐름이 꽤 잘 드러난다.
	// - title, content, status, 기간은 이벤트 본문 데이터
	// - coupons, couponNames는 이벤트와 연결된 쿠폰 정보
	// - file은 업로드 입력값
	// - thumbnailUrl은 저장 결과로 다시 화면에 보여줄 값
	//
	// 즉 입력용 필드와 출력용 필드가 같이 섞여 있는 "실전형 DTO"라고 보면 된다.
	private Long eventNo;
	private Long adminUser;
    private String title;
    // title:
    // 이벤트 목록 카드와 상세 페이지에서 가장 먼저 보이는 제목
    private String content;
    // content:
    // 이벤트 본문 설명
    private String thumbnailUrl;
    // thumbnailUrl:
    // 저장이 끝난 뒤 화면에 다시 보여줄 썸네일 경로
    private LocalDateTime startDate;
    // startDate:
    // 이벤트 시작 시각
    private LocalDateTime endDate;
    // endDate:
    // 이벤트 종료 시각
    private Long viewCount;
    // viewCount:
    // 조회수 같은 운영 통계값
    private EventStatus status;
    // status:
    // DRAFT, ONGOING, HIDDEN 같은 상태값
    // 프론트는 이 값을 보고 공개 여부를 분기할 수 있다.
    // coupons:
    // 이벤트와 연결할 쿠폰 번호 목록이다.
    // 프론트에서 체크박스나 선택 UI로 고른 couponNo 목록이 여기로 들어온다고 생각하면 쉽다.
    private List<Long> coupons;
    // couponNames:
    // 상세/조회 화면에서 바로 표시하기 쉽게 쿠폰 이름 목록까지 담아둘 수 있다.
    // Entity에는 없는 "화면 편의용 필드"의 대표 예시다.
    private List<String> couponNames;
    // file:
    // 이벤트 썸네일 업로드용 파일 입력값이다.
    // MultipartFile처럼 파일 타입이 DTO에 들어오는 걸 보면,
    // DTO는 단순 DB 복사본이 아니라 요청 자체를 담는 그릇이라는 감각이 더 선명해진다.
    // 실무에서는 이런 파일 필드 때문에 DTO가 더 "화면 중심 구조"가 되기 쉽다.
    private MultipartFile file;
}
