package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.Lodging;
import com.kh.trip.domain.Room;
import com.kh.trip.domain.RoomImage;
import com.kh.trip.domain.enums.RoomStatus;
import com.kh.trip.dto.RoomDTO;
import com.kh.trip.repository.LodgingRepository;
import com.kh.trip.repository.RoomImageRepository;
import com.kh.trip.repository.RoomRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

	// RoomServiceImpl:
	// 객실은 숙소 상세 화면에선 그냥 "방 목록"처럼 보이지만,
	// 실제 서비스에서는 가격, 수용 인원, 재고(roomCount), 이미지, 상태까지 같이 관리된다.
	// 그래서 이 서비스는 방 하나 저장하는 수준보다 조금 더 입체적으로 읽는 게 좋다.
	private final RoomRepository roomRepository;
	private final RoomImageRepository roomImageRepository;
	private final LodgingRepository lodgingRepository;

	@Override
	@Transactional
	public RoomDTO createRoom(RoomDTO roomDTO) {
		// createRoom():
		// 판매자/관리자가 새 객실을 등록할 때 타는 흐름이다.
		// lodgingNo 숫자만 들어와도 실제로는 Lodging 엔티티를 다시 조회해서 연결해야 한다.
		Lodging lodging = lodgingRepository.findById(roomDTO.getLodgingNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 숙소입니다. lodgingNo=" + roomDTO.getLodgingNo()));
		// roomDTO에는 lodgingNo 숫자만 있지만,
		// 실제 저장용 Room 엔티티는 Lodging 객체를 들고 있어야 하므로
		// 여기서 한 번 실제 엔티티로 바꾸는 과정이 필요하다.

		Room room = Room.builder()
				.lodging(lodging)
				.roomName(roomDTO.getRoomName())
				.roomType(roomDTO.getRoomType())
				.roomDescription(roomDTO.getRoomDescription())
				.maxGuestCount(roomDTO.getMaxGuestCount())
				.pricePerNight(roomDTO.getPricePerNight())
				.roomCount(roomDTO.getRoomCount())
				.status(roomDTO.getStatus() != null ? roomDTO.getStatus() : RoomStatus.AVAILABLE)
				.build();

		Room savedRoom = roomRepository.save(room);
		// save 후에 roomNo 같은 식별자가 채워지기 때문에,
		// 이미지 저장은 보통 savedRoom 기준으로 이어 가는 편이 자연스럽다.

		// 객실 본문과 이미지는 다른 테이블에 저장된다.
		// 프론트는 배열 하나처럼 보내도, 백엔드는 RoomImage 행 여러 개로 나눠 저장한다.
		saveRoomImages(savedRoom, roomDTO.getImageUrls());

		List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(savedRoom.getRoomNo())
				.stream()
				.map(RoomImage::getImageUrl)
				.toList();

		return toRoomDTO(savedRoom, imageUrls);
	}

	@Override
	public List<RoomDTO> getRoomsByLodgingNo(Long lodgingNo) {
		// 숙소 1개에는 객실이 여러 개 있으니 목록으로 가져온다.
		// 여기서도 Room 엔티티 그대로 보내지 않고 RoomDTO로 포장하는 이유는,
		// 프론트가 이미지 URL 목록까지 같이 쓰기 좋게 만들기 위해서다.
		return roomRepository.findByLodging_LodgingNo(lodgingNo).stream().map(room -> {
			List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(room.getRoomNo()).stream()
					.map(RoomImage::getImageUrl)
					.toList();

			return toRoomDTO(room, imageUrls);
		}).toList();
	}

	@Override
	public RoomDTO getRoomDetail(Long roomNo) {
		// 객실 상세:
		// 룸 하나만 조회해도 실제로는 이미지와 숙소 연결 정보까지 함께 보는 경우가 많다.
		Room room = roomRepository.findById(roomNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 객실입니다. roomNo=" + roomNo));

		List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(roomNo).stream()
				.map(RoomImage::getImageUrl)
				.toList();

		return toRoomDTO(room, imageUrls);
	}

	@Override
	@Transactional
	public RoomDTO updateRoom(Long roomNo, RoomDTO roomDTO) {
		// updateRoom():
		// 여기서 자주 하는 실수는 들어온 값 전체를 덮어써서 null로 기존 값을 날리는 것이다.
		// 그래서 값이 들어온 항목만 골라 바꾸는 패턴을 잘 읽어두는 게 좋다.
		Room room = roomRepository.findById(roomNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 객실입니다. roomNo=" + roomNo));

		if (roomDTO.getLodgingNo() != null) {
			Lodging lodging = lodgingRepository.findById(roomDTO.getLodgingNo())
					.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 숙소입니다. lodgingNo=" + roomDTO.getLodgingNo()));
			room.changeLodging(lodging);
		}
		// 이런 "null이 아닌 값만 수정" 패턴은 부분 수정(update)에서 정말 자주 나온다.
		// 초보자 때는 그냥 새 객체로 덮어쓰고 싶어지는데,
		// 그 방식은 입력 안 들어온 값을 실수로 null 처리해 버리기 쉽다.

		if (roomDTO.getRoomName() != null) {
			room.changeRoomName(roomDTO.getRoomName());
		}
		if (roomDTO.getRoomType() != null) {
			room.changeRoomType(roomDTO.getRoomType());
		}
		if (roomDTO.getRoomDescription() != null) {
			room.changeRoomDescription(roomDTO.getRoomDescription());
		}
		if (roomDTO.getMaxGuestCount() != null) {
			room.changeMaxGuestCount(roomDTO.getMaxGuestCount());
		}
		if (roomDTO.getPricePerNight() != null) {
			room.changePricePerNight(roomDTO.getPricePerNight());
		}
		if (roomDTO.getRoomCount() != null) {
			room.changeRoomCount(roomDTO.getRoomCount());
		}
		if (roomDTO.getStatus() != null) {
			room.changeStatus(roomDTO.getStatus());
		}

		// 이미지 수정은 "전부 갈아끼우기" 방식.
		// 단순하지만, 실제 파일 저장소를 함께 쓴다면 파일 정리까지 같이 생각해야 한다.
		roomImageRepository.deleteByRoom_RoomNo(roomNo);
		saveRoomImages(room, roomDTO.getImageUrls());
		// 이미지 수정은 이해하기 쉬운 흐름이 우선이다.
		// 다만 나중에 실제 파일 저장소까지 쓴다면 DB 삭제뿐 아니라 파일 삭제도 꼭 같이 보는 습관이 중요하다.

		List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(roomNo).stream()
				.map(RoomImage::getImageUrl)
				.toList();

		return toRoomDTO(room, imageUrls);
	}

	@Override
	@Transactional
	public void deleteRoom(Long roomNo) {
		// deleteRoom():
		// 연관 이미지부터 먼저 지우고 방을 지운다.
		// 이런 순서를 몸에 익혀두면 나중에 연관 삭제 문제를 훨씬 덜 헤맨다.
		Room room = roomRepository.findById(roomNo)
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 객실입니다. roomNo=" + roomNo));

		roomImageRepository.deleteByRoom_RoomNo(roomNo);
		roomRepository.delete(room);
	}

	@Override
	public List<RoomDTO> getAllRooms() {
		// 관리자/판매자 관리 화면 성격의 전체 목록 조회라고 이해하면 쉽다.
		return roomRepository.findAllByOrderByRoomNoAsc().stream().map(room -> {
			List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(room.getRoomNo()).stream()
					.map(RoomImage::getImageUrl)
					.toList();

			return toRoomDTO(room, imageUrls);
		}).toList();
	}

	@Override
	public List<RoomDTO> getRoomsByStatus(RoomStatus status) {
		// 상태별 조회:
		// AVAILABLE, SOLD_OUT 같은 상태로 필터링하고 싶을 때 쓰인다.
		return roomRepository.findByStatusOrderByRoomNoAsc(status).stream().map(room -> {
			List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(room.getRoomNo()).stream()
					.map(RoomImage::getImageUrl)
					.toList();

			return toRoomDTO(room, imageUrls);
		}).toList();
	}

	@Override
	public List<RoomDTO> searchRoomsByName(String keyword) {
		// 객실명 검색:
		// 관리 화면에서 자주 쓰는 흐름이다.
		return roomRepository.findByRoomNameContainingOrderByRoomNoAsc(keyword).stream().map(room -> {
			List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(room.getRoomNo()).stream()
					.map(RoomImage::getImageUrl)
					.toList();

			return toRoomDTO(room, imageUrls);
		}).toList();
	}

	@Override
	public List<RoomDTO> getRoomsByLodgingNoAndStatus(Long lodgingNo, RoomStatus status) {
		// Room 엔티티는 Lodging 객체를 들고 있으니,
		// Repository 메서드도 lodgingNo 컬럼을 직접 보는 감각보다
		// "연관된 Lodging의 lodgingNo"를 타고 간다고 이해하면 편하다.
		return roomRepository.findByLodging_LodgingNoAndStatusOrderByRoomNoAsc(lodgingNo, status).stream().map(room -> {
			List<String> imageUrls = roomImageRepository.findByRoom_RoomNoOrderBySortOrderAsc(room.getRoomNo()).stream()
					.map(RoomImage::getImageUrl)
					.toList();

			return toRoomDTO(room, imageUrls);
		}).toList();
	}

	private void saveRoomImages(Room room, List<String> imageUrls) {
		// saveRoomImages():
		// 이미지 URL 문자열 목록을 RoomImage 엔티티 여러 개로 쪼개 저장한다.
		if (imageUrls == null || imageUrls.isEmpty()) {
			return;
		}

		IntStream.range(0, imageUrls.size())
				.mapToObj(index -> RoomImage.builder()
						.room(room)
						.imageUrl(imageUrls.get(index))
						.sortOrder(index + 1)
						.build())
				.forEach(roomImageRepository::save);
		// IntStream.range(...)는 0부터 이미지 개수 전까지 숫자를 만드는 자바 스트림 문법이다.
		// 여기서는 sortOrder를 자연스럽게 붙이기 위해 index가 필요해서 이런 방식을 쓴다.
	}

	private RoomDTO toRoomDTO(Room room, List<String> imageUrls) {
		// toRoomDTO():
		// Room 엔티티 + 이미지 목록을 화면 친화적인 DTO로 포장한다.
		return RoomDTO.builder()
				.roomNo(room.getRoomNo())
				.lodgingNo(room.getLodging().getLodgingNo())
				.roomName(room.getRoomName())
				.roomType(room.getRoomType())
				.roomDescription(room.getRoomDescription())
				.maxGuestCount(room.getMaxGuestCount())
				.pricePerNight(room.getPricePerNight())
				.roomCount(room.getRoomCount())
				.status(room.getStatus())
				.imageUrls(imageUrls)
				.build();
	}
}
