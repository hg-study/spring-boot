# Data Validation

- [유효성 검증이란](#유효성-검증이란)
- [의존성 추가](#의존성-추가)
- [검증 어노테이션](#검증-어노테이션)
- [@Valid와 BindingResult](#valid와-bindingresult)
- [오류 메시지를 화면에 출력](#오류-메시지를-화면에-출력)
- [데이터 바인더](#데이터-바인더)
- [연습문제](#연습문제)

<br>

---

### 유효성 검증이란

> 사용자가 보낸 값이 서버가 기대하는 형식과 범위에 맞는지 확인하는 일이다. 브라우저의 JavaScript 검증은 우회할 수 있어서 서버에서 반드시 다시 검증해야 한다. 요청 처리 4단계 중 두 번째 단계(유효성 검증)가 이 작업이며, 검증에 실패하면 서비스(DB 저장)로 넘어가지 않고 입력 화면으로 오류 메시지와 함께 되돌린다.

---

### 의존성 추가

> Bean Validation을 쓰려면 `build.gradle`에 `spring-boot-starter-validation`을 추가한다. `jakarta.validation.constraints` 패키지의 검증 어노테이션과 구현체(Hibernate Validator)가 함께 들어온다.

<br>

```groovy
implementation 'org.springframework.boot:spring-boot-starter-validation'
```

<br>

- 예제 코드: [build.gradle](../SB04DataValidation/build.gradle)

---

### 검증 어노테이션

> DTO 필드에 제약 어노테이션을 붙이고 `message`로 오류 메시지를 정한다.

<br>

| 어노테이션 | 의미 |
| --- | --- |
| `@NotNull` | `null` 불가 |
| `@NotEmpty` | `null`, 빈 문자열(컬렉션) 불가 |
| `@NotBlank` | `null`, 빈 문자열, 공백만 있는 문자열 불가 (문자열 필수 입력에 사용) |
| `@Min`, `@Max` | 숫자의 최솟값, 최댓값 |
| `@Size(min, max)` | 문자열 길이, 컬렉션 크기 범위 |
| `@Email` | 이메일 형식 |
| `@Pattern(regexp)` | 정규식과 일치 |
| `@Future`, `@Past` | 미래, 과거 날짜 |

<br>

```java
@NotBlank(message = "이름은 필수입니다.")
private String username;

@Min(value = 10, message = "10세 이상만 가입 가능합니다.")
@Max(value = 120, message = "나이가 올바르지 않습니다.")
private int age;
```

<br>

<span style="color:brown">`@NotNull`은 `Long`, `Integer` 같은 래퍼 클래스에 쓴다. `int`는 값이 없으면 `null`이 아니라 0이 되어 `@NotNull`로 걸러낼 수 없다.</span>

<br>

- 예제 코드: [메모 DTO](../SB04DataValidation/src/main/java/com/example/demo/Dtos/MemoDTO.java), [회원 검증 DTO](../SB04DataValidation/src/main/java/com/example/demo/Dtos/ExUserDto.java)

---

### @Valid와 BindingResult

> 컨트롤러에서 검증할 매개변수에 `@Valid`를 붙이면 DTO의 제약을 검사한다. 검증 결과는 `BindingResult` 매개변수가 받으며, **반드시 검증 대상 바로 뒤에** 선언해야 한다. `BindingResult`가 없으면 검증에 실패했을 때 컨트롤러가 실행되기 전에 400 오류가 난다. `hasErrors()`로 오류 여부를 확인하고 `getFieldErrors()`로 필드별 오류를 꺼낸다.

<br>

```java
@PostMapping("/add")
public void memoAddPost(@Valid MemoDTO memoDTO, BindingResult result, Model model) {
    if (result.hasErrors()) {
        for (FieldError error : result.getFieldErrors()) {
            model.addAttribute(error.getField(), error.getDefaultMessage());
        }
    }
}
```

<br>

| 메서드 | 설명 |
| --- | --- |
| `hasErrors()` | 오류가 하나라도 있는지 |
| `getErrorCount()` | 오류 개수 |
| `getFieldErrors()` | 필드 오류 목록 |
| `hasFieldErrors("email")` | 특정 필드에 오류가 있는지 |
| `getFieldError("email")` | 특정 필드의 오류 |

<br>

- 예제 코드: [메모 컨트롤러](../SB04DataValidation/src/main/java/com/example/demo/Controller/MemoController.java)

---

### 오류 메시지를 화면에 출력

> 오류 메시지는 필드 이름을 키로 `Model`에 담아 JSP로 전달한다. JSP의 입력 칸 옆에 `${title}`처럼 같은 이름의 EL을 쓰면 그 필드의 오류 메시지가 출력된다. 오류 때문에 입력 화면으로 돌아갈 때는 입력했던 값을 유지하도록 DTO도 `Model`에 담고 `value="${dto.username}"`으로 다시 채운다.

<br>

- 예제 코드: [메모 입력 폼](../SB04DataValidation/src/main/webapp/WEB-INF/views/memo/add.jsp), [가입 폼](../SB04DataValidation/src/main/webapp/WEB-INF/views/ex/form.jsp), [가입 완료](../SB04DataValidation/src/main/webapp/WEB-INF/views/ex/form_ok.jsp)

---

### 데이터 바인더

> 파라미터를 객체로 바꾸는 과정(바인딩)에 규칙을 추가할 수 있다. `@InitBinder` 메서드는 컨트롤러가 요청을 처리하기 전에 실행되며, `WebDataBinder`에 변환 규칙을 등록한다. `PropertyEditorSupport`를 상속한 클래스의 `setAsText`에서 문자열을 원하는 타입으로 바꾸고 `setValue`로 지정한다. 아래 예제는 `yyyy~MM~dd` 형식의 문자열을 `LocalDate`로 바꾸고, 빈 값이면 오늘 날짜를 쓴다.

<br>

```java
@InitBinder
public void dataBinder(WebDataBinder webDataBinder) {
    webDataBinder.registerCustomEditor(LocalDate.class, "customData", new CustomDataEditor());
}
```

<br>

> 날짜 형식은 DTO 필드에 `@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")`를 붙여 정할 수도 있다. HTML의 `datetime-local` 입력은 이 형식으로 값을 보낸다.

---

### 연습문제

> `@Valid`와 `BindingResult`를 순서대로 익히는 문제이다. 오류 여부 확인, 오류 메시지 출력, `Model`에 담기, POST form 검증, 특정 필드 오류 확인, JSP 폼 연동 순서이다. 화면은 `http://localhost:8090/ex/form`에서 확인한다.

<br>

- 예제 코드: [연습문제 컨트롤러](../SB04DataValidation/src/main/java/com/example/demo/Controller/ExController.java), [파라미터 컨트롤러](../SB04DataValidation/src/main/java/com/example/demo/Controller/ParamController.java)
