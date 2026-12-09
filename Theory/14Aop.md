# Aop

- [AOP란](#aop란)
- [용어](#용어)
- [의존성](#의존성)
- [Advice 종류](#advice-종류)
- [포인트컷 표현식](#포인트컷-표현식)
- [동작 원리](#동작-원리)
- [사용 예](#사용-예)

<br>

---

### AOP란

> AOP는 로깅, 트랜잭션처럼 반복되는 공통 기능(횡단 관심사)을 분리해 한곳에 정의하는 방식이다.

적용 대상을 지정하면 호출할 때 스프링이 끼워 넣는다. `@Transactional`도 AOP다.

---

### 용어

| 용어 | 설명 |
| --- | --- |
| Aspect | 공통 기능을 담은 클래스 (`@Aspect`) |
| Advice | 공통 기능의 실제 코드와 실행 시점 (`@Before`, `@Around` 등) |
| Pointcut | Advice를 적용할 대상 메서드를 고르는 표현식 |
| JoinPoint | Advice가 끼어들 수 있는 지점. 스프링에서는 메서드 실행 |
| Target | 공통 기능이 적용되는 대상 객체 (예: 서비스) |
| Proxy | 대상을 감싸 호출을 가로채는 대리 객체 |

---

### 의존성

> `spring-boot-starter-aop`를 추가하면 AspectJ 어노테이션을 쓸 수 있다.

<br>

```groovy
implementation 'org.springframework.boot:spring-boot-starter-aop'
```

<br>

- 예제 코드: [build.gradle](../SB14Aop/build.gradle)

---

### Advice 종류

| 어노테이션 | 실행 시점 |
| --- | --- |
| `@Before` | 대상 메서드 실행 전 |
| `@After` | 대상 메서드 종료 후 (예외가 나도 실행, `finally`와 비슷) |
| `@AfterReturning` | 정상 종료되어 값을 반환한 뒤 |
| `@AfterThrowing` | 예외가 발생한 뒤 |
| `@Around` | 대상 메서드의 앞과 뒤를 모두 감쌈 |

<br>

> `@Around`는 `proceed()`로 대상 메서드를 직접 실행하고 결과를 반환해야 한다.

`@Before`, `@After`는 `JoinPoint`로 메서드 이름과 인자를 얻는다.

---

### 포인트컷 표현식

> `execution(반환타입 패키지.클래스.메서드(매개변수))` 형태이며 `*`는 모든 것, `(..)`는 모든 매개변수다.

<br>

```java
// AopTestService 의 run1 메서드 하나
@Before("execution(* com.example.demo.Domain.Common.Service.AopTestService.run1(..))")

// AopTestService 의 모든 메서드
@Before("execution(* com.example.demo.Domain.Common.Service.AopTestService.*(..))")

// Service 패키지 안 모든 클래스의 모든 메서드
@Around("execution(* com.example.demo.Domain.Common.Service.*.*(..))")
```

---

### 동작 원리

> 스프링은 대상 객체를 프록시로 감싸 Bean으로 등록한다.

같은 클래스에서 `this.method()`로 부르면 적용되지 않고, Bean의 `public` 메서드에만 적용된다.

<br>

```
호출자 -> 프록시 -> (Before) -> 대상 메서드 -> (After) -> 프록시 -> 호출자
```

---

### 사용 예

> 서비스 패키지에 `@Around`로 실행 시간과 반환값을 기록한다. `run1`에는 세 Advice, `run2`에는 `@Around`만 적용해 로그 순서를 확인한다.

<br>

- 예제 코드: [로깅 Aspect](../SB14Aop/src/main/java/com/example/demo/Aop/LoggingAspect.java), [AOP 테스트 서비스](../SB14Aop/src/main/java/com/example/demo/Domain/Common/Service/AopTestService.java), [AOP 테스트](../SB14Aop/src/test/java/com/example/demo/Domain/Common/Service/AopTestServiceTest.java), [메모 서비스](../SB14Aop/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java), [메모 컨트롤러](../SB14Aop/src/main/java/com/example/demo/Controller/MemoController.java)
