# Properties

- [설정 파일과 프로파일](#설정-파일과-프로파일)
- [값 읽는 방법](#값-읽는-방법)
- [비밀값 관리](#비밀값-관리)

<br>

---

### 설정 파일과 프로파일

> 프로파일은 dev, prod 같은 환경별로 설정을 나누는 기능이다.

공통 값은 `application.properties`, 환경 값은 `application-dev.properties`에 둔다. `spring.profiles.active`로 고르고 그 값이 공통 값을 덮어쓴다.

<br>

- 예제 코드: [공통 설정](../SB24Properties/src/main/resources/application.properties), [개발 설정](../SB24Properties/src/main/resources/application-dev.properties), [운영 설정](../SB24Properties/src/main/resources/application-prod.properties)

---

### 값 읽는 방법

> 설정 값은 세 가지 방법으로 읽는다.

| 방법 | 쓰는 경우 |
| --- | --- |
| `@Value("${db.url}")` | 값 하나 |
| `@ConfigurationProperties(prefix = "app.api")` | 관련 값 묶음, `@ConfigurationPropertiesScan` |
| `Environment` | 실행 환경 정보 |

<br>

- 예제 코드: [묶음 설정 클래스](../SB24Properties/src/main/java/com/example/demo/config/ApiProperties.java), [설정 확인 컨트롤러](../SB24Properties/src/main/java/com/example/demo/controller/ConfigController.java), [시작 클래스](../SB24Properties/src/main/java/com/example/demo/DemoApplication.java)

---

### 비밀값 관리

> 비밀값은 `${DB_PASSWORD:CHANGE_ME}`처럼 환경변수로 넣는다.

기본값은 더미로 두고 화면과 로그에는 마스킹한다.
