# Properties

- [설정 파일과 프로파일](#설정-파일과-프로파일)
- [값 읽는 방법](#값-읽는-방법)
- [비밀값 관리](#비밀값-관리)

<br>

---

### 설정 파일과 프로파일

> 프로파일은 실행 환경(dev, prod)별로 설정을 나누는 기능이다. `application.properties`에는 공통 설정을 두고, `application-dev.properties`, `application-prod.properties`에 환경별 값(포트, DB, API 주소)을 둔다. `spring.profiles.active=prod`로 활성 프로파일을 지정하며, 실행할 때 `java -jar app.jar --spring.profiles.active=dev`로 바꿀 수 있다. 활성 프로파일의 값이 공통 설정을 덮어쓴다.

<br>

- 예제 코드: [공통 설정](../SB24Properties/src/main/resources/application.properties), [개발 설정](../SB24Properties/src/main/resources/application-dev.properties), [운영 설정](../SB24Properties/src/main/resources/application-prod.properties)

---

### 값 읽는 방법

> `@Value("${db.url}")`는 값 하나씩 주입한다. 관련 설정이 많으면 `@ConfigurationProperties(prefix = "app.api")` 클래스로 묶어 받는 것이 깔끔하며, 시작 클래스의 `@ConfigurationPropertiesScan`으로 자동 등록한다. `Environment`로는 활성 프로파일 같은 실행 환경 정보를 얻는다.

<br>

- 예제 코드: [묶음 설정 클래스](../SB24Properties/src/main/java/com/example/demo/config/ApiProperties.java), [설정 확인 컨트롤러](../SB24Properties/src/main/java/com/example/demo/controller/ConfigController.java), [시작 클래스](../SB24Properties/src/main/java/com/example/demo/DemoApplication.java)

---

### 비밀값 관리

> 비밀번호와 API 키를 설정 파일에 그대로 적어 저장소에 올리면 노출된다. 운영 설정은 `${DB_PASSWORD:CHANGE_ME}`처럼 환경변수로 주입하고 기본값은 안전한 더미로 둔다. 화면이나 로그에 보여 줄 때도 앞 몇 글자만 남기고 마스킹한다.
