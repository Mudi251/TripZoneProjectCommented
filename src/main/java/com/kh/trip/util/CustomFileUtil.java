package com.kh.trip.util;

// [study] 이 파일은 공통 유틸리티 계층이다.
// [study] 여러 곳에서 반복되는 보조 기능을 한곳에 모아 재사용하기 위해 만든다.
// [study] 핵심 비즈니스 로직보다는 계산, 변환, 보조 처리 성격이 강하다.


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.coobird.thumbnailator.Thumbnails;

@Component
@Log4j2
@RequiredArgsConstructor
public class CustomFileUtil {
	// CustomFileUtil:
	// 파일 업로드/조회/삭제를 한곳에 모아둔 공용 도우미다.
	//
	// 왜 이런 유틸을 따로 두나?
	// 숙소 이미지, 객실 이미지, 이벤트 썸네일처럼 파일 다루는 기능은 여러 서비스에 반복된다.
	// 그때 저장 규칙이나 썸네일 생성 규칙이 파일마다 제각각 흩어지면
	// 나중에 수정할 때 진짜 많이 꼬인다.
	// 그래서 "파일 공통 규칙"을 한 군데 모아두는 것이다.

	@Value("${com.kh.upload.path}")
	private String uploadPath;

	@PostConstruct
	// CustomFileUtil 객체로드되면서, init() 자동으로 실행
	public void init() {
		// @PostConstruct:
		// 스프링이 이 객체를 만들고 값 주입까지 끝낸 직후 자동 실행되는 메서드다.
		// 쉽게 말하면 "준비 끝났으니, 시작 전에 딱 한 번 해 둘 초기화 작업"이라고 보면 된다.
		File tempFolder = new File(uploadPath);
		if (tempFolder.exists() == false) {
			tempFolder.mkdirs();
			// mkdirs():
			// 중간 폴더까지 포함해서 디렉터리를 생성한다.
			// 업로드 폴더가 아예 없으면 파일 저장이 바로 실패하므로,
			// 애플리케이션 시작 시 미리 확인해 두는 습관이 꽤 중요하다.
		}

		uploadPath = tempFolder.getAbsolutePath();
		log.info("tempFolder.getAbsolutePath() =" + uploadPath);
	}

	// 사용자가보내준 리스트파일들을 내장폴더에 중복되지않는 이름으로 변경해서 저장하고, 파일명을 리스트에 저장해서 리턴
	public List<String> saveFiles(List<MultipartFile> files) throws RuntimeException {
		// saveFiles(...):
		// 여러 개 파일을 한 번에 저장할 때 쓰는 메서드다.
		//
		// 입력값:
		// - files: 프론트가 multipart/form-data로 보낸 파일 목록
		//
		// 반환값:
		// - 실제 저장된 파일명 문자열 목록(List<String>)
		//
		// 왜 반환값이 파일명 리스트일까?
		// 보통 DB에는 파일 자체를 넣지 않고
		// "실제 저장된 파일명/경로"만 저장해 나중에 다시 조회하기 때문이다.
		// 절대중복되지않는 파일명을 만들어서 저장리스트
		List<String> uploadNames = new ArrayList<>();

		// size() == 0 대신 isEmpty() 권장
		if (files == null || files.isEmpty()) {
			uploadNames.add("default.jpg");
			return uploadNames;
		}

		for (MultipartFile multipartFile : files) {
			String savedName = UUID.randomUUID().toString() + "_" + multipartFile.getOriginalFilename();
			// UUID.randomUUID():
			// 자바가 제공하는 거의 중복되지 않는 고유 문자열 생성 도구다.
			// 원본 파일명 그대로 저장하면 같은 이름 업로드 때 덮어쓰기 사고가 날 수 있어서,
			// 실무에서는 이렇게 고유 접두어를 붙이는 패턴을 자주 쓴다.
			Path savePath = Paths.get(uploadPath, savedName);
			// Paths.get(...):
			// 여러 경로 조각을 운영체제에 맞는 실제 파일 경로로 조합해 주는 메서드다.
			// 문자열 더하기로 경로를 직접 붙이는 것보다 실수가 적어서 실무에서도 자주 쓴다.
			try {
				Files.copy(multipartFile.getInputStream(), savePath);
				// Files.copy(...):
				// MultipartFile 안의 입력 스트림을 실제 저장 경로로 복사한다.
				// 즉 이 줄이 "메모리 속 업로드 파일"을 "진짜 서버 디스크 파일"로 굳히는 핵심 단계다.
				// 파일의 타입 kdj.jpg => jpg 타입파일
				String contentType = multipartFile.getContentType();

				// 썸네일 생성
				// 타입을 체크하고, 진짜 이미지 파일인지 검토 (hwp. doc, ppt, txt) 필터링
				if (contentType != null && contentType.startsWith("image")) {
					// 썸네일파일명생성 : D:\ upload\s_sjfksdfjksdafjsak_kdj.jpg
					Path thumbnailPath = Paths.get(uploadPath, "s_" + savedName);
					// 원본파일을 가로폭(400),세로폭(400)변경을 해서 썸네일파일에 저장
					Thumbnails.of(savePath.toFile()).size(400, 400).toFile(thumbnailPath.toFile());
					// Thumbnailator 라이브러리의 Thumbnails:
					// 이미지 썸네일을 쉽게 만들도록 도와주는 외부 라이브러리다.
					// 원본만 저장하고 썸네일을 안 만들면 목록 화면에서 큰 이미지를 그대로 불러
					// 속도나 UX가 생각보다 나빠질 수 있다.
					// 실무에서는 "업로드 된다"에서 끝나면 안 되고
					// "목록에서 빠르게 잘 보이느냐"까지 같이 봐야 한다.
				}
				uploadNames.add(savedName);
			} catch (IOException e) {
				throw new RuntimeException("File save error: " + e.getMessage());
			}
		}
		return uploadNames;
	}

	// 사용자가보내준 리스트파일들을 내장폴더에 중복되지않는 이름으로 변경해서 저장하고, 파일명을 리스트에 저장해서 리턴
	public String saveFile(MultipartFile file) throws RuntimeException {
		// saveFile(...):
		// 파일 한 장만 저장할 때 쓰는 버전이다.
		// 내부 원리는 saveFiles(...)와 비슷하지만,
		// 반환값이 한 개 파일명(String)이라는 점이 다르다.
		// 절대중복되지않는 파일명을 만들어서 저장리스트
		String uploadName = null;

		// size() == 0 대신 isEmpty() 권장
		if (file == null || file.isEmpty()) {
			uploadName = "default.jpg";
			return uploadName;
		}

		MultipartFile multipartFile = file;
		String savedName = UUID.randomUUID().toString() + "_" + multipartFile.getOriginalFilename();
		Path savePath = Paths.get(uploadPath, savedName);
		try {
			Files.copy(multipartFile.getInputStream(), savePath);
			// 파일의 타입 kdj.jpg => jpg 타입파일
			String contentType = multipartFile.getContentType();

			// 썸네일 생성
			// 타입을 체크하고, 진짜 이미지 파일인지 검토 (hwp. doc, ppt, txt) 필터링
			if (contentType != null && contentType.startsWith("image")) {
				// 썸네일파일명생성 : D:\ upload\s_sjfksdfjksdafjsak_kdj.jpg
				Path thumbnailPath = Paths.get(uploadPath, "s_" + savedName);
				// 원본파일을 가로폭(400),세로폭(400)변경을 해서 썸네일파일에 저장
				Thumbnails.of(savePath.toFile()).size(400, 400).toFile(thumbnailPath.toFile());
			}
			uploadName = savedName;
		} catch (IOException e) {
			throw new RuntimeException("File save error: " + e.getMessage());
		}
		return uploadName;

	}

	// 브라우저에게 화며을 보여주는기능 담당함수
	public ResponseEntity<Resource> getFile(String fileName) {
		// getFile(...):
		// 브라우저가 이미지 URL을 요청했을 때 실제 파일을 응답으로 돌려주는 메서드다.
		//
		// 입력값:
		// - fileName: DB에 저장돼 있던 파일명
		//
		// 반환값:
		// - ResponseEntity<Resource>
		//   즉 "이 파일을 이런 헤더와 함께 응답할게"라는 뜻의 HTTP 응답 객체
		// D:\ upload +"\"+ sjfksdfjksdafjsak_kdj.jpg
		Resource resource = new FileSystemResource(uploadPath + File.separator + fileName);
		// FileSystemResource:
		// 디스크에 실제로 존재하는 파일을 스프링이 응답으로 보낼 수 있게 감싸는 객체다.
		// 쉽게 말하면 "파일을 HTTP 응답에 실을 수 있는 형태"로 바꿔 준다고 생각하면 된다.
		// 보낼파일이 존재하는지 체크
		if (!resource.exists()) {
			resource = new FileSystemResource(uploadPath + File.separator + "default.jpg");
			// 기본 이미지 대체:
			// 실무에서 파일이 하나 없어졌다고 화면 전체가 깨지면 UX가 너무 나빠진다.
			// 그래서 이런 fallback 이미지를 두는 패턴이 자주 쓰인다.
		}
		// 웹브라우저에 보낼 header
		HttpHeaders headers = new HttpHeaders();
		try {
			// Files.probeContentType()은 파일 경로를 분석하여 MIME 타입을 자동 감지 jpg → image/jpeg, png →
			// image/png pdf → application/pdf 이 정보를 HTTP 응답 헤더에 Content-Type으로 추가
			headers.add("Content-Type", Files.probeContentType(resource.getFile().toPath()));
			// Content-Type을 맞춰 주는 이유:
			// 브라우저가 "이 응답이 이미지인지, PDF인지, 일반 파일인지" 알아야
			// 화면에서 적절히 렌더링하거나 다운로드 처리할 수 있다.
		} catch (Exception e) {
			return ResponseEntity.internalServerError().build();
		}

		return ResponseEntity.ok().headers(headers).body(resource);
		// ResponseEntity.ok():
		// HTTP 200 OK 응답을 만들겠다는 뜻이다.
		// 그 뒤에 headers(...), body(...)를 붙여 "헤더와 파일 본문까지 포함한 응답"을 완성한다.
	}

	public void deleteFiles(List<String> fileNames) {
		if (fileNames == null || fileNames.isEmpty()) {
			return;
		}
		// 파일 삭제 쪽은 실무에서 진짜 자주 사고가 난다.
		// DB에서는 이미지 목록이 바뀌었는데,
		// 실제 디스크 파일이 안 지워져서 찌꺼기가 계속 쌓이는 경우가 많다.
		// 그래서 "저장"만큼 "정리"도 중요하다는 감각을 여기서 꼭 잡아두면 좋다.

		fileNames.forEach(fileName -> {
			// 썸네일이 있는지 확인하고 삭제
			String thumbnailFileName = "s_" + fileName;
			// 썸네일이미지경로
			Path thumbnailPath = Paths.get(uploadPath, thumbnailFileName);
			// 원본이미지경로
			Path filePath = Paths.get(uploadPath, fileName);
			try {
				Files.deleteIfExists(filePath);
				Files.deleteIfExists(thumbnailPath);
				// deleteIfExists(...):
				// 파일이 있으면 지우고, 없어도 조용히 넘어가는 메서드다.
				// 파일 삭제는 두 번 요청되는 경우도 있어서,
				// 실무에서는 이런 식으로 조금 더 안전한 메서드를 많이 고른다.
			} catch (IOException e) {
				throw new RuntimeException(e.getMessage());
			}
		});
	}

	public void deleteFile(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			return;
		}
		// deleteFile(...):
		// 파일 한 장만 지우는 버전
		// 원본과 썸네일을 같이 지우는 이유는
		// 둘 중 하나만 남으면 스토리지와 화면 상태가 어긋날 수 있기 때문이다.

		// 썸네일이 있는지 확인하고 삭제
		String thumbnailFileName = "s_" + fileName;
		// 썸네일이미지경로
		Path thumbnailPath = Paths.get(uploadPath, thumbnailFileName);
		// 원본이미지경로
		Path filePath = Paths.get(uploadPath, fileName);
		try {
			Files.deleteIfExists(filePath);
			Files.deleteIfExists(thumbnailPath);
		} catch (IOException e) {
			throw new RuntimeException(e.getMessage());
		};
	}
}
