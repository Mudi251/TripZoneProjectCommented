package com.kh.trip.controller.formatter;

// [study] 이 파일은 날짜 문자열과 LocalDate를 서로 바꿔 주는 Formatter 계층이다.
// [study] 쉽게 말하면, 화면이나 요청에서 들어온 "2026-03-29" 같은 글자를 자바의 날짜 타입으로 번역해 주는 도우미다.
// [study] 초보자는 이런 파일이 왜 따로 필요한지 잘 안 와닿을 수 있는데, 날짜 형식은 조금만 어긋나도 요청 바인딩이 실패해서 꽤 자주 문제를 만든다.
// [study] 실무에서도 날짜 포맷이 프론트와 백엔드에서 다르면 "분명 값은 보냈는데 파싱 실패" 같은 문제가 정말 자주 난다.


import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.format.Formatter;

public class LocalDateFormatter implements Formatter<LocalDate> {

	@Override
	public String print(LocalDate object, Locale locale) {
		// print(...)는 LocalDate 객체를 사람이 읽는 문자열로 바꿀 때 쓰는 메서드다.
		// 입력값:
		// - object: 실제 날짜 객체
		// - locale: 지역 정보
		// 반환값:
		// - "yyyy-MM-dd" 형식 문자열
		//
		// 여기서는 DateTimeFormatter.ofPattern(...)으로 포맷 규칙을 만들고,
		// format(object)로 실제 문자열로 변환한다.
		return DateTimeFormatter.ofPattern("yyyy-MM-dd").format(object);
	}

	@Override
	public LocalDate parse(String text, Locale locale) throws ParseException {
		// parse(...)는 반대로 문자열을 LocalDate로 바꾸는 메서드다.
		// 예를 들어 화면에서 "2026-03-29"가 들어오면,
		// 이 메서드가 자바 날짜 타입으로 바꿔 준다.
		//
		// 이 흐름이 깨지면 어떤 일이 생기냐면,
		// 사용자는 날짜를 잘 입력했는데도 서버에서 "형식이 다르다"며 에러가 날 수 있다.
		// 그래서 날짜 포맷터는 파일은 짧아도 꽤 중요한 인프라성 코드다.
		return LocalDate.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
	}

}
