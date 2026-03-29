package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.Booking;
import com.kh.trip.domain.Review;
import com.kh.trip.domain.ReviewImage;
import com.kh.trip.domain.enums.BookingStatus;
import com.kh.trip.dto.ReviewDTO; 
import com.kh.trip.dto.ReviewStatsDTO;
import com.kh.trip.repository.BookingRepository;
import com.kh.trip.repository.ReviewImageRepository;
import com.kh.trip.repository.ReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {
	// ReviewServiceImpl:
	// 리뷰의 핵심 업무 규칙을 실제로 처리하는 구현체다.
	//
	// 리뷰는 처음엔 단순한 게시글처럼 보여도,
	// 실제로는 아래 규칙이 같이 붙는다.
	// - 로그인한 사용자만 작성 가능
	// - 본인 예약에 대해서만 작성 가능
	// - 이미 쓴 예약에는 중복 작성 불가
	// - 투숙 완료(COMPLETED)된 예약만 가능
	// - 이미지도 같이 저장/수정/삭제 가능
	//
	// 이런 걸 보면 서비스 계층이 왜 필요한지 감이 온다.
	// 컨트롤러가 이런 규칙을 다 품기 시작하면 금방 지저분해지기 때문이다.

	private final ReviewRepository reviewRepository;
	// 리뷰 본체 저장/조회 창구
	private final BookingRepository bookingRepository;
	// 예약 정보 검증용 창구
	private final ReviewImageRepository reviewImageRepository;
	// 리뷰 이미지 저장/조회/삭제 창구

	@Override
	public ReviewDTO createReview(Long loginUserNo, ReviewDTO reviewDTO) {
		// createReview():
		// 리뷰 작성 버튼을 눌렀을 때 실제로 타는 핵심 로직이다.
		// 초보자 때 여기서 꼭 봐야 하는 건 "검증 순서"다.
		// 서비스 코드는 대개
		// 1) 자격 확인
		// 2) 입력값 확인
		// 3) 연관 데이터 확인
		// 4) 저장
		// 순서로 흘러간다.

		if (loginUserNo == null) {
			throw new IllegalArgumentException("로그인한 사용자만 리뷰를 작성할 수 있습니다.");
		}

		// 평점이 없거나 범위를 벗어나면 예외
		if (reviewDTO.getRating() == null || reviewDTO.getRating() < 1 || reviewDTO.getRating() > 5) {
			throw new IllegalArgumentException("평점은 1점부터 5점까지 가능합니다.");
		}

		// 리뷰 내용이 비어 있으면 예외
		if (reviewDTO.getContent() == null || reviewDTO.getContent().isBlank()) {
			throw new IllegalArgumentException("리뷰 내용은 필수입니다.");
		}

		// 숙소 번호가 없으면 예외
		if (reviewDTO.getLodgingNo() == null) {
			throw new IllegalArgumentException("숙소 번호는 필수입니다.");
		}

		// 예약 번호가 없으면 예외
		if (reviewDTO.getBookingNo() == null) {
			throw new IllegalArgumentException("예약 번호는 필수입니다.");
		}

		// 같은 예약번호로 이미 리뷰가 있는지 확인
		// 예약당 리뷰 1개만 허용하려면 반드시 필요하다.
		// 이런 중복 방어를 빼먹으면
		// 사용자가 새로고침이나 중복 클릭으로 리뷰를 여러 번 남기는 사고가 생길 수 있다.
		if (reviewRepository.existsByBooking_BookingNo(reviewDTO.getBookingNo())) {
			throw new IllegalArgumentException("이미 해당 예약에 대한 리뷰가 존재합니다.");
		}

		// 예약 정보 조회:
		// 이 예약이 실제 존재하는지, 누구 예약인지, 어떤 숙소 예약인지 확인하기 위해 필요하다.
		// 리뷰는 Booking과 강하게 연결된 기능이라,
		// Booking을 안 읽고는 규칙 검증이 거의 불가능하다.
		Booking booking = bookingRepository.findDetailByBookingNo(reviewDTO.getBookingNo())
				.orElseThrow(() -> new IllegalArgumentException("존재하지 않는 예약입니다."));

		// 본인 예약인지 확인
		if (!booking.getUser().getUserNo().equals(loginUserNo)) {
			throw new IllegalArgumentException("본인의 예약에 대해서만 리뷰를 작성할 수 있습니다.");
		}

		// 예약한 숙소와 요청한 숙소가 같은지 확인
		if (!booking.getRoom().getLodging().getLodgingNo().equals(reviewDTO.getLodgingNo())) {
			throw new IllegalArgumentException("예약한 숙소에 대해서만 리뷰를 작성할 수 있습니다.");
		}

		// 투숙 완료 상태(COMPLETED)인지 확인
		if (booking.getStatus() != BookingStatus.COMPLETED) {
			throw new IllegalArgumentException("투숙 완료된 예약에 대해서만 리뷰를 작성할 수 있습니다.");
		}

		// 리뷰 엔티티 생성:
		// 여기서 DTO -> Entity 변환이 일어난다.
		// booking, user, lodging 같은 연관 객체는 숫자만 넣는 게 아니라
		// 실제 엔티티를 연결해 주는 게 포인트다.
		Review review = Review.builder()
				.booking(booking)
				.user(booking.getUser())
				.lodging(booking.getRoom().getLodging())
				.rating(reviewDTO.getRating())
				.content(reviewDTO.getContent().trim())
				.build();

		// DB에 저장
		Review savedReview = reviewRepository.save(review);
		// save(...)는 저장된 엔티티를 다시 돌려준다.
		// 그래서 DB가 만들어 준 reviewNo 같은 값을 이후 이미지 저장에 바로 쓸 수 있다.

		// 리뷰 이미지 저장
		saveReviewImages(savedReview, reviewDTO.getImageUrls());
		// 리뷰 본체와 이미지 테이블을 분리해 둔 이유:
		// 이미지가 여러 장일 수 있고, 정렬 순서도 따로 관리해야 하기 때문이다.
		// 이런 분리는 처음엔 번거로워 보여도 나중에 확장성이 훨씬 좋다.

		// 저장된 리뷰 이미지 URL 목록 실제 조회
		List<String> imageUrls = reviewImageRepository
				.findByReview_ReviewNoOrderBySortOrderAsc(savedReview.getReviewNo()).stream()
				.map(ReviewImage::getImageUrl)  
				.toList();

		return toReviewDTO(savedReview, imageUrls);
	}

	@Override
	public ReviewDTO updateReview(Long loginUserNo, Long reviewNo, ReviewDTO reviewDTO) {
		// updateReview():
		// 수정도 흐름은 비슷하다.
		// 다만 새로 만드는 게 아니라 기존 리뷰를 읽어 와서
		// "정말 이 사람 글이 맞는지"를 다시 확인하고 바꾼다는 점이 중요하다.
		if (loginUserNo == null) {
			throw new IllegalArgumentException("로그인한 사용자만 리뷰를 수정할 수 있습니다.");
		}

		// 리뷰 번호가 없으면 예외
		if (reviewNo == null) {
			throw new IllegalArgumentException("리뷰 번호는 필수입니다.");
		}

		// 수정 DTO가 없으면 예외
		if (reviewDTO == null) {
			throw new IllegalArgumentException("수정할 리뷰 정보가 없습니다.");
		}

		// 평점이 없거나 범위를 벗어나면 예외
		if (reviewDTO.getRating() == null || reviewDTO.getRating() < 1 || reviewDTO.getRating() > 5) {
			throw new IllegalArgumentException("평점은 1점부터 5점까지 가능합니다.");
		}

		// 리뷰 내용이 비어 있으면 예외
		if (reviewDTO.getContent() == null || reviewDTO.getContent().isBlank()) {
			throw new IllegalArgumentException("리뷰 내용은 필수입니다.");
		}

		// 리뷰 조회
		Review review = reviewRepository.findByReviewNo(reviewNo)
				.orElseThrow(() -> new IllegalArgumentException("해당 리뷰를 찾을 수 없습니다."));

		// 본인 리뷰만 수정 가능
		if (!review.getUser().getUserNo().equals(loginUserNo)) {
			throw new IllegalArgumentException("본인이 작성한 리뷰만 수정할 수 있습니다.");
		}

		// 수정
		review.changeRating(reviewDTO.getRating());
		review.changeContent(reviewDTO.getContent().trim());
		// 엔티티 change 메서드:
		// setter를 무조건 public으로 열어두는 대신,
		// 의도 있는 변경 메서드로 상태를 바꾸는 패턴이라고 보면 된다.
		// 이런 스타일은 엔티티를 조금 더 도메인답게 다루는 데 도움이 된다.

		Review updatedReview = reviewRepository.save(review);

		// 수정 시 기존 이미지 전부 삭제
		reviewImageRepository.deleteByReview_ReviewNo(reviewNo);
		// 이 부분은 실무에서 꽤 자주 쓰는 단순 전략이다.
		// "차라리 기존 이미지를 다 지우고 새 목록을 다시 넣자"
		// 이미지 diff를 정교하게 계산하는 것보다 구현이 단순해질 때가 많다.
		// 다만 파일 시스템 정리까지 같이 보고 있는지는 항상 확인해야 한다.

		// 새 이미지 다시 저장
		saveReviewImages(updatedReview, reviewDTO.getImageUrls());

		// 수정 후 이미지 URL 목록 실제 조회
		List<String> imageUrls = reviewImageRepository.findByReview_ReviewNoOrderBySortOrderAsc(reviewNo)
				.stream()
				.map(ReviewImage::getImageUrl) 
				.toList();

		return toReviewDTO(updatedReview, imageUrls); // ReviewDTO 반환
	}

	@Override
	public void deleteReview(Long loginUserNo, Long reviewNo) {
		// deleteReview():
		// 삭제는 한 줄로 끝나 보여도 실제론 이미지부터 같이 정리해야 한다.
		// 이런 순서를 놓치면 DB에는 리뷰가 없는데 이미지 테이블이나 파일은 남는 상황이 생길 수 있다.
		if (loginUserNo == null) {
			throw new IllegalArgumentException("로그인한 사용자만 리뷰를 삭제할 수 있습니다.");
		}

		// 리뷰 번호가 없으면 예외
		if (reviewNo == null) {
			throw new IllegalArgumentException("리뷰 번호는 필수입니다.");
		}

		// 리뷰 조회
		Review review = reviewRepository.findByReviewNo(reviewNo)
				.orElseThrow(() -> new IllegalArgumentException("해당 리뷰를 찾을 수 없습니다."));

		// 본인 리뷰만 삭제 가능
		if (!review.getUser().getUserNo().equals(loginUserNo)) {
			throw new IllegalArgumentException("본인이 작성한 리뷰만 삭제할 수 있습니다.");
		}

		// 리뷰 삭제 전에 REVIEW_IMAGES부터 먼저 삭제
		// 연관 데이터 정리 순서를 신경 쓰는 습관은 생각보다 중요하다.
		reviewImageRepository.deleteByReview_ReviewNo(reviewNo);
		reviewRepository.delete(review);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ReviewDTO> getReviewsByLodging(Long lodgingNo) {
		// getReviewsByLodging():
		// 숙소 상세 화면에서 리뷰 목록 탭을 열었을 때 자주 쓰이는 흐름이다.
		// @Transactional(readOnly = true):
		// 읽기 전용 조회라는 뜻이다.
		// 꼭 성능 차이만의 문제가 아니라 "여긴 조회용"이라는 의도를 더 분명히 보여주기도 한다.
		if (lodgingNo == null) {
			throw new IllegalArgumentException("숙소 번호는 필수입니다.");
		}

		// 특정 숙소의 리뷰들을 조회하면서, 각 리뷰의 이미지도 실제 조회해서 DTO에 포함
		// 즉 ReviewDTO는 리뷰 본문만 담는 게 아니라 화면이 바로 쓸 수 있는 이미지 URL 목록까지 품는다.
		return reviewRepository.findByLodging_LodgingNoOrderByReviewNoDesc(lodgingNo).stream().map(review -> {
			List<String> imageUrls = reviewImageRepository
					.findByReview_ReviewNoOrderBySortOrderAsc(review.getReviewNo()).stream()
					.map(ReviewImage::getImageUrl)
					.toList();

			return toReviewDTO(review, imageUrls);
		}).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ReviewStatsDTO getReviewStatsByLodging(Long lodgingNo) {
		// getReviewStatsByLodging():
		// 리뷰 목록과는 별도로 "평균 평점", "별점 분포" 같은 집계 결과를 돌려준다.
		// 프론트가 직접 모든 리뷰를 다 받아 계산하는 것보다
		// 백엔드가 미리 만들어 주는 쪽이 보통 더 효율적이다.
		if (lodgingNo == null) {
			throw new IllegalArgumentException("숙소 번호는 필수입니다.");
		}

		// 전체 리뷰 개수
		long totalReviewCount = reviewRepository.countByLodging_LodgingNo(lodgingNo);

		// 별점별 개수
		long rating5Count = reviewRepository.countByLodging_LodgingNoAndRating(lodgingNo, 5);
		long rating4Count = reviewRepository.countByLodging_LodgingNoAndRating(lodgingNo, 4);
		long rating3Count = reviewRepository.countByLodging_LodgingNoAndRating(lodgingNo, 3);
		long rating2Count = reviewRepository.countByLodging_LodgingNoAndRating(lodgingNo, 2);
		long rating1Count = reviewRepository.countByLodging_LodgingNoAndRating(lodgingNo, 1);

		// 평균 평점 계산
		double averageRating = 0.0;

		if (totalReviewCount > 0) {
			List<Review> reviews = reviewRepository.findByLodging_LodgingNo(lodgingNo);
			double sum = reviews.stream().mapToInt(Review::getRating).sum();
			averageRating = sum / totalReviewCount;
			// 소수점 1자리까지 반올림
			averageRating = BigDecimal.valueOf(averageRating).setScale(1, RoundingMode.HALF_UP).doubleValue();
			// BigDecimal을 쓰는 이유:
			// double만으로 소수 계산을 다루면 반올림 표현이 미묘하게 어긋나는 경우가 있다.
			// 리뷰 평균처럼 사용자에게 바로 보이는 숫자는 이런 표현도 꽤 중요하다.
		}

		return toReviewStatsDTO(totalReviewCount, averageRating, rating5Count, rating4Count, rating3Count, rating2Count,
				rating1Count);
	}

	private ReviewDTO toReviewDTO(Review review, List<String> imageUrls) {
		// toReviewDTO():
		// 엔티티를 프론트 응답용 DTO로 바꾸는 전용 번역기 메서드다.
		// 이런 변환 메서드를 따로 빼두면 서비스 본문이 훨씬 덜 지저분해진다.
		return ReviewDTO.builder()
				.reviewNo(review.getReviewNo())
				.bookingNo(review.getBooking().getBookingNo())
				.userNo(review.getUser().getUserNo())
				.lodgingNo(review.getLodging().getLodgingNo())
				.rating(review.getRating())
				.content(review.getContent())
				.regDate(review.getRegDate())
				.updDate(review.getUpdDate())
				.imageUrls(imageUrls)
				.build();
	}

	private void saveReviewImages(Review review, List<String> imageUrls) {
		// saveReviewImages():
		// 리뷰 이미지 URL 목록을 REVIEW_IMAGES 테이블에 저장하는 공통 메서드다.
		// 리뷰 본문 저장과 이미지 저장을 분리해 두면 재사용도 쉽고 흐름도 더 잘 읽힌다.
		if (imageUrls == null || imageUrls.isEmpty()) {
			return;
		}

		// 전달받은 이미지 URL들을 순서대로 REVIEW_IMAGES에 저장
		IntStream.range(0, imageUrls.size()).mapToObj(index -> ReviewImage.builder()
				.review(review)
				.imageUrl(imageUrls.get(index))
				.sortOrder(index + 1)
				.build()).forEach(reviewImageRepository::save);
		// IntStream.range(...):
		// 0부터 size-1까지 번호를 만들어 주는 자바 기능이다.
		// 여기서는 이미지 순서를 1,2,3...으로 저장하기 위해 쓴다고 보면 된다.
	}

	private ReviewStatsDTO toReviewStatsDTO(long totalCount, double avgRating, long r5, long r4, long r3, long r2,
			long r1) {
		// toReviewStatsDTO():
		// 계산된 통계를 화면용 DTO로 묶는 마지막 단계다.
		return ReviewStatsDTO.builder().totalReviewCount(totalCount)
				.averageRating(avgRating)
				.rating5Count(r5)
				.rating4Count(r4)
				.rating3Count(r3)
				.rating2Count(r2)
				.rating1Count(r1)
				.build();
	}

}
