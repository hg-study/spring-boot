# Handler Mapping

- [요청 처리 구성 요소](#요청-처리-구성-요소)
- [HandlerMapping 종류](#handlermapping-종류)
- [사용자 정의 핸들러](#사용자-정의-핸들러)
- [메서드 직접 등록](#메서드-직접-등록)

<br>

---

### 요청 처리 구성 요소

> `DispatcherServlet`은 요청 처리를 아래 객체에 맡긴다.

| 객체 | 역할 |
| --- | --- |
| `HandlerMapping` | 핸들러 찾기 |
| `HandlerAdapter` | 핸들러 실행 |
| `ViewResolver` | 뷰 이름을 화면으로 |

`@Controller`의 메서드도 핸들러다.

<br>

```
요청 -> DispatcherServlet -> HandlerMapping (요청 주소 -> 핸들러 찾기)
                          -> HandlerAdapter (핸들러 실행)
                          -> ViewResolver (뷰 이름 -> 화면)
```

---

### HandlerMapping 종류

| 종류 | 설명 |
| --- | --- |
| `RequestMappingHandlerMapping` | `@RequestMapping`, `@GetMapping`이 붙은 컨트롤러 메서드를 찾음. 기본으로 쓰임 |
| `BeanNameUrlHandlerMapping` | 요청 주소와 같은 이름을 가진 Bean을 핸들러로 사용 |
| `SimpleUrlHandlerMapping` | 주소와 핸들러를 Map으로 직접 연결. 정적 자원 매핑도 이 종류 |

<br>

> `order`가 작은 매핑부터 핸들러를 찾는다.

---

### 사용자 정의 핸들러

> `Controller` 인터페이스의 `handleRequest`로 핸들러를 만든다.

| 매핑 | 연결 방법 |
| --- | --- |
| `BeanNameUrlHandlerMapping` | Bean 이름을 `/custom_01`로 |
| `SimpleUrlHandlerMapping` | `setUrlMap`에 Map 전달 |

<br>

```java
@Bean(name = "/custom_01")
public CustomHandler customHandler() { return new CustomHandler(); }

@Bean
SimpleUrlHandlerMapping simpleUrlHandlerMapping() {
    SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
    mapping.setUrlMap(Map.of("/custom_02", new CustomHandler()));
    mapping.setOrder(0);
    return mapping;
}
```

<br>

- 예제 코드: [사용자 정의 핸들러](../SB18HandlerMapping/src/main/java/com/example/demo/Handler/CustomHandler.java), [웹 MVC 설정](../SB18HandlerMapping/src/main/java/com/example/demo/Config/WebMvcConfig.java)

---

### 메서드 직접 등록

> `registerMapping`에 `RequestMappingInfo`, 객체, `Method`를 넘기면 일반 클래스의 메서드를 주소에 연결한다.

`@GetMapping`이 내부에서 하는 일이다.

<br>

```java
Method method = RequestCustomHandler.class.getMethod("helloWorld");
RequestMappingInfo info = RequestMappingInfo.paths("/custom_03").methods(RequestMethod.GET).build();
handlerMapping.registerMapping(info, new RequestCustomHandler(), method);
```

<br>

- 예제 코드: [요청 매핑용 핸들러](../SB18HandlerMapping/src/main/java/com/example/demo/Handler/RequestCustomHandler.java), [이벤트 리스너](../SB18HandlerMapping/src/main/java/com/example/demo/Listener/MemoAddEventListener.java), [build.gradle](../SB18HandlerMapping/build.gradle)
