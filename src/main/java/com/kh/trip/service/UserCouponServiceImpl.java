package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.Coupon;
import com.kh.trip.domain.User;
import com.kh.trip.domain.UserCoupon;
import com.kh.trip.dto.CouponDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.UserCouponDTO;
import com.kh.trip.repository.CouponRepository;
import com.kh.trip.repository.UserCouponRepository;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class UserCouponServiceImpl implements UserCouponService {

	// UserCouponServiceImpl:
	// 쿠폰 원본 정책(Coupon)과 실제 사용자 보유 쿠폰(UserCoupon)을 이어 주는 서비스다.
	// 쿠폰 시스템은 처음 보면 단순해 보여도,
	// "발급 가능 기간인지", "이미 받은 쿠폰인지", "지금 상태가 usable한지" 같은 검증이 꽤 중요하다.
	private final UserCouponRepository repository;
	private final UserRepository userRepository;
	private final CouponRepository couponRepository;

	@Override
	public Long save(UserCouponDTO userCouponDTO) {
		// save():
		// 사용자에게 쿠폰을 발급하는 흐름이다.
		// 겉으로는 "쿠폰 하나 저장"처럼 보여도,
		// 실제로는 사용자 존재 여부, 쿠폰 존재 여부, 발급 가능 기간, 중복 발급 여부까지 같이 봐야 한다.
		// 초보자 때 여기 검증을 빼먹으면 나중에 같은 쿠폰을 여러 번 받거나,
		// 아직 시작도 안 한 이벤트 쿠폰이 발급되는 식으로 정책이 무너질 수 있다.
		UserCoupon userCoupon = dtoToEntity(userCouponDTO);

		// determineFinalStatus():
		// 현재 날짜, 사용 여부 등을 보고 최종 상태를 계산하는 도메인 메서드다.
		// 실무에서는 상태를 그냥 믿지 않고 다시 계산하는 습관이 꽤 중요하다.
		if (userCoupon.getStatus() == null) {
			userCoupon.determineFinalStatus();
		}

		// repository.save(...)는 저장된 엔티티를 다시 반환한다.
		// 여기서는 그중 userCouponNo만 꺼내서 "발급이 잘 됐다"는 결과 신호로 쓴다.
		return repository.save(userCoupon).getUserCouponNo();
	}

	@Override
	public PageResponseDTO<UserCouponDTO> findAll(Long userNo, PageRequestDTO pageRequestDTO) {
		// 사용자가 가진 쿠폰 목록을 페이지로 조회한다.
		// PageRequest.of(...)는 스프링 데이터가 제공하는 정적 메서드다.
		// 입력값으로 page, size, sort를 받아 "몇 페이지를 어떤 정렬로 읽을지"라는 요청 객체(Pageable)를 만든다.
		// 여기서 page - 1을 하는 이유는 화면 번호는 보통 1부터 보이는데,
		// 내부 PageRequest는 0부터 세기 때문이다. 이거 초보 때 진짜 자주 헷갈린다.
		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("userCouponNo").descending());

		Page<UserCoupon> result = repository.findByUser(userNo, pageable);
		List<UserCouponDTO> dtoList = entityToDTO(result);
		Long totalCount = result.getTotalElements();

		return PageResponseDTO.<UserCouponDTO>withAll()
				.dtoList(dtoList)
				.pageRequestDTO(pageRequestDTO)
				.totalCount(totalCount)
				.build();
	}

	public UserCoupon dtoToEntity(UserCouponDTO userCouponDTO) {
		// dtoToEntity():
		// DTO 안에는 userNo, couponNo 같은 숫자만 들어 있으니
		// 실제 저장 전에 User, Coupon 엔티티를 다시 조회해서 관계를 완성해야 한다.
		// 이런 흐름을 잘 기억해 두면 좋다.
		// DTO는 화면과 API 입구에서 쓰는 가벼운 상자고,
		// Entity는 DB 관계를 가진 진짜 저장용 구조라서 결국 한 번 다시 조립해야 하는 경우가 많다.
		User user = userRepository.findById(userCouponDTO.getUserNo())
				.orElseThrow(() -> new IllegalAccessError("존재하지 않는 사용자 번호입니다."));

		Coupon coupon = couponRepository.findById(userCouponDTO.getCouponNo())
				.orElseThrow(() -> new IllegalAccessError("존재하지 않는 쿠폰 번호입니다."));

		// 쿠폰 발급 시작일 전이면 아직 받을 수 없다.
		if (coupon.getStartDate().isAfter(LocalDateTime.now())) {
			throw new IllegalStateException("아직 발급 기간이 아닌 쿠폰입니다. 발급 시작일: " + coupon.getStartDate());
		}

		// existenceCheck(...):
		// 이미 같은 사용자가 같은 쿠폰을 갖고 있는지 확인한다.
		// 이런 중복 체크가 없으면 "클릭 여러 번 했더니 같은 쿠폰이 두 장 생김" 같은 사고가 난다.
		// 운영 입장에선 나중에 정산이 꼬이고, 사용자 입장에선 혜택이 이상하게 보일 수 있다.
		boolean checkUserCoupon = repository.existenceCheck(userCouponDTO.getUserNo(), userCouponDTO.getCouponNo());

		if (checkUserCoupon) {
			throw new IllegalStateException("이미 보유하고 계신 쿠폰번호입니다.");
		}

		return UserCoupon.builder()
				.user(user)
				.coupon(coupon)
				.issuedAt(userCouponDTO.getIssuedAt())
				.usedAt(userCouponDTO.getUsedAt())
				.status(userCouponDTO.getStatus())
				.build();
	}

	public List<UserCouponDTO> entityToDTO(Page<UserCoupon> result) {
		// entityToDTO():
		// UserCoupon 엔티티를 프론트 응답용 DTO로 바꾸면서
		// 쿠폰 원본 정책 정보도 CouponDTO로 함께 묶어 준다.
		// 이런 중첩 DTO 구조는 처음엔 조금 번거로워 보이는데,
		// 화면 입장에선 "내가 가진 쿠폰 한 장"을 보여줄 때
		// 사용자 발급 정보와 원본 쿠폰 정책을 한 번에 보는 게 훨씬 편하다.
		return result.getContent().stream().map(userCoupon -> {
			CouponDTO couponDTO = CouponDTO.builder()
					.couponName(userCoupon.getCoupon().getCouponName())
					.discountType(userCoupon.getCoupon().getDiscountType())
					.discountValue(userCoupon.getCoupon().getDiscountValue())
					.startDate(userCoupon.getCoupon().getStartDate())
					.endDate(userCoupon.getCoupon().getEndDate())
					.status(userCoupon.getCoupon().getStatus())
					.build();

			return UserCouponDTO.builder()
					.userCouponNo(userCoupon.getUserCouponNo())
					.userNo(userCoupon.getUser().getUserNo())
					.couponDTO(couponDTO)
					.issuedAt(userCoupon.getIssuedAt())
					.usedAt(userCoupon.getUsedAt())
					.status(userCoupon.determineFinalStatus())
					.build();
		}).collect(Collectors.toList());
	}
}
