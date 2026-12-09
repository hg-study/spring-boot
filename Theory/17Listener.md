# Listener

- [이벤트와 리스너](#이벤트와-리스너)
- [기본 제공 이벤트](#기본-제공-이벤트)
- [사용자 정의 이벤트](#사용자-정의-이벤트)
- [서블릿 리스너와 비교](#서블릿-리스너와-비교)

<br>

---

### 이벤트와 리스너

> 이벤트는 일이 일어났다는 신호이고, 리스너는 그 이벤트에 반응해 실행되는 객체다.

알림, 로그 같은 후속 작업을 서비스 코드에서 분리한다.

---

### 기본 제공 이벤트

> `ApplicationListener<이벤트 타입>`을 구현한 Bean이 스프링의 기본 이벤트를 받는다.

<br>

| 이벤트 | 발행 시점 |
| --- | --- |
| `ContextRefreshedEvent` | 컨테이너의 모든 Bean이 만들어지고 초기화를 마쳤을 때 |
| `ContextClosedEvent` | 컨테이너가 종료될 때 |
| `RequestHandledEvent` | 웹 요청 하나의 처리가 끝날 때마다 |

<br>

- 예제 코드: [컨텍스트 갱신 리스너](../SB17Listener/src/main/java/com/example/demo/Listener/C01CustomContextRefreshedListener.java), [요청 처리 완료 리스너](../SB17Listener/src/main/java/com/example/demo/Listener/C02RequestHandledEventListener.java), [웹 MVC 설정](../SB17Listener/src/main/java/com/example/demo/Config/WebMvcConfig.java)

---

### 사용자 정의 이벤트

> `ApplicationEvent`를 상속해 이벤트를 만들고 `publishEvent`로 발행한다.

메모를 등록하면 `MemoAddEvent`가 발행되고 `MemoAddEventListener`가 출력한다.

<br>

```java
// 발행
applicationEventPublisher.publishEvent(new MemoAddEvent(this, memoDTO));

// 수신
public class MemoAddEventListener implements ApplicationListener<MemoAddEvent> {
    public void onApplicationEvent(MemoAddEvent event) { ... }
}
```

<br>

> `@EventListener` 메서드는 매개변수 타입의 이벤트를 받는다. `@TransactionalEventListener`는 commit 뒤에 받는다.

<br>

- 예제 코드: [메모 등록 이벤트](../SB17Listener/src/main/java/com/example/demo/Listener/MemoAddEvent.java), [메모 등록 리스너](../SB17Listener/src/main/java/com/example/demo/Listener/MemoAddEventListener.java), [메모 서비스 구현](../SB17Listener/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java), [인터셉터](../SB17Listener/src/main/java/com/example/demo/Interceptor/MemoInterceptor.java), [필터](../SB17Listener/src/main/java/com/example/demo/Filter/MemoFilter.java), [필터 등록](../SB17Listener/src/main/java/com/example/demo/Config/FilterConfig.java), [build.gradle](../SB17Listener/build.gradle)

---

### 서블릿 리스너와 비교

| 구분 | 서블릿 리스너 | 스프링 이벤트 리스너 |
| --- | --- | --- |
| 대상 | 서블릿 컨테이너의 생성, 소멸, 속성 변경 | 스프링 컨테이너와 사용자 정의 이벤트 |
| 선언 | `@WebListener`, `ServletContextListener` 등 | `ApplicationListener<이벤트>`, `@EventListener` |
| 발행 | 컨테이너가 자동 | 컨테이너 또는 `publishEvent`로 직접 |
