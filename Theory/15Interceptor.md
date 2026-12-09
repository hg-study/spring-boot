# Interceptor

- [요청 처리 흐름](#요청-처리-흐름)
- [서블릿 필터](#서블릿-필터)
- [인터셉터](#인터셉터)
- [필터, 인터셉터, AOP 비교](#필터-인터셉터-aop-비교)

<br>

---

### 요청 처리 흐름

> 공통 작업은 필터, 인터셉터, AOP 세 지점에 둘 수 있다.

| 지점 | 영역 |
| --- | --- |
| 필터 | 서블릿 컨테이너 |
| 인터셉터 | 스프링 MVC |
| AOP | 메서드 호출 |

<br>

```
요청 -> 필터 -> DispatcherServlet -> 인터셉터 preHandle -> 컨트롤러 -> 인터셉터 postHandle -> 뷰 렌더링 -> 인터셉터 afterCompletion -> 필터 -> 응답
```

---

### 서블릿 필터

> 서블릿 필터는 `DispatcherServlet` 전후에 실행된다.

`FilterRegistrationBean`으로 `addUrlPatterns`, `setOrder`(작을수록 먼저)를 정해 등록한다.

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

> 인터셉터는 `HandlerInterceptor`를 구현해 컨트롤러 전후에 끼어든다.

필터와 달리 실행될 handler와 `ModelAndView`를 다룰 수 있다.

<br>

| 메서드 | 실행 시점 | 용도 |
| --- | --- | --- |
| `preHandle` | 컨트롤러 실행 전 | `true`면 진행, `false`면 중단. 로그인 검사, 권한 확인 |
| `postHandle` | 컨트롤러 실행 후, 뷰 렌더링 전 | 화면에 전달할 값 추가 |
| `afterCompletion` | 뷰 렌더링까지 끝난 뒤 | 자원 정리, 예외 기록 (예외가 나도 실행) |

<br>

> `addInterceptors`에서 `addPathPatterns`, `excludePathPatterns`로 적용 주소를 정한다.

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
