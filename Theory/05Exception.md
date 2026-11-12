# Exception

- [예외 처리가 필요한 이유](#예외-처리가-필요한-이유)
- [@ExceptionHandler](#exceptionhandler)
- [@ControllerAdvice](#controlleradvice)
- [사용자 정의 예외와 @ResponseStatus](#사용자-정의-예외와-responsestatus)
- [처리 우선순위](#처리-우선순위)
- [연습문제](#연습문제)

<br>

---

### 예외 처리가 필요한 이유

> 컨트롤러에서 예외가 처리되지 않고 밖으로 나가면 사용자는 서버 오류 페이지(500)와 스택 트레이스를 보게 된다. 스프링은 예외가 발생했을 때 정해 둔 메서드가 대신 응답하게 해서, 오류 화면을 일관되게 보여 주고 서버 내부 정보가 노출되는 것을 막는다. 컨트롤러 메서드마다 `try-catch`를 쓰지 않아도 된다.

---

### @ExceptionHandler

> 컨트롤러 안에 메서드를 만들고 `@ExceptionHandler(예외클래스.class)`를 붙이면, 그 컨트롤러에서 해당 예외가 발생했을 때 일반 요청 대신 이 메서드가 실행된다(지역 처리). 매개변수로 발생한 예외 객체와 `Model`을 받을 수 있고, 반환한 문자열은 보여 줄 뷰 이름이다. 중괄호로 여러 예외 클래스를 나열하면 한 메서드가 여러 예외를 처리한다.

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

> `@ControllerAdvice`를 붙인 클래스는 모든 컨트롤러에 적용되는 공통 설정 클래스이다. 안에 `@ExceptionHandler` 메서드를 두면 어느 컨트롤러에서 발생한 예외든 한곳에서 처리한다(전역 처리). 예외 처리 코드를 컨트롤러마다 반복하지 않아도 된다. 구체적인 예외부터 처리기를 만들고, `Exception.class` 처리기를 마지막에 두어 나머지 예외를 모두 받는다.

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

> 업무 규칙을 어겼을 때 던지려고 직접 만든 예외가 사용자 정의 예외이다. `RuntimeException`을 상속하면 호출하는 쪽에서 `try-catch`나 `throws`를 쓰지 않아도 된다. 클래스에 `@ResponseStatus(HttpStatus.BAD_REQUEST)`를 붙이면 이 예외가 처리되지 않고 나갈 때 HTTP 상태코드가 400으로 응답된다.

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

> 예외를 강제로 발생시키고(`throw`, 0으로 나누기), 지역 처리와 전역 처리, 여러 예외 한 번에 처리, 사용자 정의 예외, JSP 폼 연동까지 순서대로 연습했다. 나눗셈 폼(`/ex/calc`)에서 `10 / 0`을 입력하면 지역 처리기가 오류 화면에 메시지를 보여 준다.

<br>

- 예제 코드: [오류 화면](../SB05Exception/src/main/webapp/WEB-INF/views/ex/error.jsp), [나눗셈 폼](../SB05Exception/src/main/webapp/WEB-INF/views/ex/calc.jsp), [숫자 화면](../SB05Exception/src/main/webapp/WEB-INF/views/ex/ex03.jsp)
