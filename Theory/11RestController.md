# Rest Controller

- [REST와 RESTful API](#rest와-restful-api)
- [@RestController](#restcontroller)
- [JSON과 XML 응답](#json과-xml-응답)
- [ResponseEntity](#responseentity)
- [HTTP 메서드별 처리](#http-메서드별-처리)
- [JSON 요청 받기와 검증](#json-요청-받기와-검증)
- [클라이언트 호출 방법](#클라이언트-호출-방법)
- [CORS](#cors)
- [연습문제](#연습문제)

<br>

---

### REST와 RESTful API

> REST는 자원을 주소로, 동작을 HTTP 메서드로 표현하는 설계 방식이다.

서버는 JSON만 응답하고 화면은 React 같은 클라이언트가 만든다.

<br>

| 동작 | HTTP 메서드 | 주소 예 | 설명 |
| --- | --- | --- | --- |
| 조회 | GET | `/api/items`, `/api/items/1` | 목록, 단건 |
| 생성 | POST | `/api/items` | 새 자원 만들기 |
| 전체 수정 | PUT | `/api/items/1` | 자원 전체를 교체 |
| 부분 수정 | PATCH | `/api/items/1` | 일부 필드만 변경 |
| 삭제 | DELETE | `/api/items/1` | 자원 삭제 |

---

### @RestController

> `@RestController`는 `@Controller`와 `@ResponseBody`를 합친 것이다.

반환값이 응답 본문이 되며 객체는 JSON이나 XML로 바뀐다.

<br>

---

### JSON과 XML 응답

> 객체를 JSON으로 바꾸는 일은 Jackson이 한다.

XML은 `jackson-dataformat-xml`, 날짜는 `jackson-datatype-jsr310`을 쓴다. 응답 형식은 `produces`와 `Accept` 헤더로 정한다.

<br>

```java
@GetMapping(value = "/getJson", produces = MediaType.APPLICATION_JSON_VALUE)
public MemoDTO json() { ... }

@GetMapping(value = "/getXml", produces = MediaType.APPLICATION_XML_VALUE)
public MemoDTO xml() { ... }
```

<br>

- 예제 코드: [REST 기본 컨트롤러](../SB11RestController/src/main/java/com/example/demo/Controller/RestBasicController.java), [build.gradle](../SB11RestController/build.gradle)

---

### ResponseEntity

> `ResponseEntity`는 상태코드, 헤더, 본문을 직접 정하는 응답 객체다.

200(성공), 400(잘못된 요청), 404(없음), 204(내용 없음)로 결과를 구분한다.

<br>

| 상태코드 | 의미 | 사용 예 |
| --- | --- | --- |
| 200 OK | 성공 | 조회, 생성, 수정 성공 |
| 204 No Content | 성공했고 본문 없음 | 삭제 성공 |
| 400 Bad Request | 요청 값 오류 | 검증 실패 |
| 404 Not Found | 대상 없음 | 없는 id 조회 |
| 500 Internal Server Error | 서버 오류 | 처리되지 않은 예외 |

<br>

```java
return ResponseEntity.status(HttpStatus.OK).body(list);
return ResponseEntity.notFound().build();
return ResponseEntity.noContent().build();
```

---

### HTTP 메서드별 처리

> HTTP 메서드마다 `@GetMapping`, `@PostMapping` 같은 어노테이션으로 받는다.

| 값 | 어노테이션 |
| --- | --- |
| 경로 | `@PathVariable` |
| 쿼리 스트링 | `@RequestParam` |
| JSON 본문 | `@RequestBody` |

PUT은 전체, PATCH는 일부를 바꾼다.

<br>

- 예제 코드: [RESTful 상품 컨트롤러](../SB11RestController/src/main/java/com/example/demo/Controller/RestItemController.java)

---

### JSON 요청 받기와 검증

> JSON 본문은 `@RequestBody`로 DTO에 받고 `@Valid`로 검증한다.

실패하면 필드별 메시지를 JSON으로 400 응답한다. `consumes`는 `Content-Type: application/json` 요청만 받는다.

<br>

```java
@ResponseBody
@PostMapping(value = "/rest/add", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<Map<String, Object>> add(@RequestBody @Valid MemoDTO dto, BindingResult bindingResult) {
    Map<String, Object> responseMap = new HashMap<>();
    if (bindingResult.hasErrors()) {
        bindingResult.getFieldErrors().forEach(e -> responseMap.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseMap);
    }
    ...
}
```

<br>

> `Page`는 `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)`로 DTO 형식으로 바꿔 보낸다.

<br>

- 예제 코드: [메모 REST 컨트롤러](../SB11RestController/src/main/java/com/example/demo/Controller/MemoRestController.java), [시작 클래스](../SB11RestController/src/main/java/com/example/demo/DemoApplication.java), [JPA 설정](../SB11RestController/src/main/java/com/example/demo/Config/JPAConfig.java), [트랜잭션 설정](../SB11RestController/src/main/java/com/example/demo/Config/TxConfig.java)

---

### 클라이언트 호출 방법

> 브라우저에서 API를 부르는 네 가지 방법이며 서버 API는 같다.

<br>

| 방법 | 설명 |
| --- | --- |
| XMLHttpRequest | 브라우저 기본 객체. 상태 변화 콜백으로 응답을 처리 |
| fetch | Promise를 돌려주는 기본 함수. 응답을 `res.json()`으로 한 번 더 변환하고, 400 상태도 예외가 아님 |
| jQuery `$.ajax` | `contentType`으로 본문 형식을 알리고, 오류 상태는 `error` 콜백으로 처리 |
| axios | Promise 기반 라이브러리. 응답 본문은 `res.data`, 200이 아닌 상태는 `catch`로 들어옴 |

<br>

- 예제 코드: [XHR 화면](../SB11RestController/src/main/resources/templates/memo/rest/xhr.html), [fetch 화면](../SB11RestController/src/main/resources/templates/memo/rest/fetch.html), [jQuery 화면](../SB11RestController/src/main/resources/templates/memo/rest/jquery.html), [axios 화면](../SB11RestController/src/main/resources/templates/memo/rest/axios.html), [화면 목록](../SB11RestController/src/main/resources/templates/memo/rest/index.html)

---

### CORS

> CORS는 다른 출처의 요청을 서버가 허용하는 설정이다.

React(`localhost:5173`)에서 Spring(`localhost:8090`)을 부를 때 필요하며 `@CrossOrigin`에 `originPatterns`, 메서드, 헤더를 정한다.

| 인증 | `allowCredentials` |
| --- | --- |
| 세션 쿠키 | `true` |
| 헤더의 JWT | `false` |

<br>

---

### 연습문제

> 도서(Book) REST API를 만들고 XHR, fetch, jQuery, axios 화면에서 CRUD를 연결한다. 400이면 필드별 메시지를 보여 준다.

<br>

- 예제 코드: [도서 DTO](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Dtos/BookRestDTO.java), [도서 Repository](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Repository/BookRestRepository.java), [도서 서비스](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Service/BookRestService.java), [도서 서비스 구현](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Service/BookRestServiceImpl.java), [도서 REST 컨트롤러](../SB11RestController/src/main/java/com/example/demo/Controller/BookRestController.java), [XHR 화면](../SB11RestController/src/main/resources/templates/book/rest/xhr.html), [fetch 화면](../SB11RestController/src/main/resources/templates/book/rest/fetch.html), [jQuery 화면](../SB11RestController/src/main/resources/templates/book/rest/ajax.html), [axios 화면](../SB11RestController/src/main/resources/templates/book/rest/axios.html), [오류 화면](../SB11RestController/src/main/resources/templates/book/error.html)
