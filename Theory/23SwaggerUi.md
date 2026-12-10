# Swagger UI

- [API 문서화](#api-문서화)
- [설정](#설정)
- [문서화 어노테이션](#문서화-어노테이션)

<br>

---

### API 문서화

> Swagger UI는 API 문서를 보여 주고 화면에서 호출해 보는(Try it out) 도구다.

문서(OpenAPI JSON)는 springdoc-openapi가 컨트롤러를 분석해 만든다.

---

### 설정

> `springdoc-openapi-starter-webmvc-ui`를 추가하면 `/swagger-ui.html`, `/v3/api-docs`가 열린다.

`OpenAPI` Bean으로 제목과 설명을, `springdoc.*`로 경로와 정렬을 정한다.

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

> `@NotBlank` 같은 검증 어노테이션은 문서에 제약 조건으로 나온다.

<br>

- 예제 코드: [사용자 컨트롤러](../SB23SwaggerUi/src/main/java/com/example/demo/controller/UserController.java), [사용자 DTO](../SB23SwaggerUi/src/main/java/com/example/demo/dto/UserDto.java)
