# Handler Mapping

- [요청 처리 구성 요소](#요청-처리-구성-요소)
- [HandlerMapping 종류](#handlermapping-종류)
- [사용자 정의 핸들러](#사용자-정의-핸들러)
- [메서드를 직접 주소에 등록](#메서드를-직접-주소에-등록)

<br>

---

### 요청 처리 구성 요소

> Spring MVC에서 모든 요청은 `DispatcherServlet`이 받는다. 이 서블릿은 직접 일을 하지 않고, 요청에 맞는 핸들러를 찾는 `HandlerMapping`, 찾은 핸들러를 실행하는 `HandlerAdapter`, 결과 뷰 이름을 화면으로 바꾸는 `ViewResolver`에 일을 맡긴다. 핸들러는 요청을 실제로 처리하는 객체로, 평소에 쓰는 `@Controller`의 메서드도 핸들러이다.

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

> 여러 HandlerMapping이 있으면 `order` 값이 작은 것부터 요청에 맞는 핸들러를 찾는다. 먼저 찾은 매핑이 요청을 처리한다.

---

### 사용자 정의 핸들러

> `Controller` 인터페이스(옛 방식)를 구현하면 어노테이션 없이 핸들러를 만들 수 있다. `handleRequest`에서 `ModelAndView`를 반환한다. 이 핸들러를 `BeanNameUrlHandlerMapping`으로 주소에 연결하려면 Bean 이름을 주소(`/custom_01`)로 지정하고, `SimpleUrlHandlerMapping`으로 연결하려면 주소와 핸들러를 담은 Map을 `setUrlMap`에 넘긴다.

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

### 메서드를 직접 주소에 등록

> `RequestMappingHandlerMapping`의 `registerMapping`에 요청 조건(`RequestMappingInfo`), 핸들러 객체, 실행할 `Method`를 넘기면 어노테이션이 없는 일반 클래스의 메서드를 주소에 연결할 수 있다. 리플렉션으로 메서드를 고른다. `@GetMapping`이 내부에서 하는 일을 코드로 직접 한 것이며, 애플리케이션 시작 시 컨트롤러 메서드를 찾아 등록하는 과정을 이해하는 데 도움이 된다.

<br>

```java
Method method = RequestCustomHandler.class.getMethod("helloWorld");
RequestMappingInfo info = RequestMappingInfo.paths("/custom_03").methods(RequestMethod.GET).build();
handlerMapping.registerMapping(info, new RequestCustomHandler(), method);
```

<br>

- 예제 코드: [요청 매핑용 핸들러](../SB18HandlerMapping/src/main/java/com/example/demo/Handler/RequestCustomHandler.java), [이벤트 리스너](../SB18HandlerMapping/src/main/java/com/example/demo/Listener/MemoAddEventListener.java), [build.gradle](../SB18HandlerMapping/build.gradle)
