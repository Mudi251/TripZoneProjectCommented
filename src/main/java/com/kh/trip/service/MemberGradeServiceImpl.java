package com.kh.trip.service;

// [study] 이 파일은 Service 계층이다.
// [study] Controller가 넘긴 사용자 입력을 바탕으로 실제 비즈니스 로직을 수행한다.
// [study] 여러 Repository, Entity, DTO를 조합해 화면이나 API가 필요로 하는 결과를 만든다.

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kh.trip.domain.MemberGrade;
import com.kh.trip.domain.enums.MemberGradeName;
import com.kh.trip.dto.MemberGradeDTO;
import com.kh.trip.repository.MemberGradeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class MemberGradeServiceImpl implements MemberGradeService {

	// MemberGradeServiceImpl:
	// 회원 등급 정책을 다루는 서비스다.
	// 초보자 입장에선 등급 이름만 바꾸는 파일처럼 보일 수 있는데,
	// 실제로는 "얼마를 써야 등급이 오르는지", "적립률이 얼마인지" 같은 정책을 관리한다.
	private final ModelMapper modelMapper;
	private final MemberGradeRepository repository;

	@Override
	public MemberGradeName save(MemberGradeDTO memberGradeDTO) {
		// save():
		// DTO를 엔티티로 바꿔 새 등급 정책을 저장한다.
		// ModelMapper는 DTO와 엔티티의 비슷한 필드를 자동으로 복사해 주는 라이브러리다.
		// 처음엔 setter로 하나하나 옮기는 게 더 직관적으로 보일 수 있는데,
		// 필드가 많아질수록 이런 매핑 도구가 반복 코드를 줄여 주는 장점이 있다.
		MemberGrade memberGrade = modelMapper.map(memberGradeDTO, MemberGrade.class);
		memberGrade.changeStatus(true);
		// 여기서 status를 true로 두는 이유는
		// 새로 만든 등급 정책은 기본적으로 사용 가능 상태로 시작시키려는 의도다.
		// 물론 실무에서는 "등록은 했지만 아직 비활성" 정책도 가능하니, 팀 규칙에 따라 달라질 수 있다.
		return repository.save(memberGrade).getGradeName();
	}

	@Override
	public List<MemberGradeDTO> findAll() {
		// 전체 등급 정책 목록.
		List<MemberGrade> result = repository.findAll();
		// modelMapper.map(entity, DTO.class):
		// ModelMapper 라이브러리 메서드다.
		// 입력값은 원본 엔티티와 목표 DTO 타입이고,
		// 반환값은 필드 이름을 기준으로 채워진 DTO 객체다.
		// 이런 도구를 쓰면 반복적인 setter 코드를 좀 줄일 수 있다.
		return result.stream()
				.map(entity -> modelMapper.map(entity, MemberGradeDTO.class))
				.collect(Collectors.toList());
		// stream()은 컬렉션을 흐름처럼 처리하게 해 주는 자바 기능이다.
		// map(...)은 각 원소를 다른 형태로 바꾸는 메서드고,
		// collect(...)는 그 결과를 다시 List로 모으는 메서드다.
		// 초보자 때는 이 삼총사가 꽤 헷갈리는데, DTO 변환에서 정말 자주 보이니까 익숙해지는 게 좋다.
	}

	@Override
	public MemberGradeDTO findById(MemberGradeName gradeName) {
		// 등급 이름(enum)을 키로 특정 등급 정책을 찾는다.
		Optional<MemberGrade> result = repository.findById(gradeName);
		MemberGrade grade = result.orElseThrow();
		return modelMapper.map(grade, MemberGradeDTO.class);
	}

	@Override
	public void delete(MemberGradeName gradeName) {
		// delete():
		// 실무에선 등급 정책을 바로 지우기보다 상태를 내려 비활성화하는 패턴도 자주 쓴다.
		Optional<MemberGrade> result = repository.findById(gradeName);
		MemberGrade grade = result.orElseThrow();
		grade.changeStatus(false);
		// 여기 delete는 사실상 "비활성화"에 가깝다.
		// 정책 데이터는 기존 회원 기록과 엮일 수 있어서, 물리 삭제보다 상태를 끄는 쪽이 더 안전한 경우가 많다.
		// 예전에 이 등급을 적용받은 회원 기록이 남아 있다면, 물리 삭제는 나중에 정합성 문제를 만들 수 있다.
		repository.save(grade);
	}

	@Override
	public void update(MemberGradeDTO gradeDTO) {
		// update():
		// 등급 정책 수정.
		// 여기서 바뀌는 값은 단순 문구가 아니라, 나중에 실제 회원 혜택에 영향을 주는 정책값이다.
		Optional<MemberGrade> result = repository.findById(gradeDTO.getGradeName());
		MemberGrade grade = result.orElseThrow();

		grade.changeName(gradeDTO.getGradeName());
		grade.changeMinAmount(gradeDTO.getMinTotalAmount());
		grade.changeMinStayCount(gradeDTO.getMinStayCount());
		grade.changeMileageRate(gradeDTO.getMileageRate());
		grade.changeBenefitDESC(gradeDTO.getBenefitDESC());
		repository.save(grade);
		// 이런 정책 수정은 실무에서 생각보다 민감하다.
		// 마일리지 적립률 하나 바뀌어도 사용자 체감 혜택과 정산 결과가 달라질 수 있기 때문이다.
	}
}
