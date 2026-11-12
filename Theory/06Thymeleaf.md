# Thymeleaf

- [Thymeleaf란](#thymeleaf란)
- [의존성과 설정](#의존성과-설정)
- [값 출력](#값-출력)
- [반복문과 분기문](#반복문과-분기문)
- [링크 표현식](#링크-표현식)
- [조각 가져오기](#조각-가져오기)
- [JavaScript에서 사용](#javascript에서-사용)

<br>

---

### Thymeleaf란

> Thymeleaf는 서버에서 HTML 템플릿에 값을 채워 화면을 만드는 템플릿 엔진이다. JSP와 달리 HTML 태그에 `th:` 속성을 붙이는 방식이라 템플릿 파일을 서버 없이 브라우저로 열어도 화면 모양을 볼 수 있다. Spring Boot가 공식 지원하며 JSP는 war 배포가 필요한 반면 Thymeleaf는 jar로도 실행할 수 있다.

<br>

| 구분 | JSP | Thymeleaf |
| --- | --- | --- |
| 위치 | `src/main/webapp/WEB-INF/views` | `src/main/resources/templates` |
| 문법 | `${}`, `<c:forEach>` | `th:text`, `th:each` 속성 |
| 배포 | war 필요 | jar 가능 |

---

### 의존성과 설정

> `spring-boot-starter-thymeleaf`를 추가한다. 이 프로젝트는 JSP와 Thymeleaf를 같이 쓰므로 `spring.thymeleaf.view-names=th/*`로 뷰 이름이 `th/`로 시작할 때만 Thymeleaf가 처리하게 했고, 나머지는 JSP가 처리한다. `cache=false`는 개발 중 템플릿을 고치면 바로 반영되게 한다.

<br>

```properties
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
spring.thymeleaf.view-names=th/*
spring.thymeleaf.cache=false
```

<br>

- 예제 코드: [build.gradle](../SB06Thymeleaf/build.gradle), [application.properties](../SB06Thymeleaf/src/main/resources/application.properties), [테스트 컨트롤러](../SB06Thymeleaf/src/main/java/com/example/demo/Controller/ThymeleafTestController.java)

---

### 값 출력

> HTML 문서 맨 위 `<html>` 태그에 `xmlns:th="https://www.thymeleaf.org/"`를 선언한다. `th:text="${이름}"`은 태그 안의 내용을 컨트롤러가 `Model`에 담은 값으로 바꾼다. DTO의 필드는 `${dto.name}`처럼 점으로 접근하며 getter가 호출된다. 값이 없을 때는 태그 안에 쓴 기본 문구가 그대로 보여서 디자이너가 만든 화면을 그대로 유지할 수 있다.

<br>

```html
이름 : <span th:text="${name}"></span>
DTO.NAME : <span th:text="${dto.name}"></span>
```

---

### 반복문과 분기문

> `th:each="항목:${컬렉션}"`은 컬렉션의 요소를 하나씩 꺼내며 반복한다. `th:if`는 조건이 참일 때, `th:unless`는 거짓일 때 해당 태그를 출력한다. `th:block`은 화면에 태그를 남기지 않고 속성만 적용할 때 쓴다.

<br>

```html
<th:block th:each="dto:${list}">
    <div th:text="${dto}"></div>
</th:block>

<th:block th:if="${isAuth}"><div>인증 완료!</div></th:block>
<th:block th:unless="${isAuth}"><div>인증 실패!</div></th:block>
```

---

### 링크 표현식

> `th:href="@{/경로(이름=값)}"`는 링크를 만든다. 컨텍스트 경로가 자동으로 붙고, 괄호 안의 `이름=값`이 쿼리 스트링(`?name=값`)으로 변환된다. 값은 `${}`로 `Model` 값을 넣을 수 있다.

<br>

```html
<a th:href="@{/param/p01(name=${name})}">이동</a>                 <!-- /param/p01?name=HongGilDong -->
<a th:href="@{/param/p06(name=${dto.name},age=${dto.age})}">이동</a>
```

<br>

- 예제 코드: [타임리프 화면](../SB06Thymeleaf/src/main/resources/templates/th/index.html)

---

### 조각 가져오기

> 헤더와 푸터처럼 여러 화면에 반복되는 부분을 조각(fragment)으로 따로 만든다. 조각 파일에서 가져올 태그에 `th:fragment="이름"`을 붙이고, 화면에서 `th:insert="~{경로::이름}"`으로 가져온다. 한 파일에 조각을 여러 개 둘 수 있다. 공통 레이아웃을 한 번만 고치면 모든 화면에 반영된다.

<br>

```html
<!-- header.html -->
<header th:fragment="headerFragment">...</header>

<!-- index.html -->
<th:block th:insert="~{th/fragments/header::headerFragment}" />
```

<br>

- 예제 코드: [헤더 조각](../SB06Thymeleaf/src/main/resources/templates/th/fragments/header.html), [푸터 조각](../SB06Thymeleaf/src/main/resources/templates/th/fragments/footer.html)

---

### JavaScript에서 사용

> 스크립트 태그에 `th:inline="javascript"`를 붙이면 `[[ ${이름} ]]`로 서버의 값을 JavaScript 값으로 바꿔 넣는다. 문자열은 따옴표가 붙고 객체는 JSON으로 변환된다.

<br>

```html
<script th:inline="javascript">
    console.log( [[ ${name} ]] );
    console.log( [[ ${list} ]] );
</script>
```
