# Swagger UI

- [API 문서화](#api-문서화)
- [설정](#설정)
- [문서화 어노테이션](#문서화-어노테이션)

<br>

---

### API 문서화

> REST API를 만들면 프론트엔드 개발자가 주소, 요청 값, 응답 형식을 알아야 한다. springdoc-openapi는 컨트롤러를 분석해 OpenAPI 문서(JSON)를 자동으로 만들고, Swagger UI는 그 문서를 웹 화면으로 보여 주며 화면에서 바로 API를 호출해 볼 수 있게 한다(Try it out).

---

### 설정

> `springdoc-openapi-starter-webmvc-ui`를 추가하면 `/swagger-ui.html`과 `/v3/api-docs`가 열린다. `OpenAPI` Bean으로 문서의 제목, 설명, 버전, 연락처, 라이선스를 지정하고, `application.properties`의 `springdoc.*`로 경로와 정렬을 바꾼다.

<br>

- 예제 코드: [OpenAPI 설정](../SB23SwaggerUi/src/main/java/com/example/demo/config/OpenApiConfig.java), [application.properties](../SB23SwaggerUi/src/main/resources/application.properties), [build.gradle](../SB23SwaggerUi/build.gradle)

---

### 문서화 어노테이션

| 어노테이션 | 설명 |
| --- | --- |
| `@Tag` | 컨트롤러 단위 그룹 이름과 설명 |
| `@Operation` | API 하나의 요약과 설명 |
| `@ApiResponse` | 응답 코드별 설명 |
| `@Parameter` | 파라미터 설명과 예시 |
| `@Schema` | DTO 필드의 설명, 예시, 필수 여부 |

<br>

> `@NotBlank` 같은 검증 어노테이션은 문서에 제약 조건으로도 나타난다.

<br>

- 예제 코드: [사용자 컨트롤러](../SB23SwaggerUi/src/main/java/com/example/demo/controller/UserController.java), [사용자 DTO](../SB23SwaggerUi/src/main/java/com/example/demo/dto/UserDto.java)
