package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;

import com.kh.trip.domain.enums.MemberGradeName;
import com.kh.trip.dto.MemberGradeDTO;

public interface MemberGradeService {
	// MemberGradeService:
	// 회원 등급 정책 관리 기능의 계약서다.
	//
	// 이런 인터페이스가 왜 필요하냐면,
	// 컨트롤러는 "무슨 기능을 쓸 수 있는지"만 알고,
	// 그 기능을 실제로 어떻게 구현했는지는 구현체(ServiceImpl)에 맡기고 싶기 때문이다.
	// 초보 때는 인터페이스가 괜히 한 겹 더 있는 것처럼 보여도,
	// 프로젝트가 커질수록 이런 분리가 꽤 도움이 된다.
	// 특히 이런 정책 서비스는 나중에 운영 규칙이 바뀌거나,
	// 등급 산정 방식이 달라질 때 구현을 바꾸기 쉬워진다는 장점이 있다.

	MemberGradeName save(MemberGradeDTO memberGradeDTO);
	// save(...):
	// 입력값은 화면에서 받은 등급 정책 DTO다.
	// 반환값은 저장된 등급의 이름(enum)이다.
	// "새 정책이 잘 만들어졌다"는 핵심 식별값을 돌려준다고 이해하면 된다.

	List<MemberGradeDTO> findAll();
	// findAll():
	// 전체 등급 정책 목록을 돌려준다.
	// 운영 화면에서 등급표를 그릴 때 자주 쓰인다.
	// 초보자 때는 "왜 이런 것도 서비스가 있지?" 싶을 수 있는데,
	// 운영 화면이 커질수록 조회 규칙, 정렬, 필터가 붙을 수 있어서 서비스 계층을 두는 편이 안전하다.

	MemberGradeDTO findById(MemberGradeName gradeName);
	// findById(...):
	// 특정 등급 이름을 키로 상세 정책을 가져온다.
	// 숫자 id 대신 enum 이름 자체가 식별자 역할을 하는 예제다.

	void delete(MemberGradeName gradeName);
	// delete(...):
	// 이름은 delete지만 실제 구현은 비활성화에 가까울 수 있다.
	// 이런 메서드는 구현체도 꼭 같이 봐야 오해가 덜 생긴다.

	void update(MemberGradeDTO memberGradeDTO);
	// update(...):
	// 등급 정책 수정.
	// 단순 문구 수정이 아니라 승급 기준과 혜택이 바뀔 수 있으니 영향도가 꽤 크다.
}
