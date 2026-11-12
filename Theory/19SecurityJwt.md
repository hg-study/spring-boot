# Security Jwt

- [세션 방식과 토큰 방식](#세션-방식과-토큰-방식)
- [JWT 구조](#jwt-구조)
- [Access Token과 Refresh Token](#access-token과-refresh-token)
- [토큰 생성과 검증](#토큰-생성과-검증)
- [인증 필터](#인증-필터)
- [Security 설정](#security-설정)
- [보안 주의](#보안-주의)

<br>

---

### 세션 방식과 토큰 방식

> 세션 방식은 서버가 로그인 정보를 메모리에 저장하고 세션 ID로 사용자를 찾는다. 서버가 여러 대이면 세션을 공유해야 하는 부담이 있다. 토큰 방식은 서버가 로그인 정보를 저장하지 않고, 로그인 정보를 담아 서명한 토큰을 클라이언트에 주어 요청마다 받아 검증한다. 서버가 상태를 갖지 않아(Stateless) 서버를 늘리기 쉽다.

<br>

| 구분 | 세션 | JWT |
| --- | --- | --- |
| 저장 위치 | 서버 | 클라이언트(쿠키 등) |
| 서버 부담 | 사용자 수만큼 메모리 | 거의 없음 |
| 로그아웃, 강제 만료 | 쉬움 | 어려움(별도 저장소 필요) |

---

### JWT 구조

> JWT(JSON Web Token)는 `header.payload.signature` 세 부분을 점으로 이은 문자열이다. header는 알고리즘, payload는 사용자 이름과 권한 같은 정보(claim)와 만료 시간, signature는 서버의 비밀 키로 만든 서명이다. payload는 암호화가 아니라 인코딩이어서 누구나 읽을 수 있으므로 비밀번호 같은 민감 정보는 담지 않는다. 내용이 바뀌면 서명이 맞지 않아 위조를 알아챈다.

---

### Access Token과 Refresh Token

> Access Token은 서비스 이용 권한을 증명하는 짧은 수명의 토큰이고, Refresh Token은 Access Token이 만료되었을 때 새로 발급받기 위한 긴 수명의 토큰이다. Access Token이 탈취되어도 피해 시간이 짧도록 수명을 짧게 하고, 사용자는 Refresh Token으로 로그인 없이 계속 이용한다. 이 단계에서는 Refresh Token을 DB(`JwtToken` 테이블)에 저장한다.

<br>

- 예제 코드: [토큰 엔티티](../SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Entity/JwtToken.java), [토큰 Repository](../SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Repository/JwtTokenRepository.java), [토큰 정보](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/TokenInfo.java), [토큰 설정](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTProperties.java)

---

### 토큰 생성과 검증

> jjwt 라이브러리의 `Jwts.builder()`로 subject, 만료 시간, claim(`username`, `auth`)을 넣고 `signWith(key, HS256)`으로 서명해 만든다. 검증은 `Jwts.parser()...parseClaimsJws(token)`이며 서명이 틀리면 `SignatureException`, 만료되면 `ExpiredJwtException`이 발생한다. 서명 키는 `KeyGenerator`로 256비트 난수를 만들어 DB(`Signature` 테이블)에 저장하고, 서버를 다시 시작하면 같은 키를 읽어 쓴다. 키가 바뀌면 이전에 발급한 토큰이 모두 무효가 된다.

<br>

| 예외 | 의미 |
| --- | --- |
| `ExpiredJwtException` | 만료된 토큰 |
| `SecurityException` | 서명 불일치(변조 또는 다른 키) |
| `MalformedJwtException` | 토큰 형식 오류 |
| `UnsupportedJwtException` | 지원하지 않는 형식 |
| `IllegalArgumentException` | 비어 있는 토큰 |

<br>

- 예제 코드: [토큰 제공자](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTTokenProvider.java), [키 생성기](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/KeyGenerator.java), [서명 키 엔티티](../SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Entity/Signature.java), [서명 키 Repository](../SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Repository/SignatureRepository.java), [build.gradle](../SB19SecurityJwt/build.gradle)

---

### 인증 필터

> 로그인 성공 핸들러가 토큰을 만들어 Access Token을 쿠키로 내려 주고 Refresh Token은 DB에 저장한다. 이후 모든 요청은 `OncePerRequestFilter`를 상속한 `JWTAuthorizationFilter`가 먼저 받아 쿠키의 토큰을 검사한다. 토큰이 유효하면 `Authentication`을 `SecurityContext`에 넣어 로그인 상태로 만들고, 만료되었으면 DB의 Refresh Token을 확인해 유효하면 Access Token을 재발급한다. Refresh Token도 만료되면 쿠키와 DB 기록을 지운다. 로그아웃은 DB의 토큰 기록과 쿠키를 지운다.

<br>

- 예제 코드: [토큰 인증 필터](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTAuthorizationFilter.java), [로그인 성공](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java), [로그아웃](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutHandler.java), [로그아웃 성공](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)

---

### Security 설정

> 세션을 쓰지 않도록 `sessionCreationPolicy(STATELESS)`로 지정하고, 토큰 검사 필터를 `addFilterBefore(필터, LogoutFilter.class)`로 Security 필터 체인에 끼워 넣는다. 이렇게 하면 모든 요청에서 컨트롤러보다 먼저 토큰이 검사된다.

<br>

```java
http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
http.addFilterBefore(jwtAuthorizationFilter, LogoutFilter.class);
```

<br>

- 예제 코드: [보안 설정](../SB19SecurityJwt/src/main/java/com/example/demo/Config/SecurityConfig.java), [소셜 로그인 서비스](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/PrincipalDetailsOauth2Service.java), [application.properties](../SB19SecurityJwt/src/main/resources/application.properties)

---

### 보안 주의

> 토큰을 쿠키에 담을 때는 `HttpOnly`로 JavaScript가 읽지 못하게 막아 XSS로 훔치는 것을 방지하고, HTTPS 환경에서는 `Secure`도 지정한다. `Cookie.setMaxAge`는 초 단위인데 만료 시간 상수는 밀리초라서 1000으로 나누어 넘겨야 한다. 이 프로젝트에서는 이 단위 오류를 고쳤다. JWT는 한 번 발급하면 서버가 마음대로 취소하기 어렵기 때문에 수명을 짧게 하고, 로그아웃 시에는 Refresh Token을 서버 저장소에서 삭제해 재발급을 막는다.
