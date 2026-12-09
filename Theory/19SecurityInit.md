# Security Init

- [인증과 인가](#인증과-인가)
- [Spring Security 동작 방식](#spring-security-동작-방식)
- [SecurityFilterChain 설정](#securityfilterchain-설정)
- [DB 사용자 로그인](#db-사용자-로그인)
- [비밀번호 암호화](#비밀번호-암호화)
- [핸들러](#핸들러)

<br>

---

### 인증과 인가

> 인증은 누구인지 확인하는 것이고, 인가는 접근 권한이 있는지 확인하는 것이다.

`spring-boot-starter-security`를 추가하면 모든 주소가 로그인을 요구한다.

---

### Spring Security 동작 방식

> Spring Security는 서블릿 필터들로 동작한다.

로그인하면 `Authentication`이 세션에 저장되고, 규칙은 `SecurityFilterChain` Bean으로 정한다.

---

### SecurityFilterChain 설정

> `@EnableWebSecurity` 설정에서 `HttpSecurity`로 접근 규칙, 로그인, 로그아웃을 정한다.

규칙은 위에서부터 적용되므로 `anyRequest()`를 마지막에 둔다.

<br>

| 설정 | 설명 |
| --- | --- |
| `permitAll()` | 누구나 접근 |
| `authenticated()` | 로그인한 사용자만 |
| `hasRole("ADMIN")`, `hasAnyRole(...)` | 해당 권한이 있어야 함. 내부적으로 `ROLE_` 접두어가 붙어 `ROLE_ADMIN`과 비교 |
| `csrf.disable()` | CSRF 방어 끔. 켜 두면 POST 요청마다 CSRF 토큰이 필요 |

<br>

```java
http.authorizeHttpRequests(auth -> {
    auth.requestMatchers("/", "/join", "/login").permitAll();
    auth.requestMatchers("/user").hasAnyRole("USER", "ADMIN");
    auth.requestMatchers("/admin").hasAnyRole("ADMIN");
    auth.anyRequest().authenticated();
});
http.formLogin(login -> login.loginPage("/login").permitAll());
```

<br>

- 예제 코드: [보안 설정](../SB19SecurityInit/src/main/java/com/example/demo/Config/SecurityConfig.java), [build.gradle](../SB19SecurityInit/build.gradle), [사용자 컨트롤러](../SB19SecurityInit/src/main/java/com/example/demo/Controller/UserController.java), [로그인 화면](../SB19SecurityInit/src/main/resources/templates/login.html), [회원가입 화면](../SB19SecurityInit/src/main/resources/templates/join.html), [일반 사용자 화면](../SB19SecurityInit/src/main/resources/templates/user.html), [매니저 화면](../SB19SecurityInit/src/main/resources/templates/manager.html), [관리자 화면](../SB19SecurityInit/src/main/resources/templates/admin.html), [홈 화면](../SB19SecurityInit/src/main/resources/templates/index.html)

---

### DB 사용자 로그인

> DB 회원으로 로그인하려면 두 클래스를 만든다.

| 클래스 | 역할 |
| --- | --- |
| `PrincipalDetails`(`UserDetails`) | 아이디, 비밀번호, 권한, 계정 상태 |
| `UserDetailsService` 구현 | 아이디로 DB 조회, 없으면 `UsernameNotFoundException` |

비밀번호 비교는 Security가 하고, 권한은 `ROLE_USER,ROLE_ADMIN`처럼 저장한다.

<br>

- 예제 코드: [로그인 사용자 정보](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/PrincipalDetails.java), [사용자 조회 서비스](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/PrincipalDetailsService.java), [사용자 엔티티](../SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Entity/User.java), [사용자 DTO](../SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Dtos/UserDTO.java), [사용자 Repository](../SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Repository/UserRepository.java)

---

### 비밀번호 암호화

> 비밀번호는 `BCryptPasswordEncoder`로 암호화해 저장한다.

같은 비밀번호도 해시가 매번 다르며 되돌릴 수 없다. `{noop}`은 암호화하지 않는 실습용 표시다.

---

### 핸들러

> 로그인, 로그아웃, 예외 상황의 동작을 핸들러로 정한다.

<br>

| 핸들러 | 실행 시점 |
| --- | --- |
| `AuthenticationSuccessHandler` | 로그인 성공. 권한에 따라 이동 화면을 나눔 |
| `AuthenticationFailureHandler` | 로그인 실패(아이디 없음, 비밀번호 불일치) |
| `LogoutHandler` | 로그아웃 처리 자체. 세션 정리 |
| `LogoutSuccessHandler` | 로그아웃 후 이동 |
| `AuthenticationEntryPoint` | 로그인하지 않고 보호된 주소에 접근 |
| `AccessDeniedHandler` | 로그인은 했지만 권한 부족 |

<br>

- 예제 코드: [로그인 성공](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java), [로그인 실패](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLoginFailureHandler.java), [로그아웃](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutHandler.java), [로그아웃 성공](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java), [인증 진입점](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomAuthenticationEntryPoint.java), [접근 거부](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/handler/CustomAccessDeniedHandler.java)
