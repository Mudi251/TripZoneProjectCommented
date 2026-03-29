package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.


import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.kh.trip.domain.HostProfile;
import com.kh.trip.domain.Lodging;
import com.kh.trip.domain.LodgingImage;
import com.kh.trip.domain.Room;
import com.kh.trip.domain.enums.LodgingStatus;
import com.kh.trip.domain.enums.RoomStatus;
import com.kh.trip.dto.LodgingDTO;
import com.kh.trip.dto.RoomDTO;
import com.kh.trip.repository.HostProfileRepository;
import com.kh.trip.repository.LodgingRepository;
import com.kh.trip.repository.RoomRepository;
import com.kh.trip.util.CustomFileUtil;

import lombok.RequiredArgsConstructor;

/**
 * LodgingService 인터페이스를 실제로 구현하는 클래스
 * 
 * @Service - 스프링이 이 클래스를 서비스 빈(Bean)으로 등록해준다.
 * 
 * @RequiredArgsConstructor - final 필드를 매개변수로 받는 생성자를 Lombok이 자동 생성해준다. - 즉, 생성자
 *                          주입 방식으로 LodgingRepository를 자동 주입받는다.
 * 
 * @Transactional - DB 작업을 하나의 트랜잭션 단위로 처리한다. - create / update / delete 같은 변경
 *                작업에서 특히 중요하다.
 */

@Service
@RequiredArgsConstructor
@Transactional
public class LodgingServiceImpl implements LodgingService {
	// LodgingServiceImpl:
	// 숙소 등록/조회/수정/삭제와 파일 업로드, 이미지 정리, 객실 연결까지 담당한다.
	// 이 서비스는 DB만 보는 게 아니라 파일 시스템까지 같이 엮인다는 점이 중요하다.
	// 초보자 때는 숙소 등록을 "테이블 한 줄 추가"처럼 보기 쉬운데,
	// 실제론 숙소 본체 + 이미지 + 객실 목록 + 호스트 연결까지 같이 움직일 수 있어서 생각보다 큰 기능이다.

	private final LodgingRepository lodgingRepository;
	private final RoomRepository roomRepository;
	private final HostProfileRepository hostProfileRepository;
	private final CustomFileUtil fileUtil;

	// 숙소 등록
	@Override
	public LodgingDTO createLodging(LodgingDTO lodgingDTO) {
		// createLodging:
		// 1. 업로드 파일 저장
		// 2. DTO -> Lodging 엔티티 변환
		// 3. 필수값 검증
		// 4. 숙소 저장
		// 5. 객실 목록 저장
		// 순서로 흐른다.
		// 이런 순서를 왜 적어두냐면,
		// 실무에서는 순서 하나만 어긋나도 "파일은 저장됐는데 DB는 실패" 같은 문제가 생길 수 있기 때문이다.

		// 컨트롤러에서 하던 파일 저장을 서비스에서 처리
		List<String> uploadFileNames = saveUploadedFiles(lodgingDTO.getFiles());
		lodgingDTO.setUploadFileNames(uploadFileNames);
		// saveUploadedFiles(...)는 MultipartFile 목록을 실제 서버 저장소에 저장하고,
		// 최종 저장된 파일명 목록을 돌려주는 메서드다.
		// 즉 프론트가 보낸 "파일"이 여기서 "파일명 문자열 목록"으로 바뀐다.

		Lodging lodging = toLodgingEntity(lodgingDTO);

		// null 체크
		if (lodging == null) {
			throw new IllegalArgumentException("숙소 정보가 없습니다.");
		}

		// 숙소명 필수 체크
		if (lodging.getLodgingName() == null || lodging.getLodgingName().isBlank()) {
			throw new IllegalArgumentException("숙소명은 필수입니다.");
		}

		// 숙소 유형 필수 체크
		if (lodging.getLodgingType() == null) {
			throw new IllegalArgumentException("숙소 유형은 필수입니다.");
		}

		// 주소 필수 체크
		if (lodging.getAddress() == null || lodging.getAddress().isBlank()) {
			throw new IllegalArgumentException("주소는 필수입니다.");
		}

		// 상태값이 없으면 ACTIVE로 기본 설정
		if (lodging.getStatus() == null) {
			lodging.changeStatus(LodgingStatus.ACTIVE);
		}

		// roomDTO가 없으면 빈 리스트 생성
		List<Room> roomList = lodgingDTO.getRooms() == null ? List.of()
				: lodgingDTO.getRooms().stream().map(this::toRoomEntity).collect(Collectors.toList());
		// LodgingDTO 안에 RoomDTO 목록이 같이 들어오는 구조라서,
		// 서비스가 그걸 실제 Room 엔티티 목록으로 바꿔 저장해 준다.
		// 즉 숙소 등록 하나 안에 "하위 객실 여러 개 등록"이 같이 들어올 수도 있다는 뜻이다.
		// 이런 구조는 화면이 편해지는 대신 백엔드 조립 책임이 더 커진다.

		// 숙소 먼저 저장해서 lodgingNo 생성
		Lodging savedLodging = lodgingRepository.save(lodging);

		if (!roomList.isEmpty()) {
			roomList.forEach(room -> room.changeLodging(savedLodging));
			roomRepository.saveAll(roomList);
		}
		// 숙소를 먼저 저장한 뒤 객실을 저장하는 이유는,
		// Room이 부모 Lodging을 참조해야 하기 때문이다.
		// 이런 저장 순서는 관계형 데이터 모델을 이해하는 데도 꽤 중요하다.

		return toLodgingDTO(savedLodging);
	}

	// 숙소 단건 조회
	@Override
	@Transactional(readOnly = true)
	public LodgingDTO getLodging(Long lodgingNo) {
		Lodging lodging = lodgingRepository.findById(lodgingNo)
				.orElseThrow(() -> new NoSuchElementException("해당 숙소를 찾을 수 없습니다. lodgingNo=" + lodgingNo));
		return toLodgingDTO(lodging);
	}

	// 숙소 전체 목록 조회
	@Override
	@Transactional(readOnly = true)
	public List<LodgingDTO> getAllLodgings() {
		List<Object[]> result = lodgingRepository.selectList();
		// List<Object[]>는 처음 보면 꽤 무섭다.
		// 하지만 여기서는 "숙소 본체 + 대표 이미지"를 한 줄에 같이 꺼냈기 때문에
		// 서로 다른 타입 두 개가 한 배열에 담겨 있다고 이해하면 된다.

		List<LodgingDTO> dtoList = result.stream().map(arr -> {
			Lodging lodging = (Lodging) arr[0];
			LodgingImage image = (LodgingImage) arr[1];

			LodgingDTO lodgingDTO = toLodgingDTO(lodging);

			String imageStr = image.getFileName();
			lodgingDTO.setUploadFileNames(List.of(imageStr));
			// 화면 목록에서는 대표 이미지 한 장만 있어도 충분한 경우가 많아서
			// 여기선 sortOrder=0 쪽 이미지를 대표처럼 쓰는 흐름이다.

			return lodgingDTO;
		}).collect(Collectors.toList());
		return dtoList;
	}

	// 지역으로 숙소 목록 조회
	@Override
	@Transactional(readOnly = true)
	public List<LodgingDTO> getLodgingsByRegion(String region) {
		if (region == null || region.isBlank()) {
			throw new IllegalArgumentException("지역 값이 비어 있습니다.");
		}

		return lodgingRepository.findByRegionAndStatus(region, LodgingStatus.ACTIVE).stream().map(this::toLodgingDTO)
				.toList();
	}

	// 숙소명 키워드 검색
	@Override
	@Transactional(readOnly = true)
	public List<LodgingDTO> searchLodgingsByName(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			throw new IllegalArgumentException("검색어가 비어 있습니다.");
		}

		return lodgingRepository.findByLodgingNameContainingAndStatus(keyword, LodgingStatus.ACTIVE).stream()
				.map(this::toLodgingDTO).toList();
	}

	// 숙소 수정
	@Override
	public LodgingDTO updateLodging(Long lodgingNo, LodgingDTO lodgingDTO) {
		// updateLodging:
		// 파일이 얽힌 수정 로직의 대표 예시다.
		// 기존 파일 목록 보관 -> 유지할 파일 구분 -> 새 파일 저장 -> 엔티티 이미지 목록 재구성 -> 불필요 파일 삭제
		// 순서를 잘못 잡으면 DB와 실제 파일 상태가 어긋나기 쉽다.
		// 이건 초보자들이 많이 놓치는 포인트다.
		// 수정은 "값만 바꾸면 끝"이 아니라 기존 상태와 새 상태를 비교하는 작업이기도 하다.
		// 1. read
		Lodging findLodging = lodgingRepository.findById(lodgingNo)
				.orElseThrow(() -> new NoSuchElementException("수정할 숙소가 존재하지 않습니다. lodgingNo=" + lodgingNo));

		// 수정 전에 기존 이미지 파일명 목록 보관
		List<String> oldFileNames = extractFileNames(findLodging.getImageList());
		// oldFileNames를 먼저 잡아두는 이유는,
		// 수정 후에 어떤 파일을 실제 디스크에서 지워야 하는지 비교하기 위해서다.
		// 이런 "이전 상태 보관"은 파일 수정 로직에서 자주 나오는 안전장치다.

		applyLodgingUpdate(findLodging, lodgingDTO);

		// 화면에서 변화 없이 계속 유지된 파일들
		List<String> uploadFileNames = lodgingDTO.getUploadFileNames() == null ? new ArrayList<>()
				: new ArrayList<>(lodgingDTO.getUploadFileNames());

		// 새로업로드된 파일을 내부폴더 중복되지않는 파일명으로 저장하고, 저장된 이름을 리스트로 가져온다.
		List<String> currentUploadFileNames = saveUploadedFiles(lodgingDTO.getFiles());

		// 유지되는 파일들 + 새로 업로드된 파일 이름들이 저장해야 하는 파일 목록이 됨
		if (currentUploadFileNames != null && !currentUploadFileNames.isEmpty()) {
			uploadFileNames.addAll(currentUploadFileNames);
		}

		// 기존의 이미지 파일명을 모두 삭제한다.
		findLodging.clearList();

		if (!uploadFileNames.isEmpty()) {
			uploadFileNames.forEach(uploadName -> {
				findLodging.addImageString(uploadName);
			});
		}
		// clearList() -> addImageString(...) 흐름은
		// "이미지 목록 전체를 새 상태 기준으로 다시 구성한다"는 뜻이다.
		// 처음엔 단순해 보여도, 이 과정을 빼먹으면 DB와 실제 파일 목록이 금방 어긋난다.

		Lodging updatedLodging = lodgingRepository.save(findLodging);

		// 예전 파일들 중에서 더 이상 유지되지 않는 실제 파일 삭제
		if (oldFileNames != null && !oldFileNames.isEmpty()) {
			List<String> removeFiles = oldFileNames.stream().filter(fileName -> !uploadFileNames.contains(fileName))
					.toList();

			fileUtil.deleteFiles(removeFiles);
		}
		// 여기서 fileUtil.deleteFiles(...)를 꼭 봐야 한다.
		// DB에서 이미지 연결만 지우고 실제 파일 삭제를 빼먹으면 디스크에 쓰레기 파일이 계속 쌓인다.

		return toLodgingDTO(updatedLodging);
	}

	// 숙소 수정값 반영 메서드 수정 기능
	// @Setter 방식 대신 엔티티의 change 메서드만 사용하도록 변경
	private void applyLodgingUpdate(Lodging findLodging, LodgingDTO lodgingDTO) {
		// 숙소 본체 필드만 따로 반영하는 보조 메서드
		// 파일 처리와 본체 필드 변경을 분리해 두면 읽기도 쉽고 실수도 줄어든다.
		// 이런 보조 메서드 분리는 코드가 커질수록 더 중요해진다.
		// 모든 걸 updateLodging() 안에 몰아넣기 시작하면 금방 읽기 힘들어진다.

		if (lodgingDTO.getLodgingName() != null && !lodgingDTO.getLodgingName().isBlank()) {
			findLodging.changeLodgingName(lodgingDTO.getLodgingName());
		}

		if (lodgingDTO.getDescription() != null) {
			findLodging.changeDescription(lodgingDTO.getDescription());
		}

		if (lodgingDTO.getCheckInTime() != null) {
			findLodging.changeCheckInTime(lodgingDTO.getCheckInTime());
		}

		if (lodgingDTO.getCheckOutTime() != null) {
			findLodging.changeCheckOutTime(lodgingDTO.getCheckOutTime());
		}

		if (lodgingDTO.getStatus() != null) {
			findLodging.changeStatus(lodgingDTO.getStatus());
		}
	}

	// 숙소 삭제
	@Override
	public void deleteLodging(Long lodgingNo) {
		Lodging findLodging = lodgingRepository.findById(lodgingNo)
				.orElseThrow(() -> new NoSuchElementException("삭제할 숙소가 존재하지 않습니다. lodgingNo=" + lodgingNo));

		// 삭제 전에 실제 파일명 목록 확보
		List<String> oldFileNames = extractFileNames(findLodging.getImageList());

		findLodging.changeStatus(LodgingStatus.INACTIVE);

		// orphanRemoval = true 이므로 이미지 연관관계도 같이 비움
		findLodging.clearList();

		lodgingRepository.save(findLodging);

		List<Room> roomList = roomRepository.findByLodging_LodgingNo(lodgingNo);
		if (roomList != null && !roomList.isEmpty()) {
			roomList.forEach(room -> room.changeStatus(RoomStatus.UNAVAILABLE));
			roomRepository.saveAll(roomList);
		}
		// 실제 이미지 파일 삭제
		fileUtil.deleteFiles(oldFileNames);
	}

	// 숙소 상세보기용
	@Override
	@Transactional(readOnly = true)
	public LodgingDTO getLodgingDetail(Long lodgingNo) {
		// 1. 숙소 기본 정보 조회 & 이미지목록 조인해서 같이 조회
		Optional<Lodging> result = lodgingRepository.selectOne(lodgingNo);
		Lodging lodging = result.orElseThrow();

		// 2. 객실 목록 조회
		List<Room> rooms = roomRepository.findByLodging_LodgingNo(lodgingNo);

		// 3. lodging entity를 dto로 변환
		LodgingDTO lodgingDTO = toLodgingDTO(lodging);
		List<RoomDTO> roomDTOs = rooms.stream().map(this::toRoomDTO).collect(Collectors.toList());
		// 4.lodgingDTO에 룸정보추가
		lodgingDTO.setRooms(roomDTOs);
		return lodgingDTO;
	}

	// DTO -> Entity 변환 메서드를 Impl 내부로 이동
	private Lodging toLodgingEntity(LodgingDTO lodgingDTO) {
		// DTO를 실제 저장용 엔티티로 변환한다.
		// hostNo를 숫자로만 넣는 게 아니라, 실제 HostProfile 엔티티를 조회해서 연결한다는 점이 중요하다.

		// hostNo로 실제 User 엔티티 조회

	    HostProfile host = hostProfileRepository.findById(lodgingDTO.getHostNo())
	            .orElseThrow(() -> new IllegalArgumentException(
	                    "존재하지 않는 호스트입니다. hostNo=" + lodgingDTO.getHostNo()));

		Lodging lodging = Lodging.builder().lodgingNo(lodgingDTO.getLodgingNo()) // 숙소 번호 세팅
				.host(host) // User 엔티티 세팅
				.lodgingName(lodgingDTO.getLodgingName()) // 숙소명 세팅
				.lodgingType(lodgingDTO.getLodgingType()) // 숙소 유형 세팅
				.region(lodgingDTO.getRegion()) // 지역 세팅
				.address(lodgingDTO.getAddress()) // 주소 세팅
				.detailAddress(lodgingDTO.getDetailAddress()) // 상세 주소 세팅
				.zipCode(lodgingDTO.getZipCode()) // 우편번호 세팅
				.latitude(lodgingDTO.getLatitude()) // 위도 세팅
				.longitude(lodgingDTO.getLongitude()) // 경도 세팅
				.description(lodgingDTO.getDescription()) // 설명 세팅
				.checkInTime(lodgingDTO.getCheckInTime()) // 체크인 시간 세팅
				.checkOutTime(lodgingDTO.getCheckOutTime()) // 체크아웃 시간 세팅
				.status(lodgingDTO.getStatus()) // 상태 세팅
				.build(); // Entity 생성

		// 업로드 처리가 끝난 파일들의 이름 리스트
		List<String> uploadFileNames = lodgingDTO.getUploadFileNames();
		if (uploadFileNames == null) {
			return lodging;
		}
		uploadFileNames.forEach(uploadName -> {
			lodging.addImageString(uploadName);
		});

		return lodging;
	}

	// Entity -> DTO 변환 메서드를 Impl 내부로 이동
	private LodgingDTO toLodgingDTO(Lodging lodging) {
		// 엔티티를 화면 응답용 DTO로 바꾼다.
		// imageList에서 파일명만 추려 uploadFileNames로 넣는 부분은
		// "엔티티 구조"를 "프론트가 쓰기 쉬운 구조"로 다시 포장하는 대표 예시다.
		LodgingDTO lodgingDTO = LodgingDTO.builder().lodgingNo(lodging.getLodgingNo()) // 숙소 번호 세팅
				.hostNo(lodging.getHost().getHostNo()) // User 엔티티에서 호스트 번호 꺼내기
				.lodgingName(lodging.getLodgingName()) // 숙소명 세팅
				.lodgingType(lodging.getLodgingType()) // 숙소 유형 세팅
				.region(lodging.getRegion()) // 지역 세팅
				.address(lodging.getAddress()) // 주소 세팅
				.detailAddress(lodging.getDetailAddress()) // 상세 주소 세팅
				.zipCode(lodging.getZipCode()) // 우편번호 세팅
				.latitude(lodging.getLatitude()) // 위도 세팅
				.longitude(lodging.getLongitude()) // 경도 세팅
				.description(lodging.getDescription()) // 설명 세팅
				.checkInTime(lodging.getCheckInTime()) // 체크인 시간 세팅
				.checkOutTime(lodging.getCheckOutTime()) // 체크아웃 시간 세팅
				.status(lodging.getStatus()) // 상태 세팅
				.build(); // DTO 생성

		List<LodgingImage> imageList = lodging.getImageList();

		if (imageList == null || imageList.isEmpty()) {
			return lodgingDTO;
		}

		List<String> fileNameList = imageList.stream().map(LodgingImage::getFileName).toList();

		lodgingDTO.setUploadFileNames(fileNameList);
		return lodgingDTO;
	}

	// 업로드 파일들을 실제 저장하고 저장된 파일명 목록을 반환하는 공통 메서드
	private List<String> saveUploadedFiles(List<MultipartFile> files) {
		if (files == null || files.isEmpty()) {
			return List.of();
		}

		if (files.get(0).isEmpty()) {
			return List.of();
		}

		return fileUtil.saveFiles(files);
	}

	// LodgingImage 리스트에서 파일명만 추출하는 공통 메서드
	private List<String> extractFileNames(List<LodgingImage> imageList) {
		if (imageList == null || imageList.isEmpty()) {
			return List.of();
		}

		return imageList.stream().map(LodgingImage::getFileName).toList();
	}

	// RoomSummaryDTO -> Room Entity 변환도 Impl 내부에서 처리
	private Room toRoomEntity(RoomDTO roomDTO) {
		return Room.builder().roomName(roomDTO.getRoomName()) // 객실명 세팅
				.roomType(roomDTO.getRoomType()) // 객실 유형 세팅
				.roomDescription(roomDTO.getRoomDescription()) // 객실 설명 세팅
				.maxGuestCount(roomDTO.getMaxGuestCount()) // 최대 수용 인원 세팅
				.pricePerNight(roomDTO.getPricePerNight()) // 1박 가격 세팅
				.roomCount(roomDTO.getRoomCount()) // 객실 수 세팅
				.status(roomDTO.getStatus() != null ? roomDTO.getStatus() : RoomStatus.AVAILABLE) // 상태 세팅
				.build(); // Entity 생성
	}

	// Room Entity -> RoomSummaryDTO 변환도 Impl 내부에서 처리
	private RoomDTO toRoomDTO(Room room) {
		return RoomDTO.builder().roomNo(room.getRoomNo()) // 객실 번호 세팅
				.lodgingNo(room.getLodging().getLodgingNo()).roomName(room.getRoomName()) // 객실명 세팅
				.roomType(room.getRoomType()) // 객실 유형 세팅
				.roomDescription(room.getRoomDescription()) // 객실 설명 세팅
				.maxGuestCount(room.getMaxGuestCount()) // 최대 수용 인원 세팅
				.pricePerNight(room.getPricePerNight()) // 1박 가격 세팅
				.roomCount(room.getRoomCount()) // 객실 수 세팅
				.status(room.getStatus()) // 상태 세팅
				.build(); // DTO 생성
	}
}
