package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import lombok.Builder;
import lombok.Data;

@Data
public class PageResponseDTO<E> {
	// PageResponseDTO<E>:
	// 페이징 결과를 프론트에 보내기 위한 공통 응답 DTO다.
	//
	// E는 제네릭 타입이다.
	// 쉽게 말해 "안에 담기는 실제 데이터 종류"를 뜻한다.
	// 예:
	// - PageResponseDTO<UserDTO>
	// - PageResponseDTO<BookingItem>
	//
	// 즉 이 클래스 하나로 여러 목록 화면의 페이지 응답을 재사용할 수 있다.
	//
	// 쉽게 말하면,
	// "실제 목록 데이터"와 "페이지 버튼 계산 결과"를 한 번에 묶어 보내는 공통 응답 박스다.
	// 프론트는 이 DTO 하나만 받아도 목록과 페이지네이션 UI를 같이 그릴 수 있다.
	private List<E> dtoList;
	private List<Integer> pageNumList;
	private PageRequestDTO pageRequestDTO;
	private boolean prev;
	// prev:
	// "이전 페이지 묶음" 버튼을 보여줄지 여부다.
	// 예를 들어 11~20 페이지 구간을 보고 있다면, 1~10으로 돌아가는 버튼이 필요할 수 있다.
	private boolean next;
	// next:
	// "다음 페이지 묶음" 버튼을 보여줄지 여부다.
	// 데이터가 많아질수록 이런 계산을 백엔드가 미리 해 주면 프론트가 훨씬 편해진다.
	private int totalCount;
	private int prevPage;
	private int nextPage;
	private int totalPage;
	private int current;

	@Builder(builderMethodName = "withAll")
	public PageResponseDTO(List<E> dtoList, PageRequestDTO pageRequestDTO, long totalCount) {
		// dtoList:
		// 현재 페이지에 실제로 보여줄 데이터 목록
		//
		// pageRequestDTO:
		// 프론트가 요청한 현재 페이지 번호, 페이지 크기
		//
		// totalCount:
		// 전체 데이터 개수
		this.dtoList = dtoList;
		this.pageRequestDTO = pageRequestDTO;
		this.totalCount = (int) totalCount;

		// 아래 계산은 "페이지 번호 바"를 만들기 위한 로직이다.
		// 예를 들어 1~10, 11~20처럼 10개 단위로 페이지 번호 묶음을 보여주기 위해
		// 시작/끝 페이지를 계산한다.
		int end = (int) (Math.ceil(pageRequestDTO.getPage() / 10.0)) * 10;
		int start = end - 9;
		int last = (int) (Math.ceil((totalCount / (double) pageRequestDTO.getSize())));
		end = end > last ? last : end;
		// 여기 계산이 처음엔 꽤 낯설 수 있다.
		// 쉽게 말하면
		// "지금 페이지가 속한 10개 단위 묶음의 시작/끝 번호를 계산한다"는 뜻이다.
		// 예:
		// 현재 페이지가 7이면 1~10 묶음
		// 현재 페이지가 13이면 11~20 묶음
		this.prev = start > 1;
		this.next = totalCount > end * pageRequestDTO.getSize();
		// IntStream.rangeClosed(start, end):
		// start부터 end까지 숫자를 하나씩 만들어 주는 자바 스트림 기능이다.
		// 예를 들어 1~5 페이지 버튼 목록을 만들 때 쓰기 좋다.
		this.pageNumList = IntStream.rangeClosed(start, end).boxed().collect(Collectors.toList());
		// pageNumList:
		// 화면 하단 페이징 버튼들 [1,2,3,4,5...] 같은 목록이 된다.
		if (prev) {
			this.prevPage = start - 1;
			// prevPage:
			// 이전 묶음으로 이동할 때 눌러야 할 대표 페이지 번호다.
		}
		if (next) {
			this.nextPage = end + 1;
			// nextPage:
			// 다음 묶음으로 이동할 때 눌러야 할 대표 페이지 번호다.
		}
		this.totalPage = this.pageNumList.size();
		this.current = pageRequestDTO.getPage();
		// current:
		// 현재 사용자가 보고 있는 페이지 번호다.
		// 프론트는 이 값을 보고 현재 버튼에 active 스타일을 줄 수 있다.
	}
}
