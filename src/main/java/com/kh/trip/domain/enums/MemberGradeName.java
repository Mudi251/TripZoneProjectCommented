package com.kh.trip.domain.enums;

// [study] 이 파일은 Enum 타입이다.
// [study] 상태값이나 종류값을 문자열로 흩어 쓰지 않고, 허용 가능한 값만 안전하게 묶어 관리한다.
// [study] Entity, DTO, Service에서 이 Enum을 사용하면 오타를 줄이고 조건 분기를 읽기 쉽게 만들 수 있다.


public enum MemberGradeName {
	// BASIC:
	// 기본 회원 등급
	// 처음 가입한 사용자가 보통 여기서 시작한다.
	BASIC,

	// SILVER:
	// 기본보다 한 단계 높은 등급
	// 누적 결제액, 숙박 횟수 같은 조건이 쌓였을 때 올라갈 수 있다.
	SILVER,

	// GOLD:
	// 상위 고객 등급
	// 등급 이름은 단순 라벨이 아니라
	// 할인율, 적립률, 운영 우대 정책 같은 것과 연결되기 쉽다.
	GOLD,

	// BLACK:
	// 최상위 VIP 개념으로 이해하면 쉽다.
	// 이런 상위 등급은 나중에 마케팅/CRM 전략과도 연결될 수 있다.
	BLACK
}
