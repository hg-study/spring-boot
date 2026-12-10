# Security Oauth2

- [OAuth2와 소셜 로그인](#oauth2와-소셜-로그인)
- [로그인 흐름](#로그인-흐름)
- [설정](#설정)
- [사용자 정보 처리](#사용자-정보-처리)
- [PrincipalDetails 통합](#principaldetails-통합)
- [인증 정보 꺼내기](#인증-정보-꺼내기)

<br>

---

### OAuth2와 소셜 로그인

> OAuth2 로그인은 카카오, 네이버, 구글에 로그인을 맡기고 허용된 정보만 받는 방식이다.

`spring-boot-starter-oauth2-client`가 흐름을 처리한다.

---

### 로그인 흐름

> Authorization Code Grant 순서로 진행된다.

1. `/oauth2/authorization/제공자이름` 클릭
2. 제공자에서 로그인과 동의
3. `/login/oauth2/code/제공자이름`으로 인가 코드 전달
4. 코드로 토큰 발급(token-uri)
5. 토큰으로 사용자 정보 조회(user-info-uri)

<br>

```
사용자 -> /oauth2/authorization/kakao -> 카카오 로그인 -> redirect-uri(인가 코드)
       -> 서버가 토큰 요청 -> 사용자 정보 요청 -> 로그인 성공 처리
```

---

### 설정

> 제공자마다 client-id, client-secret, redirect-uri, scope를 설정한다.

카카오와 네이버는 `provider`에 authorization-uri, token-uri, user-info-uri, user-name-attribute도 쓴다. `YOUR_..._CLIENT_ID`는 발급받은 값으로 바꾼다.

<br>

```properties
spring.security.oauth2.client.registration.kakao.client-id=YOUR_KAKAO_CLIENT_ID
spring.security.oauth2.client.registration.kakao.redirect-uri=http://localhost:8080/login/oauth2/code/kakao
spring.security.oauth2.client.provider.kakao.user-info-uri=https://kapi.kakao.com/v2/user/me
```

<br>

- 예제 코드: [application.properties](../SB19SecurityOauth2/src/main/resources/application.properties), [build.gradle](../SB19SecurityOauth2/build.gradle), [보안 설정](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/SecurityConfig.java), [로그인 화면](../SB19SecurityOauth2/src/main/resources/templates/login.html)

---

### 사용자 정보 처리

> 제공자마다 다른 응답 구조를 `OAuth2UserInfo`로 통일한다.

| 제공자 | 응답 키 |
| --- | --- |
| 카카오 | `id`, `properties`, `kakao_account` |
| 네이버 | `resultcode`, `message`, `response` |
| 구글 | `sub`, `name`, `email` |

`loadUser`에서 처음 접속한 사용자를 `제공자_제공자번호`로 저장한다.

<br>

- 예제 코드: [사용자 정보 규격](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/OAuth2UserInfo.java), [카카오](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/KakaoUserInfo.java), [네이버](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/NaverUserInfo.java), [구글](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/GoogleUserInfo.java), [소셜 로그인 서비스](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetailsOauth2Service.java)

---

### PrincipalDetails 통합

> `PrincipalDetails`가 `UserDetails`와 `OAuth2User`를 모두 구현해 같은 타입으로 꺼낸다.

<br>

- 예제 코드: [로그인 사용자 정보](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetails.java), [사용자 조회 서비스](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetailsService.java), [사용자 DTO](../SB19SecurityOauth2/src/main/java/com/example/demo/Domain/Common/Dtos/UserDTO.java), [로그인 성공](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java), [로그아웃 성공](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)

---

### 인증 정보 꺼내기

> `@AuthenticationPrincipal`이나 `SecurityContextHolder`에서 사용자 정보를 꺼낸다.

제공자 쪽 로그인까지 끊으려면 제공자의 로그아웃 주소로 보낸다.

<br>

- 예제 코드: [사용자 컨트롤러](../SB19SecurityOauth2/src/main/java/com/example/demo/Controller/UserController.java), [일반 사용자 화면](../SB19SecurityOauth2/src/main/resources/templates/user.html)
