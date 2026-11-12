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

> 인증(Authentication)은 로그인한 사람이 누구인지 확인하는 단계이고, 인가(Authorization)는 인증된 사람이 그 자원에 접근할 권한이 있는지 확인하는 단계이다. Spring Security는 이 둘을 처리하는 보안 프레임워크이며 `spring-boot-starter-security`를 추가하면 모든 주소가 로그인을 요구하도록 바뀐다.

---

### Spring Security 동작 방식

> Spring Security는 서블릿 필터 묶음으로 동작한다. 요청이 컨트롤러에 닿기 전에 필터들이 차례로 로그인 여부와 권한을 검사한다. 로그인에 성공하면 사용자 정보(`Authentication`)가 세션에 저장되어 이후 요청에서 재사용된다. 개발자는 필터를 직접 만들지 않고 `SecurityFilterChain` Bean으로 규칙만 정의한다.

---

### SecurityFilterChain 설정

> `@EnableWebSecurity` 설정 클래스에서 `HttpSecurity`로 주소별 접근 규칙, 로그인과 로그아웃, 예외 처리를 정의한다. 규칙은 위에서부터 차례로 적용되므로 구체적인 규칙을 먼저, `anyRequest()`를 마지막에 둔다.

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

> DB에 저장된 회원으로 로그인하려면 두 클래스를 만든다. `UserDetails`를 구현한 클래스(`PrincipalDetails`)는 Security가 쓰는 사용자 정보 규격으로, 아이디, 비밀번호, 권한 목록과 계정 상태를 돌려준다. `UserDetailsService`를 구현한 클래스는 로그인할 때 입력한 아이디로 DB에서 사용자를 찾아 `UserDetails`로 돌려주며, 없으면 `UsernameNotFoundException`을 던진다. 비밀번호 비교는 Security가 자동으로 한다. 권한은 `ROLE_USER,ROLE_ADMIN`처럼 쉼표로 저장해 `GrantedAuthority` 목록으로 바꾼다.

<br>

- 예제 코드: [로그인 사용자 정보](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/PrincipalDetails.java), [사용자 조회 서비스](../SB19SecurityInit/src/main/java/com/example/demo/Config/auth/PrincipalDetailsService.java), [사용자 엔티티](../SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Entity/User.java), [사용자 DTO](../SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Dtos/UserDTO.java), [사용자 Repository](../SB19SecurityInit/src/main/java/com/example/demo/Domain/Common/Repository/UserRepository.java)

---

### 비밀번호 암호화

> 비밀번호는 평문으로 저장하지 않고 `PasswordEncoder`로 암호화해 저장한다. `BCryptPasswordEncoder`는 같은 비밀번호도 매번 다른 해시를 만들고(솔트) 되돌릴 수 없다. 로그인할 때는 Security가 입력값을 같은 방식으로 비교한다. 메모리에 임시 계정을 만들 때 쓰는 `{noop}` 접두어는 암호화하지 않았다는 표시이며 실습에서만 쓴다.

---

### 핸들러

> 로그인과 로그아웃, 예외 상황마다 동작을 직접 정할 수 있다.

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
