package com.kh.trip.repository;

// [study] 이 파일은 Repository 계층이다.
// [study] Service가 필요로 하는 데이터를 DB에서 조회하거나 저장하는 창구 역할을 한다.
// [study] JPA 메서드 이름 규칙, @Query, @EntityGraph, @Lock 같은 기능이 자주 사용된다.


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kh.trip.domain.LodgingImage;

//숙소 이미지 Repository
public interface LodgingImageRepository extends JpaRepository<LodgingImage, Long> {
	// LodgingImageRepository:
	// 숙소 이미지 전용 테이블을 다루는 창구다.
	// 왜 Lodging에 그냥 문자열 배열로 안 넣고 따로 두는지는 이미지 순서, 확장성, 파일 관리 때문이라고 이해하면 좋다.
	// 이미지가 많아질수록 "원본 데이터"와 "파일 메타데이터"를 분리해 두는 편이 운영상 훨씬 낫다.
	// 나중에 대표 이미지, 정렬, 파일 삭제, CDN 이전 같은 요구사항이 붙어도 덜 흔들리기 때문이다.
	
	// 특정 숙소 번호의 이미지들을 정렬 순서 오름차순으로 조회
	// sortOrder를 같이 보는 이유는 대표 이미지/목록 순서가 화면 UX에 직접 영향을 주기 때문이다.
	// 메서드 이름을 끊어 읽으면 이렇게 된다.
	// - findBy: 조건으로 조회한다
	// - Lodging_LodgingNo: 연관된 Lodging의 lodgingNo를 기준으로
	// - OrderBySortOrderAsc: sortOrder 오름차순 정렬
	List<LodgingImage> findByLodging_LodgingNoOrderBySortOrderAsc(Long lodgingNo);

}
