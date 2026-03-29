package com.kh.trip.controller;

// [study] 이 파일은 Controller 계층이다.
// [study] 프론트엔드나 브라우저가 보낸 HTTP 요청(URL, JSON, 헤더)을 가장 먼저 받는다.
// [study] 보통 Service를 호출해 비즈니스 로직을 맡기고, 최종적으로 DTO/JSON 응답을 반환한다.

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.kh.trip.dto.ReviewDTO;
import com.kh.trip.dto.ReviewStatsDTO;
import com.kh.trip.security.AuthUserPrincipal;
import com.kh.trip.service.ReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
	// ReviewController:
	// 리뷰 작성/수정/삭제/목록/통계 요청을 받는 입구다.
	//
	// 큰 그림으로 보면:
	// 프론트 리뷰 화면
	// -> ReviewController
	// -> ReviewService
	// -> ReviewRepository / ReviewImageRepository / BookingRepository
	// -> DB
	//
	// 리뷰 기능은 겉보기엔 단순해 보여도,
	// 실제로는 "누가 썼는지", "정말 그 숙소를 이용했는지", "이미지는 어떤 순서인지",
	// "통계는 어떻게 계산할지" 같은 규칙이 같이 들어 있다.
	// 그래서 초보자가 서비스 구조를 익히기에 꽤 좋은 예제다.

	// 리뷰 관련 실제 업무 처리는 service 계층에 맡긴다.
	private final ReviewService reviewService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ReviewDTO createReview(@AuthenticationPrincipal AuthUserPrincipal authUser,
			@RequestBody ReviewDTO reviewDTO) {
		// createReview():
		// 프론트가 보낸 리뷰 작성 요청을 받는다.
		//
		// @AuthenticationPrincipal:
		// JwtAuthenticationFilter가 미리 만들어 둔 "현재 로그인 사용자"를 받는 애노테이션이다.
		// 즉 컨트롤러가 토큰 문자열을 직접 까지 않아도 된다는 뜻이다.
		//
		// @RequestBody:
		// 프론트가 JSON으로 보낸 리뷰 데이터를 ReviewDTO에 담아 달라는 뜻이다.
		//
		// 반환값:
		// 저장이 끝난 리뷰를 ReviewDTO로 다시 돌려준다.
		// 프론트는 이 응답을 받아 바로 목록에 새 리뷰를 반영할 수 있다.

		// 리뷰는 익명으로 쓰게 두지 않는 정책이므로,
		// 로그인 사용자가 없으면 바로 막는다.
		if (authUser == null) {
			throw new IllegalArgumentException("로그인한 사용자만 리뷰를 작성할 수 있습니다.");
		}

		// 여기서는 "누가 쓰는가"와 "무슨 내용을 쓰는가"를 분리해서 넘긴다.
		// authUser.getUserNo() -> 현재 로그인한 사람
		// reviewDTO            -> 평점, 내용, 예약번호 같은 입력값
		return reviewService.createReview(authUser.getUserNo(), reviewDTO);
	}

	@PatchMapping("/{reviewNo}")
	public ReviewDTO updateReview(@PathVariable Long reviewNo, @AuthenticationPrincipal AuthUserPrincipal authUser,
			@RequestBody ReviewDTO reviewDTO) {
		// updateReview():
		// URL의 reviewNo는 "어떤 리뷰를 수정할지"를 가리키고,
		// RequestBody의 reviewDTO는 "무엇으로 바꿀지"를 담는다.
		// 이 둘을 나눠 받는 패턴은 컨트롤러에서 정말 자주 나온다.

		if (authUser == null) {
			throw new IllegalArgumentException("로그인한 사용자만 리뷰를 수정할 수 있습니다.");
		}

		return reviewService.updateReview(authUser.getUserNo(), reviewNo, reviewDTO);
	}

	@DeleteMapping("/{reviewNo}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteReview(@PathVariable Long reviewNo, @AuthenticationPrincipal AuthUserPrincipal authUser) {
		// deleteReview():
		// 204 No Content를 쓰는 이유는
		// 삭제 성공 후 굳이 본문 데이터를 다시 줄 필요가 없기 때문이다.
		// 이런 상태코드 감각도 실무에서 꽤 중요하다.

		if (authUser == null) {
			throw new IllegalArgumentException("로그인한 사용자만 리뷰를 삭제할 수 있습니다.");
		}

		reviewService.deleteReview(authUser.getUserNo(), reviewNo);
	}

	@GetMapping("/lodgings/{lodgingNo}")
	public List<ReviewDTO> getReviewsByLodging(@PathVariable Long lodgingNo) {
		// getReviewsByLodging():
		// 숙소 상세 화면에서 리뷰 목록을 그릴 때 자주 쓰이는 API다.
		// 반환값이 List<ReviewDTO>라는 점도 중요하다.
		// 프론트는 이 목록을 받아 카드/리스트 UI로 바로 렌더링한다.
		return reviewService.getReviewsByLodging(lodgingNo);
	}

	@GetMapping("/lodgings/{lodgingNo}/stats")
	public ReviewStatsDTO getReviewStatsByLodging(@PathVariable Long lodgingNo) {
		// 리뷰 통계를 목록과 분리한 이유:
		// 평균 평점, 별점 분포는 "집계 데이터"라서
		// 리뷰 한 건 한 건과는 성격이 다르다.
		// 이런 분리를 해 두면 프론트도
		// "목록 API"와 "통계 API"를 더 명확하게 다룰 수 있다.
		return reviewService.getReviewStatsByLodging(lodgingNo);
	}

}
