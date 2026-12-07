# Exception

- [예외 처리](#예외-처리)
- [@ExceptionHandler](#exceptionhandler)
- [@ControllerAdvice](#controlleradvice)
- [사용자 정의 예외와 @ResponseStatus](#사용자-정의-예외와-responsestatus)
- [처리 우선순위](#처리-우선순위)
- [연습문제](#연습문제)

<br>

---

### 예외 처리

> 예외를 처리하지 않으면 사용자에게 500 오류 화면과 스택 트레이스가 보인다.

스프링은 예외 처리 메서드를 정해 두면 그 메서드가 대신 응답한다.

---

### @ExceptionHandler

> `@ExceptionHandler(예외클래스.class)` 메서드는 그 컨트롤러에서 난 예외를 처리한다(지역 처리).

예외 객체와 `Model`을 받고 뷰 이름을 반환한다. 중괄호로 여러 예외를 나열할 수 있다.

<br>

```java
@ExceptionHandler(ArithmeticException.class)
public String handleArithmetic(Exception e, Model model) {
    model.addAttribute("errorMsg", e.getMessage());     // 예 : / by zero
    return "ex/error";
}

@ExceptionHandler({NumberFormatException.class, NullPointerException.class})
public String handleParse(Exception e, Model model) { ... }
```

<br>

- 예제 코드: [연습문제 컨트롤러](../SB05Exception/src/main/java/com/example/demo/Controller/ExController.java), [예외 테스트 컨트롤러](../SB05Exception/src/main/java/com/example/demo/Controller/ExceptionTestController.java)

---

### @ControllerAdvice

> `@ControllerAdvice` 클래스의 `@ExceptionHandler`는 모든 컨트롤러의 예외를 처리한다(전역 처리).

`Exception.class` 처리기를 두어 나머지 예외를 받는다.

<br>

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(FileNotFoundException.class)
    public String handleFile(Exception e, Model model) { ... return "global/error1"; }

    @ExceptionHandler(Exception.class)
    public String handleAll(Exception e, Model model) { ... return "global/error3"; }
}
```

<br>

- 예제 코드: [전역 예외 처리기](../SB05Exception/src/main/java/com/example/demo/Controller/GlobalException/GlobalExceptionHandler.java), [전역 오류 화면](../SB05Exception/src/main/webapp/WEB-INF/views/global/error3.jsp)

---

### 사용자 정의 예외와 @ResponseStatus

> 사용자 정의 예외는 업무 규칙을 어겼을 때 던지려고 만든 예외다.

`RuntimeException`을 상속하면 `throws`가 필요 없고, `@ResponseStatus(HttpStatus.BAD_REQUEST)`를 붙이면 400으로 응답한다.

<br>

```java
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class MyBizException extends RuntimeException {
    public MyBizException(String message) { super(message); }
}

if (id <= 0) throw new MyBizException("잘못된 ID 입니다");
```

<br>

- 예제 코드: [업무 예외](../SB05Exception/src/main/java/com/example/demo/Exceptions/MyBizException.java)

---

### 처리 우선순위

| 순서 | 처리기 | 범위 |
| --- | --- | --- |
| 1 | 컨트롤러 안의 `@ExceptionHandler` | 그 컨트롤러 |
| 2 | `@ControllerAdvice` 안의 `@ExceptionHandler` | 모든 컨트롤러 |
| 3 | 처리기가 없으면 | 서버 기본 오류 페이지 |

<br>

<span style="color:brown">지역 처리기와 전역 처리기가 같은 예외를 다루면 지역 처리기가 먼저 실행된다. 지역 처리기가 없으면 전역 처리기가 받는다.</span>

---

### 연습문제

> 예외 발생, 지역과 전역 처리, 사용자 정의 예외를 연습한다. `/ex/calc`에서 `10 / 0`을 입력하면 오류 화면에 메시지가 나온다.

<br>

- 예제 코드: [오류 화면](../SB05Exception/src/main/webapp/WEB-INF/views/ex/error.jsp), [나눗셈 폼](../SB05Exception/src/main/webapp/WEB-INF/views/ex/calc.jsp), [숫자 화면](../SB05Exception/src/main/webapp/WEB-INF/views/ex/ex03.jsp)
