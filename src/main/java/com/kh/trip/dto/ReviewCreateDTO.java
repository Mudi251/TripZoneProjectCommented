package com.kh.trip.dto; 

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.util.List;

import lombok.AllArgsConstructor; 
import lombok.Builder; 
import lombok.Getter; 
import lombok.NoArgsConstructor; 

@Getter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class ReviewCreateDTO {
	// ReviewCreateDTO:
	// 리뷰 "작성 요청" 전용 DTO다.
	//
	// 여기서 중요한 포인트:
	// ReviewSummaryDTO처럼 응답용 DTO와 달리,
	// 이 클래스는 프론트가 "새 리뷰를 만들기 위해" 보내는 입력값 묶음이다.
	// 즉 작성 폼에서 사용자가 입력한 값들이 여기로 모인다고 보면 된다.

    private Long bookingNo; // 어떤 예약에 대한 리뷰인지
    private Long lodgingNo; // 어떤 숙소에 대한 리뷰인지
    private Integer rating; // 평점
    private String content; // 리뷰 내용
    // imageUrls:
    // 업로드가 끝난 뒤 저장된 리뷰 이미지 경로 목록이라고 보면 된다.
    // 파일 자체를 보내는 구조일 수도 있고, 업로드 선처리 후 URL만 넘기는 구조일 수도 있는데
    // 현재 이 DTO는 "이미지 식별 문자열"을 받는 쪽에 더 가깝다.
    private List<String> imageUrls; //리뷰이미지
}
