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

> Thymeleaf는 HTML의 `th:` 속성에 값을 채우는 서버 템플릿 엔진이다.

| 구분 | JSP | Thymeleaf |
| --- | --- | --- |
| 위치 | `src/main/webapp/WEB-INF/views` | `src/main/resources/templates` |
| 문법 | `${}`, `<c:forEach>` | `th:text`, `th:each` 속성 |
| 배포 | war 필요 | jar 가능 |
| 브라우저로 직접 열기 | 불가 | 화면 모양 확인 가능 |

---

### 의존성과 설정

> `spring-boot-starter-thymeleaf`를 추가한다.

JSP와 함께 쓰므로 `spring.thymeleaf.view-names=th/*`로 `th/`로 시작하는 뷰만 Thymeleaf가 처리한다. `cache=false`는 템플릿 수정이 바로 반영된다.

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

> `<html>`에 `xmlns:th="https://www.thymeleaf.org/"`를 선언하고 `th:text="${이름}"`으로 값을 출력한다.

DTO 필드는 `${dto.name}`으로 읽는다. 값이 없으면 태그 안의 기본 문구가 보인다.

<br>

```html
이름 : <span th:text="${name}"></span>
DTO.NAME : <span th:text="${dto.name}"></span>
```

---

### 반복문과 분기문

> 반복과 분기는 속성으로 쓴다.

| 속성 | 하는 일 |
| --- | --- |
| `th:each="항목:${컬렉션}"` | 반복 |
| `th:if` | 참이면 출력 |
| `th:unless` | 거짓이면 출력 |
| `th:block` | 태그 없이 속성만 적용 |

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

> `th:href="@{/경로(이름=값)}"`은 링크를 만든다.

컨텍스트 경로가 붙고 괄호 안은 쿼리 스트링이 된다.

<br>

```html
<a th:href="@{/param/p01(name=${name})}">이동</a>                 <!-- /param/p01?name=HongGilDong -->
<a th:href="@{/param/p06(name=${dto.name},age=${dto.age})}">이동</a>
```

<br>

- 예제 코드: [타임리프 화면](../SB06Thymeleaf/src/main/resources/templates/th/index.html)

---

### 조각 가져오기

> 헤더와 푸터처럼 반복되는 부분은 조각(fragment)으로 나눈다.

`th:fragment="이름"`을 붙이고 `th:insert="~{경로::이름}"`으로 가져온다.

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

> `th:inline="javascript"` 스크립트에서는 `[[ ${이름} ]]`로 서버 값을 넣는다. 객체는 JSON이 된다.

<br>

```html
<script th:inline="javascript">
    console.log( [[ ${name} ]] );
    console.log( [[ ${list} ]] );
</script>
```
