# Datasource

- [JDBC와 DataSource](#jdbc와-datasource)
- [커넥션 풀](#커넥션-풀)
- [의존성](#의존성)
- [DataSource 설정](#datasource-설정)
- [DAO와 CRUD](#dao와-crud)
- [계층 구조](#계층-구조)
- [테스트](#테스트)

<br>

---

### JDBC와 DataSource

> `DataSource`는 DB 연결을 만들어 주는 자바 표준 인터페이스다.

`DriverManager`로 요청마다 연결하면 느리다. 스프링은 `DataSource`를 Bean으로 만들어 주입하고 DAO가 연결을 빌려 쓴다.

---

### 커넥션 풀

> 커넥션 풀은 DB 연결을 미리 만들어 빌려 쓰고 반납받는 방식이다.

`close()`는 연결을 끊지 않고 풀에 반납한다.

<br>

| 구분 | HikariCP | Apache DBCP2 |
| --- | --- | --- |
| 위치 | Spring Boot 기본 풀 | 별도 의존성 추가 |
| 클래스 | `HikariDataSource` | `BasicDataSource` |
| 풀 크기 설정 | `setMaximumPoolSize` 등 | `setInitialSize`, `setMaxTotal`, `setMaxIdle`, `setMinIdle` |

---

### 의존성

> `spring-boot-starter-jdbc`에는 JDBC 지원과 HikariCP가 들어 있다.

드라이버는 `runtimeOnly 'com.mysql:mysql-connector-j'`, DBCP2는 `commons-dbcp2`를 추가한다. 이 단계부터 JSP 의존성을 빼고 Thymeleaf만 쓴다.

<br>

```groovy
implementation 'org.springframework.boot:spring-boot-starter-jdbc'
runtimeOnly 'com.mysql:mysql-connector-j'
implementation 'org.apache.commons:commons-dbcp2:2.14.0'
```

<br>

- 예제 코드: [build.gradle](../SB07Datasource/build.gradle)

---

### DataSource 설정

> `DataSource`는 설정 파일이나 `@Bean`으로 만든다.

| 방법 | 내용 |
| --- | --- |
| `application.properties` | `spring.datasource.*`를 적으면 HikariCP 자동 생성 |
| `@Configuration`의 `@Bean` | 코드로 직접 생성(이 프로젝트) |

비밀번호는 `YOUR_PASSWORD`를 본인 값으로 바꾼다.

<br>

```java
@Configuration
public class DataSourceConfig {
    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setJdbcUrl("jdbc:mysql://localhost:3306/testdb");
        dataSource.setUsername("root");
        dataSource.setPassword("YOUR_PASSWORD");
        return dataSource;
    }
}
```

<br>

<span style="color:brown">`HikariDataSource`는 `setJdbcUrl`, DBCP2의 `BasicDataSource`는 `setUrl`을 쓴다. 메서드 이름이 달라 혼동하기 쉽다.</span>

<br>

- 예제 코드: [DataSource 설정](../SB07Datasource/src/main/java/com/example/demo/Config/DataSourceConfig.java), [application.properties](../SB07Datasource/src/main/resources/application.properties), [스키마](../SB07Datasource/sql/schema.sql)

---

### DAO와 CRUD

> DAO는 DB 접근을 맡는 클래스이며 `@Repository`로 등록한다.

주입받은 `DataSource`에서 `try-with-resources`로 연결을 빌리고, 값은 `?`와 `setXxx`로 넣는다.

<br>

| 기능 | SQL | 메서드 |
| --- | --- | --- |
| 등록 | `insert` | `executeUpdate()` : 영향 행 수 |
| 목록, 단건 | `select` | `executeQuery()` : `ResultSet`을 순회해 DTO로 변환 |
| 수정 | `update` | `executeUpdate()` |
| 삭제 | `delete` | `executeUpdate()` |

<br>

```java
try (Connection conn = dataSource.getConnection();
     PreparedStatement pstmt = conn.prepareStatement("select * from tbl_memo where id=?")) {
    pstmt.setLong(1, id);
    try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) { ... }
    }
}
```

<br>

> `auto_increment`인 `id`에는 `null`을 넣는다. `insert into tbl_memo(title, writer, ...)`처럼 컬럼 이름을 적으면 순서가 바뀌어도 안전하다.

<br>

- 예제 코드: [메모 DAO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Daos/MemoDAO.java), [메모 DTO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java)

---

### 계층 구조

> Controller는 요청과 응답, DAO는 DB 접근을 맡는다.

저장 후에는 `redirect`하고 메시지는 `addFlashAttribute`로 전달한다. DB 예외는 `@ExceptionHandler`에서 처리한다.

<br>

```
브라우저 -> Controller -> DAO -> DataSource(풀) -> MySQL
                      <-     <-
```

<br>

- 예제 코드: [메모 컨트롤러](../SB07Datasource/src/main/java/com/example/demo/Controller/MemoController.java), [메모 목록 화면](../SB07Datasource/src/main/resources/templates/memo/list.html), [메모 입력 화면](../SB07Datasource/src/main/resources/templates/memo/add.html), [메모 수정 화면](../SB07Datasource/src/main/resources/templates/memo/update.html), [메모 오류 화면](../SB07Datasource/src/main/resources/templates/memo/error.html), [홈 화면](../SB07Datasource/src/main/resources/templates/index.html), [전체 오류 화면](../SB07Datasource/src/main/resources/templates/error/error3.html), [전역 예외 처리기](../SB07Datasource/src/main/java/com/example/demo/Controller/GlobalException/GlobalExceptionHandler.java), [홈 컨트롤러](../SB07Datasource/src/main/java/com/example/demo/Controller/HomeController.java), [시작 클래스](../SB07Datasource/src/main/java/com/example/demo/DemoApplication.java)

---

### 테스트

> `@SpringBootTest`로 컨테이너를 띄워 `DataSource`와 DAO를 실제 DB로 확인한다. MySQL에 `testdb`와 테이블(`sql/schema.sql`)이 필요하다.

<br>

<span style="color:brown">테스트 클래스의 이름이 main의 클래스와 같고 패키지도 같으면, 실행할 때 테스트 클래스가 main의 클래스를 덮어써서 Bean이 사라진다. 테스트 클래스는 `DataSourceTest`처럼 다른 이름으로 만든다.</span>

<br>

- 예제 코드: [DataSource 테스트](../SB07Datasource/src/test/java/com/example/demo/Config/DataSourceTest.java), [DAO 테스트](../SB07Datasource/src/test/java/com/example/demo/Domain/Common/Daos/MemoDAOTest.java)

---

### 연습문제

> 도서(Book) CRUD를 컨트롤러가 DAO를 직접 호출하는 구조로 만든다.

<br>

- 예제 코드: [도서 DAO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Daos/ExBookDAO.java), [도서 DTO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Dtos/BookDTO.java), [도서 컨트롤러](../SB07Datasource/src/main/java/com/example/demo/Controller/ExBookController.java), [도서 목록](../SB07Datasource/src/main/resources/templates/exbook/list.html), [도서 등록](../SB07Datasource/src/main/resources/templates/exbook/add.html), [도서 수정](../SB07Datasource/src/main/resources/templates/exbook/update.html)
