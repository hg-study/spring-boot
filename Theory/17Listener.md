# Listener

- [이벤트와 리스너](#이벤트와-리스너)
- [기본 제공 이벤트](#기본-제공-이벤트)
- [사용자 정의 이벤트](#사용자-정의-이벤트)
- [서블릿 리스너와 비교](#서블릿-리스너와-비교)

<br>

---

### 이벤트와 리스너

> 스프링 컨테이너 안에서 어떤 일이 일어났음을 알리는 신호가 이벤트이고, 그 이벤트가 발행되면 자동으로 실행되는 객체가 리스너이다. 발행하는 쪽(서비스)은 누가 듣는지 몰라도 되므로 두 코드가 느슨하게 연결된다. 메모를 등록한 뒤 알림 보내기, 로그 남기기 같은 후속 작업을 서비스 코드에 직접 쓰지 않고 리스너로 분리할 수 있다.

---

### 기본 제공 이벤트

> 스프링은 컨테이너의 상태 변화와 웹 요청 처리에 대한 이벤트를 기본으로 발행한다. `ApplicationListener<이벤트 타입>`을 구현하고 `onApplicationEvent`를 작성한 뒤 Bean으로 등록하면 그 이벤트를 받는다.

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

> 직접 이벤트를 만들려면 `ApplicationEvent`를 상속한 클래스에 필요한 데이터를 담는다. 서비스에서 `ApplicationEventPublisher`를 주입받아 `publishEvent`로 발행하면, 같은 이벤트 타입을 받는 리스너가 호출된다. 이 예제는 메모를 등록할 때 `MemoAddEvent`를 발행하고 `MemoAddEventListener`가 받아 출력한다.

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

> 어노테이션 방식도 있다. 리스너 클래스를 만들지 않고 Bean의 메서드에 `@EventListener`를 붙이면 매개변수 타입의 이벤트를 받는다. `@TransactionalEventListener`는 트랜잭션이 commit된 뒤에만 받을 때 쓴다.

<br>

- 예제 코드: [메모 등록 이벤트](../SB17Listener/src/main/java/com/example/demo/Listener/MemoAddEvent.java), [메모 등록 리스너](../SB17Listener/src/main/java/com/example/demo/Listener/MemoAddEventListener.java), [메모 서비스 구현](../SB17Listener/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java), [인터셉터](../SB17Listener/src/main/java/com/example/demo/Interceptor/MemoInterceptor.java), [필터](../SB17Listener/src/main/java/com/example/demo/Filter/MemoFilter.java), [필터 등록](../SB17Listener/src/main/java/com/example/demo/Config/FilterConfig.java), [build.gradle](../SB17Listener/build.gradle)

---

### 서블릿 리스너와 비교

| 구분 | 서블릿 리스너 | 스프링 이벤트 리스너 |
| --- | --- | --- |
| 대상 | 서블릿 컨테이너의 생성, 소멸, 속성 변경 | 스프링 컨테이너와 사용자 정의 이벤트 |
| 선언 | `@WebListener`, `ServletContextListener` 등 | `ApplicationListener<이벤트>`, `@EventListener` |
| 발행 | 컨테이너가 자동 | 컨테이너 또는 `publishEvent`로 직접 |
