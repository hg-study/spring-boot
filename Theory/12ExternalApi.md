# External Api

- [외부 API 연동 방식](#외부-api-연동-방식)
- [RestTemplate](#resttemplate)
- [API 키 관리](#api-키-관리)
- [공공데이터와 날씨](#공공데이터와-날씨)
- [OAuth2 소셜 로그인 직접 구현](#oauth2-소셜-로그인-직접-구현)
- [결제와 본인인증](#결제와-본인인증)
- [문자와 메일](#문자와-메일)
- [푸시 알림 FCM](#푸시-알림-fcm)
- [지도와 주소](#지도와-주소)

<br>

---

### 외부 API 연동 방식

> 외부 서비스의 기능(날씨, 로그인, 결제, 문자)을 쓰려면 그 서비스가 공개한 HTTP API를 호출한다. 호출하는 방법은 두 가지이다. 서버가 `RestTemplate` 같은 HTTP 클라이언트로 직접 호출하는 방법과, 브라우저의 JavaScript SDK가 호출하고 서버는 결과를 검증하는 방법이다. 비밀 키가 필요한 호출은 반드시 서버에서 하고, 키가 노출되어도 되는 지도 같은 화면 기능만 JavaScript SDK에 맡긴다.

<br>

```
요청 주소와 파라미터 준비 -> 요청 헤더(인증 정보) 준비 -> 요청 본문 준비 -> 요청 -> 응답 변환
```

---

### RestTemplate

> `RestTemplate`은 스프링의 동기 HTTP 클라이언트이다. `exchange(주소, HttpMethod, HttpEntity, 응답타입)`으로 요청하고 응답을 객체로 변환해 받는다. `HttpEntity`는 헤더와 본문을 합친 요청 정보이다. 쿼리 스트링은 `UriComponentsBuilder`로 만들고 `encode()`로 한 번만 인코딩한다. 응답 JSON을 받을 클래스는 JSON 키 이름과 필드 이름을 같게 만들며, JSON to POJO 변환 사이트를 쓰면 편하다. 본문 형식이 `application/x-www-form-urlencoded`이면 `MultiValueMap`, JSON이면 `JSONObject`를 쓴다.

<br>

```java
HttpHeaders header = new HttpHeaders();
header.add("Authorization", "Bearer " + accessToken);
HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, header);
ResponseEntity<String> response = new RestTemplate().exchange(url, HttpMethod.POST, entity, String.class);
```

---

### API 키 관리

> 키와 시크릿은 코드에 적지 않고 설정 파일에서 `@Value("${이름}")`로 읽는다. 실제 값이 든 설정 파일(`application-dev.properties` 등)은 저장소에 올리지 않고 `.gitignore`에 넣는다. 이 저장소의 `application.properties`에는 `YOUR_...` 형태의 자리 표시자만 두었으므로 본인이 발급받은 값으로 채워야 동작한다. Firebase 서비스 계정 키(`firebase-adminsdk.json`)도 비밀 키라서 저장소에서 제외한다.

<br>

- 예제 코드: [application.properties](../SB12RestfulApi/src/main/resources/application.properties), [build.gradle](../SB12RestfulApi/build.gradle)

---

### 공공데이터와 날씨

> 공공데이터포털(data.go.kr)의 API는 서비스 키를 쿼리 스트링에 붙여 호출한다. 기상청 초단기실황(`OpenData01Controller`), 대구 버스 도착 정보(`OpenData02Controller`), 대구 돌발 상황(`OpenData03Controller`)을 호출했고, 응답 형식을 알 때는 클래스로, 모를 때는 `String`으로 받아 확인한다. OpenWeatherMap은 위도, 경도로 날씨를 조회하며, 화면과 서버를 분리한 비동기 구조에서는 `@ResponseBody`와 `@CrossOrigin`이 필요하다.

<br>

- 예제 코드: [기상청 날씨](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData01Controller.java), [버스 도착](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData02Controller.java), [돌발 상황](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData03Controller.java), [OpenWeatherMap](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C02OpenWeatherMap/OpenWeatherMapController.java), [날씨 화면](../SB12RestfulApi/src/main/resources/templates/OpenWeather/index.html)

---

### OAuth2 소셜 로그인 직접 구현

> 카카오, 네이버, 구글, GitHub 로그인은 모두 같은 Authorization Code 흐름이다. 1) 제공자의 인증 주소로 이동(client_id, redirect_uri) 2) 사용자가 동의하면 redirect_uri로 인가 코드(code)가 돌아옴 3) 코드와 client_secret으로 토큰 발급을 요청 4) 액세스 토큰을 `Authorization: Bearer` 헤더에 담아 사용자 정보를 요청한다. 제공자마다 주소, 파라미터 이름, 응답 구조가 다를 뿐이다. 카카오는 로그아웃 방식이 세 가지(토큰 만료, 연결 끊기, 계정 로그아웃)이고 카카오톡 메시지와 친구 API도 쓴다. 토큰을 컨트롤러 필드에 보관하는 것은 모든 사용자가 공유하게 되어 실습용이며, 실제 서비스는 세션에 보관한다. 이후 단계의 Spring Security OAuth2 Client는 이 흐름을 자동으로 처리한다.

<br>

- 예제 코드: [카카오 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoLoginController.java), [네이버 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C04Naver/NaverLoginController.java), [네이버 검색](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C04Naver/NaverSearchController.java), [구글 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleLoginController.java), [깃허브 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/GithubAPI/GithubLoginController.java), [카카오 결과 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/main.html), [카카오 메시지 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/message.html), [네이버 결과 화면](../SB12RestfulApi/src/main/resources/templates/Naver/main.html), [구글 결과 화면](../SB12RestfulApi/src/main/resources/templates/google/index.html)

---

### 결제와 본인인증

> 결제는 화면의 결제창(JavaScript SDK)에서 이뤄지고, 서버는 결제가 정말 완료되었는지 결제 대행사 서버에 다시 확인한다. 클라이언트가 보낸 금액을 그대로 믿으면 조작될 수 있기 때문이다. 카카오페이는 결제 준비(ready) 요청으로 받은 결제 화면 주소로 이동시키고 성공, 취소, 실패 주소로 돌아오게 한다. 포트원은 API 키로 액세스 토큰을 발급받아 결제 내역과 인증 결과를 조회하고 취소한다. 토스페이먼츠는 결제 승인과 조회 시 시크릿 키를 Basic 인증으로 보낸다(`base64(시크릿키 + ":")`).

<br>

- 예제 코드: [카카오페이](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoPayController.java), [포트원](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C06Portone/PortoneController.java), [토스페이먼츠](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C09TossPayments/TossPaymentsController.java), [포트원 화면](../SB12RestfulApi/src/main/resources/templates/Portone/index.html)

---

### 문자와 메일

> 솔라피(CoolSMS)는 요청마다 날짜와 임의 문자열(salt)을 비밀 키로 HMAC-SHA256 서명한 값을 `Authorization` 헤더에 담는 방식으로 인증한다. 메일은 `spring-boot-starter-mail`의 `JavaMailSender`로 보낸다. 구글 SMTP를 쓰려면 `spring.mail.*`에 Gmail 주소와 앱 비밀번호(계정 비밀번호가 아니라 구글 계정에서 따로 발급)를 지정한다.

<br>

- 예제 코드: [솔라피 문자](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C07CollSMS/CoolSmsController.java), [구글 메일](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleMailAPIController.java), [구글 캘린더](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleCalendarController.java), [캘린더 화면 컨트롤러](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/FullCalendarController.java), [캘린더 화면](../SB12RestfulApi/src/main/resources/templates/google/cal.html)

---

### 푸시 알림 FCM

> FCM은 구글의 푸시 알림 서비스이다. 브라우저가 알림 권한을 허용하면 Firebase JavaScript SDK가 기기 토큰을 발급하고, 서버가 이 토큰을 저장해 둔다. 알림을 보낼 때는 서버가 Firebase Admin SDK로 토큰과 제목, 내용을 지정해 전송한다. Admin SDK는 서비스 계정 키 JSON으로 초기화하며 이 파일은 비밀 키라서 저장소에 올리지 않는다. 웹 푸시는 HTTPS(또는 localhost)에서만 동작해서, 폰 같은 외부 기기로 테스트할 때는 cloudflared 임시 터널로 HTTPS 주소를 만들었다. 터널은 로컬 서버를 인터넷에 공개하므로 테스트에서만 쓴다.

<br>

- 예제 코드: [토큰 엔티티](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmToken.java), [토큰 Repository](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTokenRepository.java), [토큰 등록](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTokenController.java), [발송 서비스](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmService.java), [테스트 발송](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTestController.java), [Firebase 초기화](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FirebaseInitializer.java), [화면 컨트롤러](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmViewController.java), [터널](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTunnelController.java), [수신 화면](../SB12RestfulApi/src/main/resources/templates/fcm/receive.html), [발송 화면](../SB12RestfulApi/src/main/resources/templates/fcm/send.html)

---

### 지도와 주소

> 카카오 지도는 화면에서 JavaScript SDK(앱 키 필요)로 그리고, 서버는 화면만 열어 준다. 주소 검색은 카카오 로컬 API(`Authorization: KakaoAK REST키` 헤더)와 도로명주소 API(`confmKey` 쿼리 파라미터)를 호출했다. 카카오톡 채널 추가 버튼은 카카오 SDK가 만든다. `GeocoderMap` 폴더는 지도에 좌표를 표시하는 정적 웹 예제이며 지도 라이브러리(Leaflet) 파일이 함께 들어 있다.

<br>

- 예제 코드: [주소 검색](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/DaumAddress/AddressController.java), [카카오 지도](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoMapController.java), [카카오 채널](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoChannelController.java), [지도 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/map.html), [채널 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/channel.html), [지오코더 예제](../SB12RestfulApi/GeocoderMap/index.html)
