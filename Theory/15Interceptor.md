# Interceptor

- [요청 처리 흐름과 끼어들 수 있는 지점](#요청-처리-흐름과-끼어들-수-있는-지점)
- [서블릿 필터](#서블릿-필터)
- [인터셉터](#인터셉터)
- [필터, 인터셉터, AOP 비교](#필터-인터셉터-aop-비교)

<br>

---

### 요청 처리 흐름과 끼어들 수 있는 지점

> 요청이 들어와 응답이 나갈 때까지 여러 지점에서 공통 작업을 끼워 넣을 수 있다. 서블릿 컨테이너 영역에서는 필터가, 스프링 MVC 영역에서는 인터셉터가, 서비스 메서드 호출 영역에서는 AOP가 동작한다. 로그인 검사, 로그 기록, 실행 시간 측정, 문자셋 설정 같은 공통 작업을 컨트롤러마다 반복하지 않고 한곳에 모으는 방법이다.

<br>

```
요청 -> 필터 -> DispatcherServlet -> 인터셉터 preHandle -> 컨트롤러 -> 인터셉터 postHandle -> 뷰 렌더링 -> 인터셉터 afterCompletion -> 필터 -> 응답
```

---

### 서블릿 필터

> `jakarta.servlet.Filter`를 구현한 서블릿 필터는 요청이 `DispatcherServlet`에 도달하기 전과 응답이 나간 뒤에 실행된다. `chain.doFilter()`의 앞은 요청 전, 뒤는 응답 후 코드이다. Spring Boot에서는 `FilterRegistrationBean`으로 필터 객체, 적용할 주소 패턴(`addUrlPatterns`), 실행 순서(`setOrder`, 작을수록 먼저)를 정해 등록한다.

<br>

```java
@Bean
public FilterRegistrationBean<MemoFilter> memoFilter() {
    FilterRegistrationBean<MemoFilter> bean = new FilterRegistrationBean<>();
    bean.setFilter(new MemoFilter());
    bean.addUrlPatterns("/memo/*");
    bean.setOrder(1);
    return bean;
}
```

<br>

- 예제 코드: [메모 필터](../SB15Interceptor/src/main/java/com/example/demo/Filter/MemoFilter.java), [필터 등록 설정](../SB15Interceptor/src/main/java/com/example/demo/Config/FilterConfig.java)

---

### 인터셉터

> 인터셉터는 스프링 MVC 안에서 컨트롤러 실행 전후에 끼어드는 객체이며 `HandlerInterceptor`를 구현한다. 필터와 달리 어떤 컨트롤러 메서드(handler)가 실행될지 알 수 있고 `ModelAndView`도 다룰 수 있다. 메서드는 세 가지이다.

<br>

| 메서드 | 실행 시점 | 용도 |
| --- | --- | --- |
| `preHandle` | 컨트롤러 실행 전 | `true`면 진행, `false`면 중단. 로그인 검사, 권한 확인 |
| `postHandle` | 컨트롤러 실행 후, 뷰 렌더링 전 | 화면에 전달할 값 추가 |
| `afterCompletion` | 뷰 렌더링까지 끝난 뒤 | 자원 정리, 예외 기록 (예외가 나도 실행) |

<br>

> 인터셉터는 `WebMvcConfigurer`의 `addInterceptors`에서 `addPathPatterns`로 적용할 주소를, `excludePathPatterns`로 제외할 주소(정적 자원)를 정해 등록한다.

<br>

```java
@Override
public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(memoInterceptor)
            .addPathPatterns("/memo/**")
            .excludePathPatterns("/resources/css/**", "/resources/js/**");
}
```

<br>

- 예제 코드: [메모 인터셉터](../SB15Interceptor/src/main/java/com/example/demo/Interceptor/MemoInterceptor.java), [웹 MVC 설정](../SB15Interceptor/src/main/java/com/example/demo/Config/WebMvcConfig.java), [메모 컨트롤러](../SB15Interceptor/src/main/java/com/example/demo/Controller/MemoController.java), [build.gradle](../SB15Interceptor/build.gradle)

---

### 필터, 인터셉터, AOP 비교

| 구분 | 필터 | 인터셉터 | AOP |
| --- | --- | --- | --- |
| 영역 | 서블릿 컨테이너 | 스프링 MVC | 스프링 Bean 메서드 |
| 대상 | 모든 요청 | 컨트롤러 요청 | 지정한 메서드(주로 서비스) |
| 알 수 있는 정보 | 요청, 응답 | 요청, 응답, handler, 모델 | 메서드 이름, 인자, 반환값 |
| 용도 | 문자셋, 보안, 로그 | 로그인 검사, 권한, 공통 모델 | 로깅, 트랜잭션, 성능 측정 |
| 실행 순서 | 가장 먼저(바깥) | 그 다음 | 가장 안쪽 |
