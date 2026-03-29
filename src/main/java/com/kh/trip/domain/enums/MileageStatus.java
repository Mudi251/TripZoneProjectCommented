package com.kh.trip.domain.enums;

// [study] 이 파일은 Enum 타입이다.
// [study] 상태값이나 종류값을 문자열로 흩어 쓰지 않고, 허용 가능한 값만 안전하게 묶어 관리한다.
// [study] Entity, DTO, Service에서 이 Enum을 사용하면 오타를 줄이고 조건 분기를 읽기 쉽게 만들 수 있다.


public enum MileageStatus {
	// NORMAL:
	// 정상 유효한 이력
	// 마일리지 적립/사용 이력이 아직 살아 있는 상태라고 보면 된다.
	// 화면에서는 보통 이 상태인 이력만 정상 합계 계산에 포함시키는 경우가 많다.
	NORMAL,

	// CANCELED:
	// 취소 처리된 이력
	// 예를 들어 잘못 적립된 기록을 취소했다면 이런 상태를 쓸 수 있다.
	// 이런 상태값이 없으면 나중에
	// "적립은 취소됐는데 기록은 왜 남아 있지?"
	// 같은 상황을 설명하기 어려워진다.
	CANCELED
}
