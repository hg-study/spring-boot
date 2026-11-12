# Param

- [Spring MVC 요청 처리 흐름](#spring-mvc-요청-처리-흐름)
- [매핑 어노테이션](#매핑-어노테이션)
- [@RequestParam](#requestparam)
- [커맨드 객체](#커맨드-객체)
- [@PathVariable](#pathvariable)
- [@RequestBody](#requestbody)
- [뷰로 값 전달](#뷰로-값-전달)
- [Forward와 Redirect](#forward와-redirect)
- [연습문제](#연습문제)

<br>

---

### Spring MVC 요청 처리 흐름

> Spring MVC는 모든 요청을 `DispatcherServlet` 하나가 먼저 받는다. 이 서블릿이 요청 주소에 맞는 컨트롤러 메서드를 찾아 실행하고, 컨트롤러가 반환한 뷰 이름으로 화면(JSP)을 찾아 응답한다. 개발자는 컨트롤러 메서드에서 파라미터를 받고 뷰 이름을 반환하는 일만 하면 된다.

<br>

```
브라우저 -> DispatcherServlet -> HandlerMapping(주소로 컨트롤러 찾기)
         -> Controller 메서드 실행 -> 뷰 이름 반환
         -> ViewResolver(prefix + 이름 + suffix) -> JSP -> 응답
```

<br>

<span style="color:brown">컨트롤러 메서드는 요청 처리를 4단계로 나눠 생각하면 정리된다. 파라미터 받기, 유효성 검증, 서비스 실행, 뷰로 이동(값 전달)이다.</span>

---

### 매핑 어노테이션

> 요청 주소와 메서드를 연결하는 어노테이션이다. 클래스에 붙인 `@RequestMapping("/param")`은 모든 메서드 주소의 앞부분이 된다. 요청 방식별로 `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`이 있고, `@GetMapping("/p01")`은 `@RequestMapping(value = "/p01", method = RequestMethod.GET)`과 같다.

<br>

- 예제 코드: [파라미터 컨트롤러](../SB03Param/src/main/java/com/example/demo/Controller/ParamController.java)

---

### @RequestParam

> 쿼리 스트링이나 form으로 전달된 파라미터를 메서드 매개변수로 받는다. 파라미터가 없으면 기본적으로 400 오류가 나며, `required = false`를 주면 `null`로 받고, `defaultValue`를 주면 기본값을 쓴다. 파라미터 이름과 변수 이름이 다르면 `name`(또는 `value`)으로 이름을 지정한다. `int` 같은 타입은 문자열에서 자동으로 형변환되고, 숫자가 아닌 값이 오면 400 오류가 난다.

<br>

```java
@GetMapping("/p01")
public String p01(@RequestParam(required = false) String name) { ... }

@PostMapping("/p02")
public String p02(@RequestParam(name = "username") String name) { ... }

@GetMapping("/ex02")
public void ex02(@RequestParam(defaultValue = "1") int page) { ... }
```

<br>

> `String`, `int` 같은 단순 타입은 `@RequestParam`을 생략해도 이름이 같으면 받는다. 어떤 파라미터가 올지 모를 때는 `@RequestParam Map<String, Object>`로 한 번에 받는다.

---

### 커맨드 객체

> 파라미터가 많을 때는 DTO 객체 하나로 받는다. 파라미터 이름과 같은 이름의 DTO 필드에 setter로 값이 채워지며(`@ModelAttribute`, 생략 가능), 이 객체를 커맨드 객체라고 한다. DTO에는 기본 생성자와 setter가 있어야 하므로 Lombok의 `@Data`, `@NoArgsConstructor`를 사용한다.

<br>

```java
@GetMapping("/p05")
public String p05(@ModelAttribute PersonDTO dto) { ... }     // /param/p05?name=홍길동&age=10&addr=대구

@GetMapping("/p06")
public String p06(PersonDTO dto) { ... }                      // @ModelAttribute 생략
```

<br>

- 예제 코드: [사람 DTO](../SB03Param/src/main/java/com/example/demo/Dtos/PersonDTO.java), [메모 DTO](../SB03Param/src/main/java/com/example/demo/Dtos/MemoDTO.java), [메모 컨트롤러](../SB03Param/src/main/java/com/example/demo/Controller/MemoController.java), [메모 폼](../SB03Param/src/main/webapp/WEB-INF/views/memo/add.jsp)

---

### @PathVariable

> 주소 경로의 일부를 값으로 받는다. 주소 패턴에 `{이름}`을 쓰고 같은 이름의 매개변수에 `@PathVariable`을 붙인다. 경로로 자원을 표현하는 REST 방식 주소에 쓴다. 경로 변수의 이름이 DTO 필드 이름과 같으면 DTO로도 받을 수 있다.

<br>

```java
@GetMapping("/p07/{name}/{age}/{addr}")       // /param/p07/홍길동/10/대구
public String p07(@PathVariable String name, @PathVariable int age, @PathVariable String addr) { ... }
```

---

### @RequestBody

> `@RequestParam`과 `@ModelAttribute`는 form으로 전달된 값을 받아서 JSON은 받을 수 없다. `@RequestBody`는 요청 본문 전체를 읽어 객체로 바꾼다. JSON이나 파일 데이터를 보내는 비동기 요청에서 쓰며, 요청 헤더의 `Content-Type`이 `application/json`이어야 한다. form 화면 없이 확인하려면 Postman으로 Body에서 raw를 선택하고 JSON을 입력한다.

<br>

| 구분 | @RequestParam, @ModelAttribute | @RequestBody |
| --- | --- | --- |
| 요청 | 동기 요청(form, 쿼리 스트링) | 비동기 요청(JSON) |
| 데이터 위치 | 쿼리 스트링, 본문의 form 데이터 | 본문 전체 |
| JSON | 받을 수 없음 | 받을 수 있음 |

---

### 뷰로 값 전달

> 컨트롤러에서 JSP로 값을 넘기는 방법은 세 가지이다. `Model`에 `addAttribute`로 담거나, `ModelAndView`에 `addObject`와 뷰 이름을 같이 담아 반환하거나, 서블릿의 `HttpServletRequest`에 `setAttribute`하고 직접 `forward`한다. JSP에서는 어느 방법이든 EL `${이름}`으로 꺼낸다. 반환 타입이 `void`이면 요청 주소가 뷰 이름이 된다.

<br>

```java
model.addAttribute("dto", dto);                    // JSP : ${dto.name}

ModelAndView mav = new ModelAndView();
mav.addObject("dto", dto);
mav.setViewName("param/page13");
return mav;
```

<br>

- 예제 코드: [홈 컨트롤러](../SB03Param/src/main/java/com/example/demo/Controller/HomeController.java), [Model 결과 화면](../SB03Param/src/main/webapp/WEB-INF/views/param/page11.jsp), [DTO 결과 화면](../SB03Param/src/main/webapp/WEB-INF/views/param/page12.jsp), [서블릿 방식 결과 화면](../SB03Param/src/main/webapp/WEB-INF/views/param/page14.jsp)

---

### Forward와 Redirect

> 반환하는 뷰 이름 앞에 `forward:` 또는 `redirect:`를 붙이면 다른 요청 주소로 이동한다. forward는 서버 안에서 요청을 넘기므로 주소창이 바뀌지 않고 `Model` 값이 다음 단계까지 이어진다. redirect는 브라우저가 새로 요청하므로 주소창이 바뀌고 `Model` 값이 사라진다. 그래서 redirect에서는 `RedirectAttributes`를 쓴다.

<br>

| 방법 | 설명 |
| --- | --- |
| `addAttribute` | 값을 쿼리 스트링에 붙여 전달 (주소에 보임) |
| `addFlashAttribute` | 세션에 잠깐 저장해 다음 요청 한 번만 사용하고 지움 |

<br>

```java
redirectAttributes.addFlashAttribute("init", "init_value");
return "redirect:/param/redirect/step1";
```

<br>

- 예제 코드: [Forward 결과 화면](../SB03Param/src/main/webapp/WEB-INF/views/param/forward/step2.jsp), [Redirect 결과 화면](../SB03Param/src/main/webapp/WEB-INF/views/param/redirect/step2.jsp)

---

### 연습문제

> 파라미터 받는 방법을 어노테이션별로 연습한 문제이다. 단일 파라미터, 기본값, 이름 지정, 자동 형변환, Map, 경로 변수, DTO, POST form 순서로 풀었다. 결과는 콘솔 로그로 확인한다.

<br>

- 예제 코드: [연습문제 컨트롤러](../SB03Param/src/main/java/com/example/demo/Controller/ExController.java)
