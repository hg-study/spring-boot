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

> 모든 요청은 `DispatcherServlet`이 먼저 받는다.

주소에 맞는 컨트롤러 메서드를 실행하고, 반환한 뷰 이름의 화면으로 응답한다.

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

> 매핑 어노테이션은 요청 주소와 메서드를 연결한다.

클래스의 `@RequestMapping("/param")`은 모든 메서드 주소의 앞부분이다. `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`은 요청 방식별로 쓴다.

<br>

- 예제 코드: [파라미터 컨트롤러](../SB03Param/src/main/java/com/example/demo/Controller/ParamController.java)

---

### @RequestParam

> `@RequestParam`은 쿼리 스트링이나 form의 값을 매개변수로 받는다.

| 옵션 | 동작 |
| --- | --- |
| 기본 | 값이 없으면 400 |
| `required = false` | 없으면 `null` |
| `defaultValue` | 기본값 사용 |
| `name`(`value`) | 파라미터 이름 지정 |

`int`는 자동 형변환되고 숫자가 아니면 400이다.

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

> `String`, `int`는 어노테이션 없이도 이름이 같으면 받는다. 파라미터를 모를 때는 `@RequestParam Map<String, Object>`로 받는다.

---

### 커맨드 객체

> 커맨드 객체는 파라미터를 한 번에 받는 DTO다.

파라미터와 같은 이름의 필드에 setter로 값이 들어간다(`@ModelAttribute` 생략 가능). DTO에는 기본 생성자와 setter가 필요하다.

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

> `@PathVariable`은 주소 경로의 `{이름}` 값을 받는다.

REST 방식 주소에 쓰며, DTO 필드 이름과 같으면 DTO로도 받는다.

<br>

```java
@GetMapping("/p07/{name}/{age}/{addr}")       // /param/p07/홍길동/10/대구
public String p07(@PathVariable String name, @PathVariable int age, @PathVariable String addr) { ... }
```

---

### @RequestBody

> `@RequestBody`는 요청 본문 전체를 객체로 바꾼다.

JSON을 보내는 요청에 쓰며 `Content-Type: application/json`이어야 한다. Postman에서는 Body의 raw에 JSON을 넣는다.

<br>

| 구분 | @RequestParam, @ModelAttribute | @RequestBody |
| --- | --- | --- |
| 요청 | 동기 요청(form, 쿼리 스트링) | 비동기 요청(JSON) |
| 데이터 위치 | 쿼리 스트링, 본문의 form 데이터 | 본문 전체 |
| JSON | 받을 수 없음 | 받을 수 있음 |

---

### 뷰로 값 전달

> 컨트롤러에서 JSP로 값을 넘기고 JSP는 `${이름}`으로 꺼낸다.

| 방법 | 사용 |
| --- | --- |
| `Model` | `addAttribute` |
| `ModelAndView` | `addObject`와 뷰 이름 |
| `HttpServletRequest` | `setAttribute` 후 `forward` |

반환 타입이 `void`면 요청 주소가 뷰 이름이 된다.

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

> 뷰 이름 앞의 `forward:`, `redirect:`는 다른 주소로 이동한다.

| 방식 | 주소창 | `Model` |
| --- | --- | --- |
| forward | 그대로 | 이어짐 |
| redirect | 바뀜 | 사라짐, `RedirectAttributes` 사용 |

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

> 단일 파라미터, 기본값, 이름 지정, 형변환, Map, 경로 변수, DTO, POST form을 순서대로 연습하고 콘솔 로그로 확인한다.

<br>

- 예제 코드: [연습문제 컨트롤러](../SB03Param/src/main/java/com/example/demo/Controller/ExController.java)
