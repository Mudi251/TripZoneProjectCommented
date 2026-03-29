package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.util.ArrayList;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.kh.trip.domain.enums.LodgingStatus;
import com.kh.trip.domain.enums.LodgingType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class LodgingDTO {
	// LodgingDTO:
	// 숙소 등록, 수정, 상세 조회, 목록 응답에 폭넓게 쓰이는 DTO다.
	//
	// 이 DTO는 특히 풀스택 감각을 익히기에 좋아요.
	// 왜냐하면 DB 엔티티 필드뿐 아니라
	// - 업로드 받을 파일(MultipartFile)
	// - 저장된 파일명 목록
	// - 상세 조회 시 객실 목록(RoomDTO)
	// 까지 같이 담고 있어서,
	// 프론트 입력 -> 백엔드 처리 -> 파일 저장 -> 상세 응답
	// 이 흐름을 한 파일에서 어느 정도 느낄 수 있기 때문이다.
	//
	// @NoArgsConstructor(access = AccessLevel.PROTECTED):
	// 기본 생성자를 만들되, 아무 데서나 막 new 하지 않게 범위를 조금 제한한 형태다.
	// 초보자는 이런 옵션값이 낯설 수 있는데,
	// "기본 생성자는 필요하지만 너무 자유롭게 열어두진 않겠다"는 의도라고 보면 된다.

	private Long lodgingNo; // 숙소 번호
	private Long hostNo; // 호스트 번호
	private String lodgingName; // 숙소명
	private LodgingType lodgingType; // 숙소 유형
	private String region; // 지역
	private String address; // 기본 주소
	private String detailAddress; // 상세 주소
	private String zipCode; // 우편번호
	private Double latitude; // 위도
	private Double longitude; // 경도
	private String description; // 숙소 설명
	private String checkInTime; // 체크인 시간
	private String checkOutTime; // 체크아웃 시간
	private LodgingStatus status; // 숙소 상태

	// 업로드 받을 파일들
	// MultipartFile:
	// 스프링이 업로드 파일을 받을 때 자주 쓰는 타입이다.
	// 초보자는 "DTO에 왜 파일이 있지?" 싶을 수 있는데,
	// 숙소 등록 폼에서 이미지 파일을 같이 보내면 이런 필드가 필요해진다.
	@Builder.Default
	private List<MultipartFile> files = new ArrayList<>();

	// 실제 저장된 파일명 목록
	// uploadFileNames:
	// 서버가 파일 저장을 끝낸 뒤, DB나 응답에서 다시 활용하기 위한 파일명 목록이다.
	// 즉 files는 "입력용", uploadFileNames는 "처리 결과용"에 더 가깝다.
	// 이 구분이 안 잡히면 "업로드 전 파일"과 "저장 후 파일명"을 자꾸 헷갈리게 된다.
	@Builder.Default
	private List<String> uploadFileNames = new ArrayList<>();

	// 상세조회 시 같이 내려줄 객실 목록
	// rooms:
	// Lodging 엔티티 하나만 던지는 게 아니라,
	// 상세 화면에서 바로 쓸 수 있게 RoomDTO 목록까지 포함해 응답할 수 있도록 만든 구조다.
	// 이런 설계는 프론트가 화면 렌더링할 때 추가 API를 덜 호출하게 도와줄 수도 있다.
	@Builder.Default
	private List<RoomDTO> rooms = new ArrayList<>();
}
