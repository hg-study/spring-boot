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

> 외부 서비스 기능은 공개된 HTTP API를 호출해 쓴다.

| 호출 위치 | 맡기는 것 |
| --- | --- |
| 서버(`RestTemplate`) | 비밀 키가 필요한 호출, 결과 검증 |
| 브라우저(JavaScript SDK) | 지도 같은 화면 기능 |

<br>

```
요청 주소와 파라미터 준비 -> 요청 헤더(인증 정보) 준비 -> 요청 본문 준비 -> 요청 -> 응답 변환
```

---

### RestTemplate

> `RestTemplate`은 스프링의 동기 HTTP 클라이언트다.

- `exchange(주소, HttpMethod, HttpEntity, 응답타입)`으로 요청한다.
- 쿼리 스트링은 `UriComponentsBuilder`로 만들고 `encode()`는 한 번만 한다.
- 응답 클래스의 필드는 JSON 키와 같게 만든다.
- 폼 형식 본문은 `MultiValueMap`, JSON은 `JSONObject`를 쓴다.

<br>

```java
HttpHeaders header = new HttpHeaders();
header.add("Authorization", "Bearer " + accessToken);
HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, header);
ResponseEntity<String> response = new RestTemplate().exchange(url, HttpMethod.POST, entity, String.class);
```

---

### API 키 관리

> 키와 시크릿은 설정 파일에 두고 `@Value("${이름}")`로 읽는다.

실제 값이 든 파일과 `firebase-adminsdk.json`은 `.gitignore`에 넣는다. `YOUR_...` 자리에는 발급받은 값을 채운다.

<br>

- 예제 코드: [application.properties](../SB12RestfulApi/src/main/resources/application.properties), [build.gradle](../SB12RestfulApi/build.gradle)

---

### 공공데이터와 날씨

> 공공데이터포털 API는 서비스 키를 쿼리 스트링에 붙여 호출한다.

| 컨트롤러 | 데이터 |
| --- | --- |
| `OpenData01Controller` | 기상청 초단기실황 |
| `OpenData02Controller` | 대구 버스 도착 정보 |
| `OpenData03Controller` | 대구 돌발 상황 |

OpenWeatherMap은 위도, 경도로 조회한다. 화면과 서버가 분리되면 `@ResponseBody`, `@CrossOrigin`이 필요하다.

<br>

- 예제 코드: [기상청 날씨](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData01Controller.java), [버스 도착](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData02Controller.java), [돌발 상황](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C01OpenData/OpenData03Controller.java), [OpenWeatherMap](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C02OpenWeatherMap/OpenWeatherMapController.java), [날씨 화면](../SB12RestfulApi/src/main/resources/templates/OpenWeather/index.html)

---

### OAuth2 소셜 로그인 직접 구현

> 카카오, 네이버, 구글, GitHub 로그인은 Authorization Code 흐름이다.

1. 인증 주소로 이동(client_id, redirect_uri)
2. 동의하면 redirect_uri로 code 전달
3. code와 client_secret으로 토큰 요청
4. `Authorization: Bearer` 헤더로 사용자 정보 요청

카카오 로그아웃은 토큰 만료, 연결 끊기, 계정 로그아웃 세 가지다. 실습은 토큰을 컨트롤러 필드에 두지만 실제 서비스는 세션에 둔다.

<br>

- 예제 코드: [카카오 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoLoginController.java), [네이버 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C04Naver/NaverLoginController.java), [네이버 검색](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C04Naver/NaverSearchController.java), [구글 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleLoginController.java), [깃허브 로그인](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/GithubAPI/GithubLoginController.java), [카카오 결과 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/main.html), [카카오 메시지 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/message.html), [네이버 결과 화면](../SB12RestfulApi/src/main/resources/templates/Naver/main.html), [구글 결과 화면](../SB12RestfulApi/src/main/resources/templates/google/index.html)

---

### 결제와 본인인증

> 결제는 화면의 결제창에서 하고, 서버가 결제 대행사에 완료 여부를 다시 확인한다.

| 서비스 | 서버가 하는 일 |
| --- | --- |
| 카카오페이 | ready 요청 후 결제 화면으로 이동 |
| 포트원 | 액세스 토큰으로 조회와 취소 |
| 토스페이먼츠 | 시크릿 키 Basic 인증(`base64(시크릿키 + ":")`) |

<br>

- 예제 코드: [카카오페이](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoPayController.java), [포트원](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C06Portone/PortoneController.java), [토스페이먼츠](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C09TossPayments/TossPaymentsController.java), [포트원 화면](../SB12RestfulApi/src/main/resources/templates/Portone/index.html)

---

### 문자와 메일

> 문자는 솔라피(CoolSMS), 메일은 `JavaMailSender`로 보낸다.

솔라피는 날짜와 salt를 HMAC-SHA256으로 서명해 `Authorization`에 담는다. 구글 SMTP는 `spring.mail.*`에 Gmail 주소와 앱 비밀번호를 넣는다.

<br>

- 예제 코드: [솔라피 문자](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C07CollSMS/CoolSmsController.java), [구글 메일](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleMailAPIController.java), [구글 캘린더](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/GoogleCalendarController.java), [캘린더 화면 컨트롤러](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C05Google/FullCalendarController.java), [캘린더 화면](../SB12RestfulApi/src/main/resources/templates/google/cal.html)

---

### 푸시 알림 FCM

> FCM은 구글의 푸시 알림 서비스다.

1. 브라우저가 알림을 허용하면 SDK가 기기 토큰 발급
2. 서버가 토큰 저장
3. Admin SDK(서비스 계정 키)로 알림 전송

웹 푸시는 HTTPS나 localhost에서만 동작한다. 폰 테스트는 cloudflared 임시 터널을 썼다.

<br>

- 예제 코드: [토큰 엔티티](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmToken.java), [토큰 Repository](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTokenRepository.java), [토큰 등록](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTokenController.java), [발송 서비스](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmService.java), [테스트 발송](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTestController.java), [Firebase 초기화](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FirebaseInitializer.java), [화면 컨트롤러](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmViewController.java), [터널](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C08FCM/FcmTunnelController.java), [수신 화면](../SB12RestfulApi/src/main/resources/templates/fcm/receive.html), [발송 화면](../SB12RestfulApi/src/main/resources/templates/fcm/send.html)

---

### 지도와 주소

> 카카오 지도는 JavaScript SDK로 그리고, 주소 검색은 서버에서 API를 호출한다.

| API | 인증 |
| --- | --- |
| 카카오 로컬 | `Authorization: KakaoAK REST키` |
| 도로명주소 | `confmKey` 파라미터 |

`GeocoderMap`은 Leaflet으로 좌표를 표시하는 정적 예제다.

<br>

- 예제 코드: [주소 검색](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/DaumAddress/AddressController.java), [카카오 지도](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoMapController.java), [카카오 채널](../SB12RestfulApi/src/main/java/com/example/demo/ExternalApi/C03Kakao/KakaoChannelController.java), [지도 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/map.html), [채널 화면](../SB12RestfulApi/src/main/resources/templates/Kakao/channel.html), [지오코더 예제](../SB12RestfulApi/GeocoderMap/index.html)
