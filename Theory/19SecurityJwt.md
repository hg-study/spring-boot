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

> 세션 방식은 서버가 로그인 정보를 저장하고, 토큰 방식은 서명한 토큰을 클라이언트가 가진다.

토큰 방식은 서버에 상태가 없어(Stateless) 서버를 늘리기 쉽다.

<br>

| 구분 | 세션 | JWT |
| --- | --- | --- |
| 저장 위치 | 서버 | 클라이언트(쿠키 등) |
| 서버 부담 | 사용자 수만큼 메모리 | 거의 없음 |
| 로그아웃, 강제 만료 | 쉬움 | 어려움(별도 저장소 필요) |

---

### JWT 구조

> JWT는 `header.payload.signature`로 이은 문자열이다.

| 부분 | 내용 |
| --- | --- |
| header | 알고리즘 |
| payload | 사용자, 권한, 만료 시간 |
| signature | 비밀 키 서명 |

payload는 누구나 읽을 수 있어 비밀번호를 담지 않는다.

---

### Access Token과 Refresh Token

> Access Token은 짧은 이용 권한 토큰이고, Refresh Token은 재발급용 긴 토큰이다.

이 단계는 Refresh Token을 `JwtToken` 테이블에 저장한다.

<br>

- 예제 코드: [토큰 엔티티](../SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Entity/JwtToken.java), [토큰 Repository](../SB19SecurityJwt/src/main/java/com/example/demo/Domain/Common/Repository/JwtTokenRepository.java), [토큰 정보](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/TokenInfo.java), [토큰 설정](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTProperties.java)

---

### 토큰 생성과 검증

> `Jwts.builder()`로 만들고 `signWith(key, HS256)`으로 서명한다.

- 서명이 틀리면 `SignatureException`, 만료되면 `ExpiredJwtException`
- 키는 `Signature` 테이블에 저장해 서버를 다시 켜도 같은 키를 쓴다.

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

> 로그인하면 Access Token은 쿠키로, Refresh Token은 DB에 저장한다.

- `JWTAuthorizationFilter`가 쿠키 토큰을 검사해 `SecurityContext`에 넣는다.
- 만료되면 Refresh Token으로 재발급한다.
- 둘 다 만료되거나 로그아웃하면 쿠키와 DB 기록을 지운다.

<br>

- 예제 코드: [토큰 인증 필터](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/jwt/JWTAuthorizationFilter.java), [로그인 성공](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java), [로그아웃](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutHandler.java), [로그아웃 성공](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)

---

### Security 설정

> `STATELESS`로 지정하고 토큰 필터를 `addFilterBefore(필터, LogoutFilter.class)`로 넣는다.

<br>

```java
http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
http.addFilterBefore(jwtAuthorizationFilter, LogoutFilter.class);
```

<br>

- 예제 코드: [보안 설정](../SB19SecurityJwt/src/main/java/com/example/demo/Config/SecurityConfig.java), [소셜 로그인 서비스](../SB19SecurityJwt/src/main/java/com/example/demo/Config/auth/PrincipalDetailsOauth2Service.java), [application.properties](../SB19SecurityJwt/src/main/resources/application.properties)

---

### 보안 주의

> 토큰 쿠키에는 `HttpOnly`를, HTTPS에서는 `Secure`를 지정한다.

`setMaxAge`는 초 단위라 밀리초 상수는 1000으로 나눈다. 로그아웃하면 Refresh Token을 삭제한다.
