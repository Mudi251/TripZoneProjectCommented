package com.kh.trip.dto;

// [study] 이 파일은 DTO(Data Transfer Object) 계층이다.
// [study] 프론트엔드가 보내는 요청 데이터나, 백엔드가 응답으로 돌려주는 화면용 데이터를 담는 전용 그릇이다.
// [study] Entity를 그대로 노출하지 않고 필요한 필드만 안전하게 주고받기 위해 사용한다.


import java.util.function.Function;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodeLabelValueDTO {
	// CodeLabelValueDTO:
	// 드롭다운, 셀렉트 박스, 코드 목록 화면에서
	// "값(value) / 보여줄 이름(label)" 한 쌍으로 내려주기 좋은 범용 DTO다.
	//
	// 왜 이런 DTO가 따로 필요할까?
	// 화면은 보통
	// - 내부에서 쓸 값
	// - 사용자에게 보여줄 문구
	// 를 따로 원한다.
	// 예를 들어 관리자 화면 드롭다운에서
	// value는 "A01"이고, label은 "관리자"일 수 있다.
	//
	// 이런 패턴은 생각보다 자주 나오기 때문에
	// 공통 DTO로 빼두면 중복을 꽤 줄일 수 있다.

	// value:
	// 화면 뒤쪽이나 요청값으로 실제 사용할 코드
	private String value;
	// label:
	// 사용자에게 보여줄 친화적인 이름
	private String label;

	// of(...):
	// 정적 팩토리 메서드다.
	// "아무 엔티티나 받아서 value/label 구조로 바꾸자"는 목적의 도우미 메서드라고 보면 된다.
	//
	// 누가 제공하나?
	// CodeLabelValueDTO 클래스 자신이 제공한다.
	//
	// 입력값:
	// 1. entity: 원본 객체
	// 2. valueExtractor: 원본에서 value를 어떻게 꺼낼지 알려주는 함수
	// 3. labelExtractor: 원본에서 label을 어떻게 꺼낼지 알려주는 함수
	//
	// 반환값:
	// CodeLabelValueDTO
	//
	// 초보자 포인트:
	// `Function<T, String>` 같은 문법이 처음엔 무서울 수 있는데,
	// 쉽게 말하면 "이 객체에서 어떤 문자열을 뽑아올지 알려주는 작은 규칙" 정도로 생각하면 된다.
	public static <T> CodeLabelValueDTO of(T entity, Function<T, String> valueExtractor,
			Function<T, String> labelExtractor) {
		return CodeLabelValueDTO.builder().value(valueExtractor.apply(entity)).label(labelExtractor.apply(entity)).build();
	}
	
	/*** 실제 서비스 단에서 사용하는 예시 ***
	public List<CodeLabelValue> getGroupCodes() {
    List<GroupCode> list = repository.findAll();
    return list.stream()
               .map(entity -> CodeLabelValue.of(entity, GroupCode::getGroupCode, GroupCode::getGroupName))
               .toList();
	}
	*/
}
