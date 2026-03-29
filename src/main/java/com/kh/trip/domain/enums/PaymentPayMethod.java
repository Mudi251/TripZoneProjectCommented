package com.kh.trip.domain.enums;

// [study] 이 파일은 Enum 타입이다.
// [study] 상태값이나 종류값을 문자열로 흩어 쓰지 않고, 허용 가능한 값만 안전하게 묶어 관리한다.
// [study] Entity, DTO, Service에서 이 Enum을 사용하면 오타를 줄이고 조건 분기를 읽기 쉽게 만들 수 있다.


public enum PaymentPayMethod {

	// CARD:
	// 일반 카드 결제
	// 신용카드/체크카드 같은 가장 익숙한 결제 수단이라고 생각하면 된다.
	CARD,
	// BANK_TRANSFER:
	// 계좌이체
	// 사용자가 은행 계좌를 통해 바로 이체하는 방식
	BANK_TRANSFER,
	// VIRTUAL_ACCOUNT:
	// 가상계좌
	// 주문마다 임시 계좌를 발급받아 입금하는 방식
	// 실무에선 입금 확인 시점이 늦어질 수 있어서 처리 흐름이 카드보다 까다로운 편이다.
	VIRTUAL_ACCOUNT,
	// MOBILE:
	// 휴대폰 결제
	// 통신 요금 합산 청구 같은 흐름을 떠올리면 이해가 쉽다.
	MOBILE,
	// EASY_PAY:
	// 카카오페이, 네이버페이 같은 간편결제
	// 프론트에선 보통 "간편결제" 버튼 하나로 보이지만,
	// 운영이나 정산에선 일반 카드와 구분해서 보고 싶을 때가 많아서 이런 enum이 의미 있다.
	EASY_PAY
}
