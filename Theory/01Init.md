# Init

- [Spring Boot](#spring-boot)
- [프로젝트 생성](#프로젝트-생성)
- [IntelliJ 설정과 개발 도구](#intellij-설정과-개발-도구)
- [프로젝트 구조](#프로젝트-구조)
- [build.gradle](#buildgradle)
- [application.properties](#applicationproperties)
- [첫 컨트롤러와 JSP](#첫-컨트롤러와-jsp)

<br>

---

### Spring Boot

> Spring Boot는 스프링 프레임워크를 설정 없이 빠르게 시작하도록 만든 도구이다. 스프링만 쓰면 XML 설정과 서버 배포 설정이 많은데, Spring Boot는 자동 설정(Auto Configuration)으로 필요한 설정을 대신 채우고, 내장 Tomcat을 포함해서 `main` 메서드만 실행하면 웹 서버까지 뜬다.

<br>

| 구분 | Spring | Spring Boot |
| --- | --- | --- |
| 설정 | 직접 작성(XML, 자바) | 자동 설정, 필요한 것만 덮어씀 |
| 서버 | 외부 Tomcat에 배포 | 내장 Tomcat으로 바로 실행 |
| 의존성 | 라이브러리마다 버전 관리 | starter 하나로 묶음 관리 |

---

### 프로젝트 생성

> Spring Initializr(https://start.spring.io)에서 프로젝트를 만든다. 빌드 도구는 Gradle, 언어는 Java, Spring Boot 버전은 3.5.x를 고르고, Group은 `com.example`, Artifact는 `demo`로 한다. 패키징은 JSP를 쓰기 위해 `War`를 고르고, Java는 21을 쓴다. 의존성은 Spring Web과 Lombok을 추가한다. IntelliJ IDEA에서는 `New Project > Spring Initializr`로 같은 화면에서 만들 수 있다.

<br>

<span style="color:brown">Spring Boot 3부터는 Java 17 이상이 필요하고, 서블릿 패키지가 `javax`에서 `jakarta`로 바뀌었다.</span>

---

### IntelliJ 설정과 개발 도구

> IntelliJ IDEA에서 프로젝트를 열면 먼저 설정을 확인한다. `프로젝트 구조`에서 SDK와 언어 수준이 지정되어 있는지 보고, 설정의 Gradle 항목에서 빌드와 테스트 실행 주체를 IntelliJ IDEA로 지정하고 종속성의 외부 어노테이션 다운로드를 켠다. 설정에서 import를 자동으로 정리하는 옵션과 마우스 휠로 글꼴 크기를 바꾸는 옵션도 켜 두면 편하다. 압축 파일로 받은 프로젝트는 폴더에서 `idea .`를 실행해 열 수 있다.

<br>

| 도구 | 용도 |
| --- | --- |
| `Ctrl + Shift + T` | 클래스에서 JUnit 테스트 클래스 생성 |
| Spring Boot DevTools | 코드를 고치면 서버를 자동으로 다시 시작하고 화면 파일은 새로고침 없이 반영 |
| Postman | GET 외의 REST 요청(POST, PUT, DELETE)을 직접 보내 응답 확인 |

<br>

> 단계마다 필요한 의존성은 새 프로젝트를 만들 때 고르거나, 기존 `build.gradle`의 `dependencies`에 한 줄씩 복사해 추가한다. MyBatis는 `mybatis-spring-boot-starter`, JPA는 `spring-boot-starter-data-jpa`, 배치는 `spring-boot-starter-batch`, 커넥션 풀은 `commons-dbcp2`처럼 모듈 이름으로 구분한다. 추가한 뒤에는 Gradle을 새로고침해야 반영된다. 패키징을 `War`로 고르면 외장 톰캣에 배포하는 JSP용 구성이 되고, `Jar`는 톰캣이 내장된다.

---

### 프로젝트 구조

```
SB01Init
├─ build.gradle                    빌드 설정, 의존성
├─ settings.gradle                 프로젝트 이름
├─ gradlew, gradlew.bat, gradle/   Gradle Wrapper (Gradle을 따로 설치하지 않아도 실행)
└─ src
   ├─ main
   │  ├─ java/com/example/demo     자바 소스 (컨트롤러, DTO 등)
   │  ├─ resources                 설정 파일 (application.properties)
   │  └─ webapp/WEB-INF/views      JSP 화면
   └─ test/java                    테스트 코드
```

<br>

> `DemoApplication`에 붙은 `@SpringBootApplication`은 설정, 자동 설정, 컴포넌트 검색을 합친 어노테이션이다. 이 클래스가 있는 패키지(`com.example.demo`)와 그 아래 패키지에서 `@Controller`, `@Component` 같은 어노테이션이 붙은 클래스를 찾아 Bean으로 등록하므로, 다른 클래스는 반드시 이 패키지 아래에 둔다. `ServletInitializer`는 외부 Tomcat에 war로 배포할 때 쓰는 진입점이다.

<br>

- 예제 코드: [시작 클래스](../SB01Init/src/main/java/com/example/demo/DemoApplication.java), [war 초기화](../SB01Init/src/main/java/com/example/demo/ServletInitializer.java), [컨텍스트 테스트](../SB01Init/src/test/java/com/example/demo/DemoApplicationTests.java)

---

### build.gradle

> `build.gradle`은 프로젝트의 빌드 설정 파일이다. `plugins`에 Spring Boot와 war 플러그인을 선언하고, `dependencies`에 사용할 라이브러리를 적는다. `spring-boot-starter-web`은 웹 개발에 필요한 라이브러리(Spring MVC, 내장 Tomcat, Jackson)를 묶은 starter이다. JSP를 쓰려면 `tomcat-embed-jasper`와 JSTL 라이브러리를 추가해야 한다.

<br>

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    implementation 'org.apache.tomcat.embed:tomcat-embed-jasper:11.0.10'   // JSP 실행
}
```

<br>

- 예제 코드: [build.gradle](../SB01Init/build.gradle), [settings.gradle](../SB01Init/settings.gradle)

---

### application.properties

> `src/main/resources/application.properties`는 애플리케이션 설정 파일이다. 서버 포트(`server.port`), 문자셋 필터, JSP 뷰 위치 같은 값을 `키=값` 형태로 적는다. 포트를 정하지 않으면 8080을 사용한다.

<br>

```properties
server.port=8090
spring.mvc.view.prefix=/WEB-INF/views/
spring.mvc.view.suffix=.jsp
```

<br>

- 예제 코드: [application.properties](../SB01Init/src/main/resources/application.properties)

---

### 첫 컨트롤러와 JSP

> `@Controller`가 붙은 클래스는 요청을 받는 컨트롤러가 된다. `@GetMapping("/")` 메서드가 `/` 요청을 처리하고, 반환한 문자열 `"index"`에 `prefix`와 `suffix`가 붙어 `/WEB-INF/views/index.jsp`가 화면으로 보인다. 로그는 `System.out.println` 대신 Lombok의 `@Slf4j`가 만든 `log`를 사용한다.

<br>

```java
@Controller
@Slf4j
public class HomeController {
    @GetMapping("/")
    public String home() {
        log.info("GET /");
        return "index";        // /WEB-INF/views/index.jsp
    }
}
```

<br>

- 예제 코드: [홈 컨트롤러](../SB01Init/src/main/java/com/example/demo/Controller/HomeController.java), [홈 화면](../SB01Init/src/main/webapp/WEB-INF/views/index.jsp)
