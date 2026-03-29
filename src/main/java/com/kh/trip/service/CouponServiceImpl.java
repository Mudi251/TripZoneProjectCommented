package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.Coupon;
import com.kh.trip.domain.User;
import com.kh.trip.domain.enums.CouponStatus;
import com.kh.trip.dto.CouponDTO;
import com.kh.trip.repository.CouponRepository;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CouponServiceImpl implements CouponService {
	// CouponServiceImpl:
	// 쿠폰 정책 등록/조회/수정/삭제를 담당한다.
	// 여기서 삭제는 물리 삭제보다 상태값 변경(논리 삭제)에 더 가깝다는 점도 같이 보면 좋다.
	// 쿠폰은 얼핏 보면 관리자 CRUD처럼 보이는데,
	// 실제론 결제 할인, 사용자 발급, 만료 정책, 운영 화면 필터와 연결된다.
	// 그래서 이런 정책 데이터는 "그냥 값 바꾸면 끝"이라고 보면 나중에 꼭 꼬인다.
	private final CouponRepository repository;
	private final UserRepository userRepository;

	@Override
	public Long save(CouponDTO couponDTO) {
		// DTO -> Entity 변환 후 저장
		// 쿠폰 발급 주체(adminUser)도 실제 User 엔티티로 확인해서 연결한다.
		// 여기서 관리자 User를 다시 읽는 이유:
		// 프론트가 userNo 숫자만 보내더라도, 서버는 그 번호가 진짜 존재하는 관리자인지
		// 다시 확인해야 믿을 수 있기 때문이다.
		Coupon coupon = dtoToEntity(couponDTO);
		return repository.save(coupon).getCouponNo();
	}

	@Override
	public List<CouponDTO> findAll() {
		List<Coupon> result = repository.findAll();
		// findAll()은 쉬워 보여도,
		// 쿠폰처럼 상태/기간이 있는 데이터는 나중에 조건 필터가 점점 붙기 쉬운 영역이다.
		// 처음엔 전체 목록에서 시작하지만, 운영 화면이 커지면 활성/만료/삭제 상태를 나눠 보게 되는 경우가 많다.
		return entityToDTO(result);
	}

	@Override
	public void update(CouponDTO couponDTO) {
		// 수정은 "기존 엔티티를 읽어 change 메서드로 값 반영" 패턴이다.
		// 초보자는 새 엔티티를 통째로 덮어쓰고 싶어질 수 있는데,
		// 이렇게 기존 엔티티를 수정하는 방식이 JPA 흐름을 읽는 데 더 도움이 된다.
		Optional<Coupon> result = repository.findById(couponDTO.getCouponNo());
		Coupon coupon = result.orElseThrow();
		coupon.changeCouponName(couponDTO.getCouponName());
		coupon.changeDiscountType(couponDTO.getDiscountType());
		coupon.changeDiscountValue(couponDTO.getDiscountValue());
		coupon.changeStartDate(couponDTO.getStartDate());
		coupon.changeEndDate(couponDTO.getEndDate());
		repository.save(coupon);
		// 여기서 "시작일/종료일 수정"은 단순 날짜 수정처럼 보여도,
		// 실제론 사용자 쿠폰 발급 정책과 연결될 수 있어서 운영상 영향이 꽤 클 수 있다.
		// 그래서 정책 데이터 수정은 가볍게 보면 안 된다는 감각도 같이 챙겨두면 좋다.
		// 예를 들어 종료일을 잘못 줄여버리면
		// 사용자는 갑자기 쿠폰이 만료됐다고 느낄 수 있고,
		// 운영팀은 "어제까지 되던 게 왜 안 되냐"는 문의를 받게 된다.
	}

	@Override
	public void delete(Long couponNo) {
		// 실제 delete 쿼리를 날리는 게 아니라 상태를 DELETE로 바꾼다.
		// 쿠폰도 사용자 발급 기록, 결제 이력과 얽힐 수 있어서 이런 논리 삭제가 더 안전한 경우가 많다.
		// 이런 패턴은 실무에서 정말 자주 본다.
		// 왜냐하면 정책 데이터는 과거 이력과 연결되는 경우가 많아서,
		// DB에서 완전히 지워버리면 나중에 추적이 어려워지기 때문이다.
		Optional<Coupon> result = repository.findById(couponNo);
		Coupon coupon = result.orElseThrow();
		coupon.changeStatus(CouponStatus.DELETE);
		repository.save(coupon);
	}

	public Coupon dtoToEntity(CouponDTO couponDTO) {
		// startDate가 미래면 ACTIVE가 아니라 INACTIVE로 시작하게 하는 규칙을 여기서 넣는다.
		// 이런 "업무 규칙"이 들어가는 지점이 바로 service 계층이다.
		User user = userRepository.findById(couponDTO.getAdminUser())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 관리자 번호입니다."));

		CouponStatus status = CouponStatus.ACTIVE;

		if (couponDTO.getStartDate().isAfter(LocalDateTime.now()))
			status = CouponStatus.INACTIVE;
		// 이런 규칙을 컨트롤러에 두지 않고 서비스에 두는 이유:
		// 쿠폰 등록 화면이 하나가 아닐 수도 있고,
		// 나중에 배치나 관리자 기능에서 같은 규칙을 재사용할 수도 있기 때문이다.
		// 쉽게 말하면 "어디서 쿠폰을 만들든 이 규칙은 똑같이 적용돼야 한다"는 뜻이다.

		return Coupon.builder().user(user).couponName(couponDTO.getCouponName())
				.discountType(couponDTO.getDiscountType()).discountValue(couponDTO.getDiscountValue())
				.startDate(couponDTO.getStartDate()).endDate(couponDTO.getEndDate()).status(status).build();
	}

	public List<CouponDTO> entityToDTO(List<Coupon> result) {
		// Entity 목록을 프론트 응답용 DTO 목록으로 바꾸는 단계다.
		// map(...)을 보면 "한 건씩 변환해서 새 리스트를 만든다"는 감각을 익힐 수 있다.
		// stream():
		// 자바 컬렉션(List 등)을 한 건씩 흘려 보내면서 가공할 수 있게 도와주는 기능이다.
		// map(...):
		// "Coupon 한 건을 CouponDTO 한 건으로 바꿔라"라는 뜻이다.
		// collect(Collectors.toList()):
		// 그렇게 바뀐 결과를 다시 List로 모아 달라는 뜻이다.
		// 초보자 때는 stream 문법이 낯설 수 있는데,
		// "반복문을 조금 더 선언적으로 쓴다" 정도로 받아들이면 훨씬 편하다.
		return result.stream()
				.map(coupon -> CouponDTO.builder().couponNo(coupon.getCouponNo()).couponName(coupon.getCouponName())
						.adminUser(coupon.getUser().getUserNo()).discountType(coupon.getDiscountType())
						.discountValue(coupon.getDiscountValue()).startDate(coupon.getStartDate())
						.endDate(coupon.getEndDate()).status(coupon.getStatus()).build())
				.collect(Collectors.toList());
	}

}
