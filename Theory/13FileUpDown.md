# File Up Down

- [멀티파트 요청](#멀티파트-요청)
- [업로드 설정](#업로드-설정)
- [단일, 다중, DTO 업로드](#단일-다중-dto-업로드)
- [목록과 다운로드](#목록과-다운로드)
- [정적 자원 경로](#정적-자원-경로)
- [보안 주의](#보안-주의)

<br>

---

### 멀티파트 요청

> 파일은 `method="post"`, `enctype="multipart/form-data"`인 폼으로 보낸다.

스프링은 `MultipartFile`로 받는다.

<br>

```html
<form action="/file/upload" method="post" enctype="multipart/form-data">
    <input type="file" name="file" />
    <button>업로드</button>
</form>
```

<br>

- 예제 코드: [업로드 화면](../SB13FileUpDown/src/main/resources/templates/file/upload.html)

---

### 업로드 설정

> 업로드 크기는 `MultipartConfigFactory`나 `spring.servlet.multipart.max-file-size`, `max-request-size`로 제한한다.

<br>

- 예제 코드: [웹 MVC 설정](../SB13FileUpDown/src/main/java/com/example/demo/Config/WebMvcConfig.java), [application.properties](../SB13FileUpDown/src/main/resources/application.properties), [build.gradle](../SB13FileUpDown/build.gradle), [시작 클래스](../SB13FileUpDown/src/main/java/com/example/demo/DemoApplication.java), [컨텍스트 테스트](../SB13FileUpDown/src/test/java/com/example/demo/DemoApplicationTests.java)

---

### 단일, 다중, DTO 업로드

> 파일 개수에 따라 받는 타입이 다르다.

| 경우 | 매개변수 |
| --- | --- |
| 한 개 | `@RequestParam("file") MultipartFile file` |
| 여러 개 | `MultipartFile[]` |
| 입력값과 함께 | `MultipartFile[]` 필드를 가진 DTO |

`transferTo(File)`로 저장하고 폴더가 없으면 `mkdirs()`를 한다.

<br>

```java
@PostMapping("/upload")
@ResponseBody
public void upload(@RequestParam("file") MultipartFile file) throws IOException {
    file.transferTo(new File("c:/upload/", file.getOriginalFilename()));
}
```

<br>

> 경로 구분자는 `File.separator`를 쓴다.

<br>

- 예제 코드: [파일 컨트롤러](../SB13FileUpDown/src/main/java/com/example/demo/Controller/FileUpDownloadController.java), [파일 DTO](../SB13FileUpDown/src/main/java/com/example/demo/Dtos/FileDTO.java)

---

### 목록과 다운로드

> 목록은 `listFiles()`로 만들고, 다운로드는 `FileSystemResource`를 `ResponseEntity`에 담아 보낸다.

`Content-Disposition: attachment` 헤더를 붙인다. 한글 이름은 UTF-8 바이트를 ISO-8859-1 문자열로 바꿔 넣는다.

<br>

- 예제 코드: [파일 목록 화면](../SB13FileUpDown/src/main/resources/templates/file/list.html)

---

### 정적 자원 경로

> `@EnableWebMvc`를 붙이면 기본 MVC 자동 설정이 꺼지므로 `addResourceHandlers`로 정적 자원 경로를 연결한다.

<br>

- 예제 코드: [공통 스타일](../SB13FileUpDown/src/main/resources/css/common.css)

---

### 보안 주의

> 파일 이름을 그대로 경로에 쓰면 `../../`로 다른 폴더에 접근할 수 있다.

예제는 `new File(이름).getName()`만 쓴다. 실무에서는 UUID 이름, 확장자와 크기 제한을 둔다.
