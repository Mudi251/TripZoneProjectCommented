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

import com.kh.trip.domain.Coupon;
import com.kh.trip.domain.Event;
import com.kh.trip.domain.EventCoupon;
import com.kh.trip.domain.User;
import com.kh.trip.domain.enums.EventStatus;
import com.kh.trip.dto.EventDTO;
import com.kh.trip.dto.PageRequestDTO;
import com.kh.trip.dto.PageResponseDTO;
import com.kh.trip.repository.CouponRepository;
import com.kh.trip.repository.EventCouponRepository;
import com.kh.trip.repository.EventRepository;
import com.kh.trip.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class EventServiceImpl implements EventService {
	// EventServiceImpl:
	// 이벤트 등록/조회/수정/숨김 처리와, 이벤트-쿠폰 연결까지 담당한다.
	// 즉 이벤트 본문만 보는 서비스가 아니라 프로모션 연결 구조까지 같이 다루는 서비스라고 보면 된다.
	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final EventCouponRepository eventCouponRepository;
	private final CouponRepository couponRepository;

	// list
	@Override
	public PageResponseDTO<EventDTO> findAll(PageRequestDTO pageRequestDTO) {
		// 숨김(HIDDEN) 상태를 제외한 이벤트 목록을 페이지 형태로 조회한다.
		// 이벤트도 게시글처럼 보이지만, 실무에선 "노출 중인지/숨김인지" 같은 상태 관리가 꼭 따라온다.
		// 운영자가 테스트 중인 이벤트까지 사용자에게 보이기 시작하면 바로 혼선이 생길 수 있기 때문이다.

		Pageable pageable = PageRequest.of(pageRequestDTO.getPage() - 1, pageRequestDTO.getSize(),
				Sort.by("eventNo").descending());

		Page<Event> result = eventRepository.findAll(pageable, EventStatus.HIDDEN);

		List<EventDTO> dtoList = result.getContent().stream().map(event -> {
			return EventDTO.builder().eventNo(event.getEventNo()).title(event.getTitle()).content(event.getContent())
					.thumbnailUrl(event.getThumbnailUrl()).startDate(event.getStartDate()).endDate(event.getEndDate())
					.viewCount(event.getViewCount()).status(event.getStatus()).build();
		}).collect(Collectors.toList());
		// 여기서도 다시 확인해 보면,
		// 이벤트 엔티티를 그대로 내보내는 게 아니라 화면 목록에 필요한 필드만 DTO로 담는 구조다.
		// 결국 DTO는 "화면 목적에 맞는 포장"이라는 설명이 여기서도 반복된다.

		Long totalCount = result.getTotalElements();

		return PageResponseDTO.<EventDTO>withAll().dtoList(dtoList) // 위에서 만든 dtoList를 담아줍니다
				.totalCount(totalCount).pageRequestDTO(pageRequestDTO).build();
	}

	// findById
	@Override
	public EventDTO findById(Long eno) {
		log.info(".....................");
		// 상세 조회에서 viewCount를 증가시키는 것도 서비스가 맡고 있다.
		// 이런 "조회 + 부가 상태 변경"은 실무에서도 꽤 자주 나오는 패턴이다.
		java.util.Optional<Event> result = eventRepository.findById(eno);
		Event event = result.orElseThrow();
		Long viewCount = event.getViewCount() + 1L;
		event.changeViewCount(viewCount);
		eventRepository.save(event);
		List<Coupon> coupons = eventCouponRepository.findCouponsByEventNo(eno);
		// 이벤트에 연결된 쿠폰 이름까지 꺼내서 DTO에 담는다.
		// 이 부분이 DTO가 단순 Entity 복사본이 아니라는 좋은 예시다.
		List<String> couponNames = coupons.stream().map(coupon -> coupon.getCouponName()).collect(Collectors.toList());
		// 이벤트 상세를 볼 때 쿠폰 이름까지 함께 넣는 이유는,
		// 운영자나 화면 입장에서 "이 이벤트가 어떤 혜택과 연결돼 있나"를 한 번에 보게 하려는 것이다.
		return EventDTO.builder().eventNo(event.getEventNo()).title(event.getTitle()).content(event.getContent())
				.thumbnailUrl(event.getThumbnailUrl()).startDate(event.getStartDate()).endDate(event.getEndDate())
				.adminUser(event.getAdminUser().getUserNo()).couponNames(couponNames).status(event.getStatus())
				.viewCount(event.getViewCount()).build();
	}

	// save
	@Override
	public Long save(EventDTO eventDTO) {
		log.info(".........");
		// 이벤트 등록 흐름:
		// 1. 관리자 사용자 확인
		// 2. Event 저장
		// 3. 연결할 쿠폰이 있으면 EventCoupon 중간 엔티티도 생성
		User user = userRepository.findById(eventDTO.getAdminUser())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 관리자 번호입니다."));
		// eventDTO에는 adminUser 번호만 들어오지만,
		// 실제 Event 엔티티는 User 객체와 연결돼야 하므로 여기서 다시 조회해서 붙인다.

		Event event = Event.builder().title(eventDTO.getTitle()).content(eventDTO.getContent())
				.thumbnailUrl(eventDTO.getThumbnailUrl()).startDate(eventDTO.getStartDate())
				.endDate(eventDTO.getEndDate()).viewCount(0L).adminUser(user).status(EventStatus.DRAFT).build();
		// 같은 제목 이벤트 중복 검사
		boolean isExist = eventRepository.existsByTitle(eventDTO.getTitle());

		if (isExist) {
			throw new IllegalStateException("이미 동일한 제목의 이벤트가 존재합니다.");
		}
		// 제목 중복을 왜 막느냐고 생각할 수 있는데,
		// 운영 화면이나 검색 결과에서 동일 제목 이벤트가 여러 개 있으면 관리자가 꽤 헷갈리기 쉽다.
		Event savedEvent = eventRepository.save(event);
		List<Long> coupons = eventDTO.getCoupons();
		if (coupons != null && !coupons.isEmpty()) {
			// coupon 번호 목록을 실제 Coupon 엔티티와 연결한 뒤
			// EventCoupon 중간 엔티티로 저장한다.
			List<EventCoupon> eventCouponList = coupons.stream().map(cno -> {
				Coupon coupon = couponRepository.findById(cno).orElseThrow();
				return EventCoupon.builder().event(savedEvent).coupon(coupon).build();
			}).collect(Collectors.toList());
			eventCouponRepository.saveAll(eventCouponList);
		}
		return savedEvent.getEventNo();
	}

	// update
	@Override
	public void update(EventDTO eventDTO) {
		Optional<Event> result = eventRepository.findById(eventDTO.getEventNo());
		Event event = result.orElseThrow(() -> new RuntimeException("해당 ID 없음: " + eventDTO.getEventNo()));

		event.changeTitle(eventDTO.getTitle());
		event.changeContent(eventDTO.getContent());
		event.changeStartDate(eventDTO.getStartDate());
		event.changeEndDate(eventDTO.getEndDate());
		event.changeThumbnailUrl(eventDTO.getThumbnailUrl());
		log.info("DB 조회 시도 ID: " + eventDTO.getEventNo());
		eventRepository.findAll().forEach(e -> log.info("DB에 있는 ID: " + e.getEventNo()));
		eventRepository.save(event);
		// 이벤트 본문 수정은 쉬워 보여도,
		// 시작일/종료일/썸네일 같은 값이 실제 사용자 노출과 바로 연결돼 있어서 운영 영향도가 은근히 크다.
	}

	// delete
	@Override
	public void delete(Long eno) {
		// 실제 delete 쿼리 대신 HIDDEN 상태로 바꾸는 논리 삭제다.
		Optional<Event> result = eventRepository.findById(eno);
		Event event = result.orElseThrow(() -> new RuntimeException("해당 ID 없음: " + eno));
		event.changeStatus(EventStatus.HIDDEN);
		eventRepository.save(event);
		// 이벤트는 이력과 통계가 남는 경우가 많아서,
		// 실무에서도 완전 삭제보다 숨김 상태 전환으로 가는 편이 더 안전한 경우가 많다.
	}

}
