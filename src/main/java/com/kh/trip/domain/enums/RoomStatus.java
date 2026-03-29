package com.kh.trip.domain.enums;

// [study] 이 파일은 Enum 타입이다.
// [study] 상태값이나 종류값을 문자열로 흩어 쓰지 않고, 허용 가능한 값만 안전하게 묶어 관리한다.
// [study] Entity, DTO, Service에서 이 Enum을 사용하면 오타를 줄이고 조건 분기를 읽기 쉽게 만들 수 있다.


public enum RoomStatus {
	// AVAILABLE:
	// 예약 가능한 상태
	// 프론트에서는 "예약하기 버튼을 보여줄 수 있는 상태"와도 연결된다.
	AVAILABLE,

	// UNAVAILABLE:
	// 예약 불가능 상태
	// 판매 중지, 점검, 재고 소진 같은 이유와 연결될 수 있다.
	// 초보자 때 자주 놓치는 포인트:
	// 객실은 단순히 "있다/없다"가 아니라 운영 상태도 함께 관리해야 한다.
	// 그래야 예약 차단, 점검, 숨김 같은 정책을 깔끔하게 다룰 수 있다.
	UNAVAILABLE

}
