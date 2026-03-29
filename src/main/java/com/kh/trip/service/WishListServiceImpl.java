package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.Lodging;
import com.kh.trip.domain.User;
import com.kh.trip.domain.WishList;
import com.kh.trip.dto.LodgingDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.dto.WishListDTO;
import com.kh.trip.repository.LodgingRepository;
import com.kh.trip.repository.UserRepository;
import com.kh.trip.repository.WishListRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
@Transactional
public class WishListServiceImpl implements WishListService {

	// WishListServiceImpl:
	// 사용자의 찜 목록을 조회하고, 찜을 추가/취소(toggle)하는 서비스다.
	// 위시리스트는 단순 연결 테이블처럼 보이지만,
	// 프론트에선 숙소 카드처럼 보여야 해서 Lodging 정보까지 같이 조립하는 경우가 많다.
	private final WishListRepository wishListRepository;
	private final UserRepository userRepository;
	private final LodgingRepository lodgingRepository;
	// 위시리스트 기능은 겉보기에 작아 보여도,
	// 실제 서비스에선 "관심 데이터"로 쓰이기 때문에 꽤 중요하다.
	// 사용자가 어떤 숙소를 찜했는지는 추천, 마케팅, 재방문 유도에도 연결될 수 있다.

	@Override
	public PageResponseDTO<WishListDTO> findAll(Long userNo, PageRequestDTO pageRequestDTO) {
		// findAll():
		// 사용자의 찜 목록을 페이지 단위로 가져온다.
		// 여기서 핵심은 WishList 엔티티만 보내지 않고,
		// 화면 카드에 필요한 LodgingDTO를 같이 만들어 준다는 점이다.
		// 이게 바로 DTO를 따로 두는 대표 이유다.
		// DB 구조는 WishList와 Lodging이 나뉘어 있지만,
		// 프론트 화면은 "찜한 숙소 카드 목록"이라는 하나의 결과를 원한다.
		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("wishListNo").descending());

		Page<WishList> result = wishListRepository.findByUserId(userNo, pageable);

		List<WishListDTO> dtoList = result.getContent().stream().map(wishList -> {
			// 위시리스트 엔티티에는 숙소 번호 연결만 있으니,
			// 카드에서 쓸 숙소명/주소는 Lodging을 다시 읽어와야 한다.
			// 처음엔 "이미 조인돼 있는데 왜 또 읽지?" 하고 헷갈릴 수 있다.
			// 그런데 지금 구조에선 WishList가 숙소 세부정보를 전부 갖고 있지 않으니,
			// 화면용으로 필요한 데이터를 다시 모아오는 과정이 필요하다.
			Optional<Lodging> resultLodging = lodgingRepository.findById(wishList.getLodging().getLodgingNo());
			Lodging lodging = resultLodging.orElseThrow();
			// orElseThrow():
			// Optional 안에 값이 있으면 그 값을 꺼내고,
			// 없으면 예외를 던지는 메서드다.
			// 즉 "숙소가 반드시 있어야 한다"는 뜻을 코드로 표현한 셈이다.

			LodgingDTO lodgingDTO = LodgingDTO.builder()
					.lodgingNo(lodging.getLodgingNo())
					.lodgingName(lodging.getLodgingName())
					.address(lodging.getAddress())
					.build();
			// 여기서는 Lodging 엔티티 전체를 다 넘기지 않고
			// 카드에 필요한 최소 정보만 LodgingDTO로 다시 담는다.
			// 이런 식으로 필요한 필드만 골라 주는 게 DTO의 대표 역할이다.

			return WishListDTO.builder()
					.wishListNo(wishList.getWishListNo())
					.userNo(wishList.getUser().getUserNo())
					.lodgingNo(wishList.getLodging().getLodgingNo())
					.lodgingDTO(lodgingDTO)
					.build();
		}).collect(Collectors.toList());

		long totalCount = result.getTotalElements();

		return PageResponseDTO.<WishListDTO>withAll()
				.dtoList(dtoList)
				.totalCount(totalCount)
				.pageRequestDTO(pageRequestDTO)
				.build();
	}

	@Override
	@Transactional
	public Long save(WishListDTO wishListDTO) {
		// save():
		// 이름은 save지만 실제 동작은 toggle이다.
		// 이미 찜한 상태면 취소하고, 안 한 상태면 새로 저장한다.
		// 이런 UX는 프론트 하트 버튼과 잘 맞는다.
		// 실무에서 이런 메서드는 이름만 보면 오해하기 쉽다.
		// 그래서 주석이나 메서드 설명으로 "실제로는 toggle"이라는 걸 남겨두는 게 도움이 된다.
		log.info("WishList Toggle Start..........");

		User user = userRepository.findById(wishListDTO.getUserNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자 입니다"));
		Lodging lodging = lodgingRepository.findById(wishListDTO.getLodgingNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 숙소 입니다"));

		// findByUserAndLodging(...):
		// "이 사용자가 이 숙소를 이미 찜했는가?"를 찾는다.
		// Optional은 있을 수도 있고 없을 수도 있는 값을 감싸는 상자라고 생각하면 편하다.
		Optional<WishList> found = wishListRepository.findByUserAndLodging(user, lodging);

		if (found.isPresent()) {
			// isPresent()는 Optional 안에 실제 값이 들어 있는지 묻는 메서드다.
			// 즉 "이미 찜이 있느냐?"를 묻는 거라고 보면 된다.
			wishListRepository.delete(found.get());
			log.info(">>>> 이미 찜한 상태라 삭제(취소) 처리함");
			return 0L; // 삭제되었음을 프론트에 알려 주는 신호
			// 반환값 0L:
			// 새로 생성된 찜 번호가 아니라 "취소됐다"는 신호로 쓰고 있다.
			// 이런 방식은 동작은 단순하지만, 팀에서 약속이 안 되어 있으면
			// 프론트가 의미를 못 알아먹을 수 있으니 문서화가 중요하다.
		}

		WishList wishList = WishList.builder()
				.user(user)
				.lodging(lodging)
				.build();

		WishList savedWishList = wishListRepository.save(wishList);
		log.info(">>>> 찜이 안 된 상태라 새롭게 저장함");
		return savedWishList.getWishListNo();
		// 저장된 위시리스트 번호를 돌려주는 이유:
		// 프론트가 새로 만들어진 찜 항목을 식별하거나,
		// 나중에 상세 동작과 연결할 수 있게 하기 위해서다.
	}

	@Override
	public void delete(Long wno) {
		// delete():
		// 위시리스트 번호로 직접 삭제한다.
		// 실무에서는 보통 "이 찜이 정말 내 것인가" 권한 체크도 함께 있는지 꼭 확인하는 습관이 좋다.
		// 이런 권한 체크를 빼먹으면 남의 찜을 지우는 식의 문제가 생길 수 있어서 은근히 중요하다.
		// 즉 deleteById(...) 한 줄이 짧다고 안심하면 안 되고,
		// "이 메서드가 어떤 전제 위에서 안전한가?"를 같이 생각하는 습관이 필요하다.
		wishListRepository.deleteById(wno);
	}
}
