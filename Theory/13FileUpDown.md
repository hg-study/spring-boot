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

> 파일을 서버로 보내려면 HTML 폼의 `method`를 `post`로, `enctype`을 `multipart/form-data`로 지정해야 한다. 이 형식은 요청 본문을 여러 부분(part)으로 나눠 일반 입력 값과 파일 데이터를 함께 담는다. 일반 form 방식(`application/x-www-form-urlencoded`)은 파일을 보낼 수 없다. 스프링은 업로드된 파일을 `MultipartFile` 객체로 받는다.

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

> 업로드 가능한 크기는 설정으로 제한한다. `MultipartConfigFactory`로 파일 하나의 최대 크기, 요청 전체의 최대 크기, 메모리에 두는 임계치를 정하고, `application.properties`의 `spring.servlet.multipart.max-file-size`, `max-request-size`로도 같은 설정을 할 수 있다. 제한을 넘으면 예외가 발생한다.

<br>

- 예제 코드: [웹 MVC 설정](../SB13FileUpDown/src/main/java/com/example/demo/Config/WebMvcConfig.java), [application.properties](../SB13FileUpDown/src/main/resources/application.properties), [build.gradle](../SB13FileUpDown/build.gradle), [시작 클래스](../SB13FileUpDown/src/main/java/com/example/demo/DemoApplication.java), [컨텍스트 테스트](../SB13FileUpDown/src/test/java/com/example/demo/DemoApplicationTests.java)

---

### 단일, 다중, DTO 업로드

> 단일 파일은 `@RequestParam("file") MultipartFile file`로 받는다. 같은 이름의 `input type="file" multiple`로 여러 파일을 보내면 `MultipartFile[]`로 받는다. 파일과 일반 입력 값(`id`, `category`)을 함께 받을 때는 DTO에 `MultipartFile[]` 필드를 두고 커맨드 객체로 받는다. 저장은 `transferTo(File)`로 임시 파일을 원하는 위치로 옮기며, 저장 폴더가 없으면 먼저 `mkdirs()`로 만든다.

<br>

```java
@PostMapping("/upload")
@ResponseBody
public void upload(@RequestParam("file") MultipartFile file) throws IOException {
    file.transferTo(new File("c:/upload/", file.getOriginalFilename()));
}
```

<br>

> 경로 구분자는 운영체제마다 다르다(Windows `\`, Linux `/`). `File.separator`를 쓰면 실행 환경에 맞는 구분자가 들어간다.

<br>

- 예제 코드: [파일 컨트롤러](../SB13FileUpDown/src/main/java/com/example/demo/Controller/FileUpDownloadController.java), [파일 DTO](../SB13FileUpDown/src/main/java/com/example/demo/Dtos/FileDTO.java)

---

### 목록과 다운로드

> 목록은 저장 폴더의 `listFiles()`로 파일 이름을 모아 화면에 전달한다. 다운로드는 파일을 `FileSystemResource`로 감싸 `ResponseEntity`의 본문으로 보내고, 응답 헤더 `Content-Disposition: attachment; filename=파일이름`을 붙이면 브라우저가 화면에 열지 않고 저장 창을 띄운다. 헤더는 ISO-8859-1로 보내야 하므로 한글 이름은 UTF-8 바이트를 ISO-8859-1 문자열로 바꿔 넣어야 깨지지 않는다.

<br>

- 예제 코드: [파일 목록 화면](../SB13FileUpDown/src/main/resources/templates/file/list.html)

---

### 정적 자원 경로

> `@EnableWebMvc`를 붙이면 Spring MVC를 직접 설정하겠다는 뜻이어서 Spring Boot의 기본 MVC 자동 설정이 꺼지고, 정적 자원 경로 같은 기본 동작도 사라진다. 그래서 `WebMvcConfigurer`의 `addResourceHandlers`로 `/resources/css/**` 요청을 classpath의 `css` 폴더로 연결해 준다.

<br>

- 예제 코드: [공통 스타일](../SB13FileUpDown/src/main/resources/css/common.css)

---

### 보안 주의

> 업로드한 파일의 이름은 사용자가 정하므로 그대로 경로에 쓰면 `../../`를 이용해 다른 폴더에 파일을 쓰거나 읽는 경로 조작 공격에 노출된다. 이 예제는 `new File(이름).getName()`으로 이름 부분만 쓰도록 걸러낸다. 실무에서는 저장 이름을 UUID로 바꾸고, 허용 확장자와 크기를 제한하며, 실행 가능한 폴더에는 저장하지 않는다.
