package com.kh.trip.config;

// [study] 이 파일은 설정(Configuration) 계층이다.
// [study] 스프링 부트가 실행될 때 필요한 Bean, 보안 규칙, 공통 설정값을 등록하는 역할을 한다.
// [study] 직접 화면 데이터를 만들기보다는, 다른 클래스들이 올바르게 동작하도록 기반을 세팅한다.


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.kh.trip.controller.formatter.LocalDateFormatter;

@Configuration
public class CustomServletConfig implements WebMvcConfigurer {
	// CustomServletConfig:
	// Spring MVC 동작을 프로젝트에 맞게 추가 설정하는 클래스다.
	//
	// 여기서는 크게 3가지 역할을 한다.
	// 1. 날짜 문자열을 LocalDate로 바꾸는 Formatter 등록
	// 2. 프론트-백엔드 통신을 위한 CORS 허용 설정
	// 3. 업로드 파일을 URL로 볼 수 있게 ResourceHandler 등록
	//
	// 초보자 때 이런 설정 파일은 "일단 돌아가게만 하는 코드"처럼 느껴질 수 있다.
	// 그런데 실제로는
	// - 날짜 파싱이 왜 안 되지?
	// - 브라우저에서만 CORS 에러가 왜 나지?
	// - 업로드는 됐는데 이미지는 왜 404지?
	// 같은 문제가 대부분 여기와 연결된다.
	// 그래서 설정 파일도 절대 가볍게 보면 안 된다.

	@Value("${com.kh.upload.path}")
	// application.properties의 업로드 경로 설정값을 주입받는다.
	private String uploadPath;
	
	@Override
	public void addFormatters(FormatterRegistry registry) {
		// addFormatters():
		// 문자열 날짜를 LocalDate 타입으로 자동 변환하도록 도와준다.
		//
		// 왜 이런 설정이 필요할까?
		// 프론트나 URL 파라미터는 대개 문자열(String)로 들어오는데,
		// 서비스/도메인 로직은 LocalDate 같은 타입으로 다루는 편이 훨씬 안전하다.
		// 그래서 중간에서 "문자열 -> 날짜 객체" 번역기를 등록해 두는 것이다.
		//
		// 이걸 안 해두면 컨트롤러에서 날짜를 받을 때 형식 문제로 자주 막힌다.
		registry.addFormatter(new LocalDateFormatter());
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		// CORS:
		// Cross-Origin Resource Sharing의 줄임말이다.
		// 프론트 주소와 백엔드 주소가 다를 때 브라우저가 요청을 막지 않도록 허용 범위를 지정한다.
		// React 개발 서버(5173)와 Spring Boot 서버(8080)를 함께 쓰는 개발 환경에서 중요하다.
		//
		// allowedOrigins("*"):
		// 모든 출처를 허용한다는 뜻이다.
		// 개발 단계에선 편하지만, 실무 배포에선 보통 허용할 프론트 주소를 더 구체적으로 제한하는 편이 안전하다.
		//
		// allowedMethods(...):
		// 어떤 HTTP 메서드(GET, POST, PATCH...)를 허용할지 정한다.
		//
		// allowedHeaders(...):
		// 특히 Authorization 헤더를 허용해야 JWT 기반 인증 요청이 브라우저에서 막히지 않는다.
		// 여기 이해를 놓치면 정말 자주 겪는 일이 있다.
		// "백엔드는 멀쩡해 보이는데 브라우저 콘솔에서만 막힌다"는 상황이다.
		// 그럴 때 서버 코드만 보지 말고 CORS 설정도 같이 보는 습관이 중요하다.
		registry.addMapping("/**").allowedOrigins("*")
				.allowedMethods("HEAD", "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH").maxAge(300)
				.allowedHeaders("Authorization", "Cache-Control", "Content-Type");
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// 브라우저에서 접근하는 url(/api/view/파일명)
		// 즉 사용자는 URL로 파일을 요청하고,
		// 서버는 실제 로컬 업로드 폴더에서 파일을 찾아 응답한다.
		//
		// 이 연결을 왜 따로 두나?
		// 업로드 파일은 보통 DB 안에 직접 저장하지 않고,
		// 서버 폴더에 저장한 뒤 경로나 파일명만 DB에 저장하는 경우가 많다.
		// 그러면 브라우저는 다시 "그 파일을 보여줘" 하고 URL로 요청해야 한다.
		registry.addResourceHandler("/api/view/**")
				// 실제 D:/upload/ 폴더에서 파일을 찾아 전달
				.addResourceLocations("file:///" + uploadPath + "/");
		//
		// 여기서 자주 나는 실수:
		// DB에는 파일명이 있는데 브라우저에서 404가 나는 경우다.
		// 그럴 때는 파일 저장은 됐는지, 이 ResourceHandler 경로가 맞는지,
		// 프론트가 요청하는 URL이 `/api/view/...` 형태인지 같이 확인하면 원인을 빨리 좁힐 수 있다.
		// 경험상 업로드 기능에서 "저장은 됐는데 화면에 안 보이는" 문제는
		// 파일 저장 로직보다 이 매핑 경로에서 더 자주 터진다.
	}
	
}
