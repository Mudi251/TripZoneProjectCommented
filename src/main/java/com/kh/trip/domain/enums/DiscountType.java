package com.kh.trip.domain.enums;

// [study] 이 파일은 Enum 타입이다.
// [study] 상태값이나 종류값을 문자열로 흩어 쓰지 않고, 허용 가능한 값만 안전하게 묶어 관리한다.
// [study] Entity, DTO, Service에서 이 Enum을 사용하면 오타를 줄이고 조건 분기를 읽기 쉽게 만들 수 있다.


public enum DiscountType {
	// AMOUNT:
	// 정액 할인이다.
	// 예를 들어 100000원 결제에서 discount=5000이면 5000원을 바로 빼는 방식이다.
	// 운영자가 "무조건 3000원 할인" 같은 쿠폰을 만들 때 이 값을 쓴다고 생각하면 쉽다.
	AMOUNT {
		@Override
		public Long calculate(Long price, Long discount) {
			return price - discount;
		}
	},
	// PERCENT:
	// 정률 할인이다.
	// 예를 들어 100000원 결제에서 discount=10이면 10%를 계산해서 빼는 방식이다.
	// 이런 enum별 메서드 구현은 "조건문을 여기저기 흩뿌리지 않고, 타입이 스스로 계산하게 한다"는 장점이 있다.
	PERCENT {
		@Override
		public Long calculate(Long price, Long discount) {
			return price - (price * discount / 100);
		}
	};

	// calculate(price, discount):
	// 입력값
	// - price: 원래 가격
	// - discount: 할인값(정액이면 금액, 정률이면 퍼센트)
	// 반환값
	// - 할인 적용 후 가격
	//
	// 왜 이렇게 만들었나:
	// Service에서 if (정액) / else if (정률) 로 계속 분기하는 대신,
	// enum이 자기 계산법을 직접 가지게 만들면 코드가 조금 더 응집력 있게 모인다.
	public abstract Long calculate(Long price, Long discount);
}
