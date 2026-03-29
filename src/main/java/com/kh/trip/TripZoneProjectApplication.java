package com.kh.trip;

// [study] 이 파일은 프로젝트 동작에 필요한 자바 클래스다.
// [study] 패키지 위치와 import, 메서드 시그니처를 함께 보면서 이 클래스가 어느 계층에서 어떤 역할을 맡는지 읽는 것이 중요하다.
// [study] 전체 흐름은 대체로 Controller -> Service -> Repository -> DB, 그리고 결과는 DTO -> JSON -> Frontend 순서로 이동한다.


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TripZoneProjectApplication {
	// TripZoneProjectApplication:
	// 이 프로젝트의 시작점(entry point)이다.
	//
	// 초보자에게 이 파일은 생각보다 중요하다.
	// 왜냐하면 "스프링 부트 프로젝트가 어디서부터 켜지는지"를 알려주는 파일이기 때문이다.
	//
	// 이 파일을 실행하면
	// 1. 스프링 컨테이너가 뜨고
	// 2. @Controller, @Service, @Repository, @Configuration 클래스를 스캔하고
	// 3. 내장 톰캣 서버를 올리고
	// 4. 이제 HTTP 요청을 받을 준비를 마친다.

	public static void main(String[] args) {
		// main():
		// 자바 프로그램의 출발점
		//
		// SpringApplication.run(...) 이 실제로
		// "이 프로젝트를 웹 서버가 포함된 스프링 부트 앱으로 부팅"시키는 핵심 호출이다.
		SpringApplication.run(TripZoneProjectApplication.class, args);
	}

}
