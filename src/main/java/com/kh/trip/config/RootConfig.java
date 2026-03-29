package com.kh.trip.config;

// [study] 이 파일은 설정(Configuration) 계층이다.
// [study] 스프링 부트가 실행될 때 필요한 Bean, 보안 규칙, 공통 설정값을 등록하는 역할을 한다.
// [study] 직접 화면 데이터를 만들기보다는, 다른 클래스들이 올바르게 동작하도록 기반을 세팅한다.


import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RootConfig {
	// RootConfig:
	// 프로젝트 전역에서 공통으로 쓸 설정/도구를 등록하는 설정 클래스다.
	//
	// 여기서는 ModelMapper를 Bean으로 등록하고 있다.
	// ModelMapper는 Entity와 DTO 사이의 변환을 덜 번거롭게 도와주는 라이브러리다.

	@Bean
	ModelMapper getMapper() {
		// @Bean:
		// 이 메서드가 반환한 객체를 스프링이 관리하는 공용 객체로 등록하겠다는 뜻이다.
		// 그래서 다른 클래스에서 필요할 때 주입받아 재사용할 수 있다.
		ModelMapper modelMapper = new ModelMapper();
		// ModelMapper:
		// 필드 이름이 비슷한 값들을 자동으로 매핑해 주는 도구
		// 예: User.userName -> UserDTO.userName
		// 이걸 너무 맹신하면 안 되는 이유도 있다.
		// 이름이 비슷하다고 무조건 의도까지 맞는 건 아니어서,
		// 복잡한 DTO는 직접 매핑 로직을 쓰는 편이 더 안전할 때가 많다.
		modelMapper.getConfiguration().setFieldMatchingEnabled(true)
				.setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE)
				.setMatchingStrategy(MatchingStrategies.LOOSE);
		// LOOSE 전략:
		// 이름이 완전히 똑같지 않아도 조금 더 유연하게 매핑을 시도한다.
		// 처음엔 편하지만, 필드가 많아질수록 "너무 느슨해서 원치 않는 매핑"이 생길 수도 있다.
		// 그래서 실무에서는 편리함과 안전함 사이 균형을 계속 봐야 한다.
		return modelMapper;
	}

}
