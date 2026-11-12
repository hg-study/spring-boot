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

> AOP(Aspect Oriented Programming, 관점 지향 프로그래밍)는 로깅, 트랜잭션, 보안 검사, 실행 시간 측정처럼 여러 곳에 반복되는 공통 기능(횡단 관심사)을 핵심 로직에서 분리해 한곳에 정의하는 방식이다. 메서드마다 시작과 끝에 로그 코드를 넣는 대신, 공통 기능을 한 클래스에 쓰고 적용할 대상만 지정하면 스프링이 대상 메서드가 호출될 때 그 코드를 끼워 넣는다. 이미 쓴 `@Transactional`도 AOP로 동작한다.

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

> `spring-boot-starter-aop`를 추가하면 AspectJ 어노테이션(`@Aspect`, `@Before`, `@Around` 등)과 프록시 생성 기능이 들어온다.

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

> `@Around`는 `ProceedingJoinPoint.proceed()`로 대상 메서드를 직접 실행한다. 실행 전후 처리, 반환값 변경, 대상 실행 여부 결정까지 할 수 있어서 가장 강력하다. 다만 `proceed()`의 결과를 반드시 반환해야 호출한 쪽이 값을 받는다. `@Before`와 `@After`에서는 `JoinPoint`로 호출된 메서드 이름과 인자를 얻는다.

---

### 포인트컷 표현식

> 가장 많이 쓰는 표현식은 `execution`이다. `execution(반환타입 패키지.클래스.메서드(매개변수))` 형태이며 `*`는 모든 것, `(..)`는 모든 매개변수를 뜻한다.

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

> 스프링은 대상 객체를 직접 쓰지 않고 프록시 객체로 감싸 Bean으로 등록한다. 서비스를 호출하면 프록시가 먼저 받아 Advice를 실행하고 대상 메서드를 호출한다. 그래서 같은 클래스 안에서 다른 메서드를 직접 호출(`this.method()`)하면 프록시를 거치지 않아 AOP가 적용되지 않는다. 또한 스프링 Bean으로 등록된 객체의 `public` 메서드에만 적용된다.

<br>

```
호출자 -> 프록시 -> (Before) -> 대상 메서드 -> (After) -> 프록시 -> 호출자
```

---

### 사용 예

> 서비스 패키지 전체의 메서드에 `@Around`를 적용해 실행 시간을 측정하고 반환값을 로그로 남긴다. `AopTestService`의 `run1`에는 `@Before`, `@After`, `@Around`가 모두 적용되고, `run2`에는 `@Around`만 적용된다. 테스트를 실행하면 콘솔 로그의 순서로 확인할 수 있다.

<br>

- 예제 코드: [로깅 Aspect](../SB14Aop/src/main/java/com/example/demo/Aop/LoggingAspect.java), [AOP 테스트 서비스](../SB14Aop/src/main/java/com/example/demo/Domain/Common/Service/AopTestService.java), [AOP 테스트](../SB14Aop/src/test/java/com/example/demo/Domain/Common/Service/AopTestServiceTest.java), [메모 서비스](../SB14Aop/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java), [메모 컨트롤러](../SB14Aop/src/main/java/com/example/demo/Controller/MemoController.java)
