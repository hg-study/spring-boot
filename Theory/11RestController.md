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

> REST는 자원(Resource)을 주소로 나타내고, 그 자원에 할 동작을 HTTP 메서드로 표현하는 설계 방식이다. 서버는 화면(HTML) 대신 데이터(JSON)만 응답하고, 화면은 React 같은 별도 클라이언트가 만든다. REST 규칙을 지킨 API를 RESTful API라고 한다.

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

> `@RestController`는 `@Controller`와 `@ResponseBody`를 합친 어노테이션이다. 메서드가 반환한 값이 뷰 이름이 아니라 응답 본문(body)으로 바로 나간다. 문자열은 그대로, 객체와 컬렉션은 `HttpMessageConverter`가 JSON이나 XML로 변환해서 응답한다. `@Controller`에서 일부 메서드만 REST로 쓰려면 메서드에 `@ResponseBody`를 붙인다.

<br>

---

### JSON과 XML 응답

> 객체를 JSON으로 바꾸는 일은 Spring Web에 포함된 Jackson이 한다. XML로도 응답하려면 `jackson-dataformat-xml` 의존성을 추가한다. `LocalDateTime` 같은 날짜 타입은 `jackson-datatype-jsr310` 모듈이 변환한다. `produces`로 응답의 `Content-Type`을 정하고, 요청의 `Accept` 헤더와 맞으면 그 형식으로 응답한다.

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

> `ResponseEntity`는 본문과 함께 HTTP 상태코드와 헤더를 직접 정해서 응답하는 객체이다. 같은 요청이라도 결과에 따라 200(성공), 400(잘못된 요청), 404(대상 없음), 204(내용 없음) 같은 상태코드를 돌려주어 클라이언트가 결과를 구분하게 한다.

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

> 메서드마다 `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`으로 받는다. 경로의 값은 `@PathVariable`, 쿼리 스트링은 `@RequestParam`, JSON 본문은 `@RequestBody`로 받는다. PUT은 자원 전체를, PATCH는 보낸 필드만 바꾼다. 메모리(`Map`)에 저장하는 간단한 상품 API로 다섯 가지 메서드를 모두 확인했다.

<br>

- 예제 코드: [RESTful 상품 컨트롤러](../SB11RestController/src/main/java/com/example/demo/Controller/RestItemController.java)

---

### JSON 요청 받기와 검증

> 요청 본문의 JSON은 `@RequestBody`가 DTO로 바꿔 준다. `@Valid`와 `BindingResult`로 검증하고, 실패하면 화면으로 되돌아가는 대신 필드별 오류 메시지를 JSON으로 담아 400 상태코드로 응답한다. `consumes`는 요청의 `Content-Type`이 JSON일 때만 처리하라는 조건이어서 클라이언트가 `Content-Type: application/json` 헤더를 보내야 한다.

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

> 목록을 `Page` 객체로 그대로 JSON 변환하면 내부 구현이 노출되고 형식이 바뀔 수 있어서, `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)`로 안정된 DTO 형식으로 직렬화한다.

<br>

- 예제 코드: [메모 REST 컨트롤러](../SB11RestController/src/main/java/com/example/demo/Controller/MemoRestController.java), [시작 클래스](../SB11RestController/src/main/java/com/example/demo/DemoApplication.java), [JPA 설정](../SB11RestController/src/main/java/com/example/demo/Config/JPAConfig.java), [트랜잭션 설정](../SB11RestController/src/main/java/com/example/demo/Config/TxConfig.java)

---

### 클라이언트 호출 방법

> 브라우저에서 REST API를 호출하는 방법은 네 가지이다. 모두 같은 서버 API를 호출하고 방식만 다르다.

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

> 브라우저는 보안을 위해 출처(주소, 포트)가 다른 서버의 응답을 막는다(동일 출처 정책). React 개발 서버(`localhost:5173`)에서 Spring 서버(`localhost:8090`)를 호출하는 경우가 그렇다. 서버가 응답 헤더로 허용할 출처를 알려 주는 것이 CORS이다. `@CrossOrigin`으로 허용할 출처 패턴(`originPatterns`), 메서드, 헤더를 정한다. 세션 쿠키를 함께 보내는 인증이면 `allowCredentials`를 `true`로 하고, 토큰(JWT)을 헤더로 보내는 인증이면 `false`로 한다.

<br>

---

### 연습문제

> 도서(Book) 테이블을 메모 REST 구조를 따라 REST API로 만든 문제이다. DTO와 Repository, 서비스, 컨트롤러를 만들고, XHR, fetch, jQuery, axios 네 가지 화면에서 목록 조회, 등록, 수정, 삭제를 연결했다. 검증에 실패하면(400) 필드별 메시지를 화면에 표시한다.

<br>

- 예제 코드: [도서 DTO](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Dtos/BookRestDTO.java), [도서 Repository](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Repository/BookRestRepository.java), [도서 서비스](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Service/BookRestService.java), [도서 서비스 구현](../SB11RestController/src/main/java/com/example/demo/Domain/Common/Service/BookRestServiceImpl.java), [도서 REST 컨트롤러](../SB11RestController/src/main/java/com/example/demo/Controller/BookRestController.java), [XHR 화면](../SB11RestController/src/main/resources/templates/book/rest/xhr.html), [fetch 화면](../SB11RestController/src/main/resources/templates/book/rest/fetch.html), [jQuery 화면](../SB11RestController/src/main/resources/templates/book/rest/ajax.html), [axios 화면](../SB11RestController/src/main/resources/templates/book/rest/axios.html), [오류 화면](../SB11RestController/src/main/resources/templates/book/error.html)
