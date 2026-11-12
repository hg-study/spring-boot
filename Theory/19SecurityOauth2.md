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

> OAuth2는 사용자의 비밀번호를 서비스가 받지 않고, 카카오, 네이버, 구글 같은 제공자(Provider)에게 로그인을 맡긴 뒤 허가된 정보만 받아 쓰는 인증 방식이다. 서비스는 비밀번호를 저장하지 않아도 되고, 사용자는 가입 없이 기존 계정으로 로그인한다. `spring-boot-starter-oauth2-client`를 추가하면 Spring Security가 흐름을 대부분 처리한다.

---

### 로그인 흐름

> 사용자가 `/oauth2/authorization/제공자이름` 링크를 누르면 Spring Security가 제공자의 로그인 화면으로 보낸다. 사용자가 로그인하고 동의하면 제공자가 등록해 둔 redirect-uri(`/login/oauth2/code/제공자이름`)로 인가 코드를 보낸다. 서버는 이 코드로 액세스 토큰을 받고(token-uri), 그 토큰으로 사용자 정보를 가져온다(user-info-uri). 이 방식을 Authorization Code Grant라고 한다.

<br>

```
사용자 -> /oauth2/authorization/kakao -> 카카오 로그인 -> redirect-uri(인가 코드)
       -> 서버가 토큰 요청 -> 사용자 정보 요청 -> 로그인 성공 처리
```

---

### 설정

> 제공자마다 `application.properties`에 client-id, client-secret(제공자 개발자 사이트에서 발급), redirect-uri, scope(요청할 정보 범위)를 지정한다. 구글처럼 Spring이 주소를 알고 있는 제공자는 id와 secret, scope만 쓰면 되고, 카카오와 네이버는 authorization-uri, token-uri, user-info-uri, user-name-attribute를 `provider` 설정으로 직접 써야 한다. 이 저장소의 client-id와 secret은 `YOUR_..._CLIENT_ID` 형태로 가려 두었으므로 본인이 발급받은 값으로 바꿔 쓰고, 실제 값은 저장소에 올리지 않는다.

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

> 제공자마다 사용자 정보의 응답 구조가 다르다. 카카오는 `id`, `properties`, `kakao_account`, 네이버는 `resultcode`, `message`, `response`, 구글은 `sub`, `name`, `email` 구조이다. 그래서 공통 규격 `OAuth2UserInfo`(이름, 이메일, 제공자, 제공자 번호, 속성)를 만들고 제공자별 구현 클래스가 각자의 구조를 읽어 같은 방식으로 꺼낼 수 있게 한다. `DefaultOAuth2UserService`를 상속해 `loadUser`를 재정의하면 로그인 성공 직후 제공자별로 정보를 읽고, 처음 접속한 사용자는 `제공자_제공자번호` 아이디로 DB에 회원으로 저장한다. 소셜 계정은 비밀번호로 로그인하지 않으므로 임의 값을 암호화해 저장했다.

<br>

- 예제 코드: [사용자 정보 규격](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/OAuth2UserInfo.java), [카카오](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/KakaoUserInfo.java), [네이버](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/NaverUserInfo.java), [구글](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/provider/GoogleUserInfo.java), [소셜 로그인 서비스](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetailsOauth2Service.java)

---

### PrincipalDetails 통합

> 폼 로그인은 `UserDetails`, 소셜 로그인은 `OAuth2User`가 인증 정보 타입이다. `PrincipalDetails`가 두 인터페이스를 모두 구현하면 어느 방식으로 로그인해도 컨트롤러에서 같은 타입으로 꺼낼 수 있다. 소셜 로그인 때 제공자가 준 속성은 `attributes` 필드에 담는다. 핸들러들은 `@Component`로 등록해 `SecurityConfig`에서 주입받아 사용하도록 바꿨다.

<br>

- 예제 코드: [로그인 사용자 정보](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetails.java), [사용자 조회 서비스](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/PrincipalDetailsService.java), [사용자 DTO](../SB19SecurityOauth2/src/main/java/com/example/demo/Domain/Common/Dtos/UserDTO.java), [로그인 성공](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/handler/CustomLoginSuccessHandler.java), [로그아웃 성공](../SB19SecurityOauth2/src/main/java/com/example/demo/Config/auth/handler/CustomLogoutSuccessHandler.java)

---

### 인증 정보 꺼내기

> 로그인한 사용자의 정보는 `SecurityContextHolder`의 `Authentication`에 보관된다. 컨트롤러 매개변수에 `@AuthenticationPrincipal`을 붙이거나, `SecurityContextHolder.getContext().getAuthentication().getPrincipal()`로 직접 꺼내 `PrincipalDetails`로 형변환한다. 로그아웃은 우리 서비스의 세션만 지우므로 제공자 쪽 로그인 상태까지 끊으려면 제공자의 로그아웃 주소로 이동시켜야 한다.

<br>

- 예제 코드: [사용자 컨트롤러](../SB19SecurityOauth2/src/main/java/com/example/demo/Controller/UserController.java), [일반 사용자 화면](../SB19SecurityOauth2/src/main/resources/templates/user.html)
