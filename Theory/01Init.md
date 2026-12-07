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

> Spring Boot는 스프링 프레임워크를 복잡한 설정 없이 시작하게 해 주는 도구다.

자동 설정(Auto Configuration)이 필요한 설정을 채우고, 내장 Tomcat이 있어 `main` 메서드를 실행하면 웹 서버가 뜬다.

<br>

| 구분 | Spring | Spring Boot |
| --- | --- | --- |
| 설정 | 직접 작성(XML, 자바) | 자동 설정, 필요한 것만 덮어씀 |
| 서버 | 외부 Tomcat에 배포 | 내장 Tomcat으로 바로 실행 |
| 의존성 | 라이브러리마다 버전 관리 | starter 하나로 묶음 관리 |

---

### 프로젝트 생성

> [Spring Initializr](https://start.spring.io)에서 프로젝트를 만든다.

| 항목 | 값 |
| --- | --- |
| 빌드 도구 | Gradle |
| 언어 | Java 21 |
| Spring Boot | 3.5.x |
| Group / Artifact | `com.example` / `demo` |
| 패키징 | `War`(JSP 사용) |
| 의존성 | Spring Web, Lombok |

IntelliJ에서는 `New Project > Spring Initializr`가 같은 화면이다.

<br>

<span style="color:brown">Spring Boot 3부터는 Java 17 이상이 필요하고, 서블릿 패키지가 `javax`에서 `jakarta`로 바뀌었다.</span>

---

### IntelliJ 설정과 개발 도구

> IntelliJ IDEA에서 프로젝트를 열면 아래 설정을 확인한다.

- `프로젝트 구조`에서 SDK와 언어 수준 지정
- Gradle 설정에서 빌드와 테스트 실행 주체를 IntelliJ IDEA로 지정, 외부 어노테이션 다운로드 켜기
- import 자동 정리, 마우스 휠 글꼴 크기 변경 켜기
- 압축 파일로 받은 프로젝트는 폴더에서 `idea .`로 열기

<br>

| 도구 | 용도 |
| --- | --- |
| `Ctrl + Shift + T` | 클래스에서 JUnit 테스트 클래스 생성 |
| Spring Boot DevTools | 코드를 고치면 서버를 자동으로 다시 시작하고 화면 파일은 새로고침 없이 반영 |
| Postman | GET 외의 REST 요청(POST, PUT, DELETE)을 직접 보내 응답 확인 |

<br>

> 의존성은 프로젝트를 만들 때 고르거나 `build.gradle`의 `dependencies`에 추가한다.

| 기능 | 의존성 |
| --- | --- |
| MyBatis | `mybatis-spring-boot-starter` |
| JPA | `spring-boot-starter-data-jpa` |
| 배치 | `spring-boot-starter-batch` |
| 커넥션 풀 | `commons-dbcp2` |

추가한 뒤 Gradle을 새로고침한다. `War`는 외장 톰캣 배포(JSP)용이고 `Jar`는 톰캣을 내장한다.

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

> `@SpringBootApplication`은 설정, 자동 설정, 컴포넌트 검색을 합친 어노테이션이다.

이 클래스가 있는 패키지(`com.example.demo`)와 그 아래에서 Bean을 찾으므로 다른 클래스도 여기에 둔다. `ServletInitializer`는 외부 Tomcat에 war로 배포할 때의 진입점이다.

<br>

- 예제 코드: [시작 클래스](../SB01Init/src/main/java/com/example/demo/DemoApplication.java), [war 초기화](../SB01Init/src/main/java/com/example/demo/ServletInitializer.java), [컨텍스트 테스트](../SB01Init/src/test/java/com/example/demo/DemoApplicationTests.java)

---

### build.gradle

> `build.gradle`은 빌드 설정 파일이다.

- `plugins`에 Spring Boot와 war 플러그인, `dependencies`에 라이브러리를 적는다.
- `spring-boot-starter-web`에는 Spring MVC, 내장 Tomcat, Jackson이 들어 있다.
- JSP는 `tomcat-embed-jasper`와 JSTL을 추가한다.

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

> `application.properties`는 `키=값`으로 쓰는 애플리케이션 설정 파일이다.

서버 포트(`server.port`, 기본 8080), 문자셋 필터, JSP 뷰 위치 등을 정한다.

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

> `@Controller` 클래스는 요청을 받는다.

`@GetMapping("/")`이 `"index"`를 반환하면 `prefix`, `suffix`가 붙어 `/WEB-INF/views/index.jsp`가 보인다. 로그는 `@Slf4j`의 `log`로 남긴다.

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
