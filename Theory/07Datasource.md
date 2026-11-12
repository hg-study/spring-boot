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

> JDBC는 자바에서 DB에 접속하는 표준 API이다. 순수 JDBC는 `DriverManager.getConnection`으로 요청마다 연결을 새로 만들고 닫아서 느리다. `DataSource`는 DB 연결(Connection)을 만들어 주는 표준 인터페이스이며, 스프링은 이 객체를 Bean으로 만들어 필요한 곳에 주입한다. DAO는 `DataSource`에서 연결을 빌려 SQL을 실행한다.

---

### 커넥션 풀

> 커넥션 풀은 DB 연결을 미리 여러 개 만들어 두고 요청이 오면 빌려주고, 다 쓴 연결은 반납받아 재사용하는 방식이다. 연결을 만드는 비용이 줄고 동시에 열리는 연결 수도 제한할 수 있다. `Connection.close()`는 실제 연결을 끊는 것이 아니라 풀로 반납하는 동작이다.

<br>

| 구분 | HikariCP | Apache DBCP2 |
| --- | --- | --- |
| 위치 | Spring Boot 기본 풀 | 별도 의존성 추가 |
| 클래스 | `HikariDataSource` | `BasicDataSource` |
| 풀 크기 설정 | `setMaximumPoolSize` 등 | `setInitialSize`, `setMaxTotal`, `setMaxIdle`, `setMinIdle` |

---

### 의존성

> `spring-boot-starter-jdbc`가 JDBC 지원과 HikariCP를 가져온다. DB 드라이버는 실행할 때만 필요해서 `runtimeOnly 'com.mysql:mysql-connector-j'`로 추가한다. DBCP2를 쓰려면 `commons-dbcp2`를 따로 추가한다. 이 단계부터는 화면을 Thymeleaf로만 만들어서 JSP 관련 의존성(`war`, `tomcat-embed-jasper`)을 뺐다.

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

> DataSource를 만드는 방법은 두 가지이다. 첫째, `application.properties`에 `spring.datasource.url`, `driver-class-name`, `username`, `password`를 적으면 Spring Boot가 HikariCP DataSource를 자동으로 만든다. 둘째, `@Configuration` 클래스에서 `@Bean` 메서드로 직접 만든다. 이 프로젝트는 둘째 방식을 써서 DB 주소와 계정이 코드에 보이므로, 비밀번호는 실제 값 대신 `YOUR_PASSWORD`로 가려 두었다.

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

> DAO(Data Access Object)는 DB 접근을 전담하는 클래스이며 `@Repository`를 붙여 Bean으로 등록한다. `@Autowired`로 `DataSource`를 주입받고, 메서드마다 `try-with-resources`로 연결을 빌려 SQL을 실행한다. 블록이 끝나면 `Connection`, `PreparedStatement`, `ResultSet`이 자동으로 닫힌다. SQL의 값은 `?`로 두고 `setXxx`로 바인딩해서 SQL 인젝션을 막는다.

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

> `id`가 `auto_increment`이면 `insert`에서 `null`을 넣어 DB가 번호를 붙이게 한다. 컬럼이 많을 때는 `insert into tbl_memo(title, writer, ...) values(...)`처럼 컬럼 이름을 적어야 컬럼 순서가 바뀌어도 안전하다.

<br>

- 예제 코드: [메모 DAO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Daos/MemoDAO.java), [메모 DTO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java)

---

### 계층 구조

> 요청 처리를 역할별 계층으로 나눈다. Controller는 요청과 응답을, DAO는 DB 접근을 맡는다. 저장 후에는 `redirect`로 목록에 보내고 결과 메시지는 `RedirectAttributes.addFlashAttribute`로 한 번만 전달한다. 컨트롤러 안에 `@ExceptionHandler`를 두면 DB 예외를 그 컨트롤러에서 처리해 오류 화면으로 보낼 수 있다.

<br>

```
브라우저 -> Controller -> DAO -> DataSource(풀) -> MySQL
                      <-     <-
```

<br>

- 예제 코드: [메모 컨트롤러](../SB07Datasource/src/main/java/com/example/demo/Controller/MemoController.java), [메모 목록 화면](../SB07Datasource/src/main/resources/templates/memo/list.html), [메모 입력 화면](../SB07Datasource/src/main/resources/templates/memo/add.html), [메모 수정 화면](../SB07Datasource/src/main/resources/templates/memo/update.html), [메모 오류 화면](../SB07Datasource/src/main/resources/templates/memo/error.html), [홈 화면](../SB07Datasource/src/main/resources/templates/index.html), [전체 오류 화면](../SB07Datasource/src/main/resources/templates/error/error3.html), [전역 예외 처리기](../SB07Datasource/src/main/java/com/example/demo/Controller/GlobalException/GlobalExceptionHandler.java), [홈 컨트롤러](../SB07Datasource/src/main/java/com/example/demo/Controller/HomeController.java), [시작 클래스](../SB07Datasource/src/main/java/com/example/demo/DemoApplication.java)

---

### 테스트

> `@SpringBootTest`로 스프링 컨테이너를 띄우고 `DataSource`나 DAO를 주입받아 실제 DB에 접속해 확인한다. `assertNotNull`은 대상이 `null`이면 테스트를 실패로 처리한다. 테스트를 실행하려면 MySQL에 `testdb`와 테이블이 있어야 한다(`sql/schema.sql`).

<br>

<span style="color:brown">테스트 클래스의 이름이 main의 클래스와 같고 패키지도 같으면, 실행할 때 테스트 클래스가 main의 클래스를 덮어써서 Bean이 사라진다. 테스트 클래스는 `DataSourceTest`처럼 다른 이름으로 만든다.</span>

<br>

- 예제 코드: [DataSource 테스트](../SB07Datasource/src/test/java/com/example/demo/Config/DataSourceTest.java), [DAO 테스트](../SB07Datasource/src/test/java/com/example/demo/Domain/Common/Daos/MemoDAOTest.java)

---

### 연습문제

> 도서(Book) 테이블의 CRUD 전체를 Service 없이 컨트롤러가 DAO를 직접 호출하는 구조로 구현했다. 목록, 등록 폼과 처리, 수정 폼과 처리, 삭제 순서이다.

<br>

- 예제 코드: [도서 DAO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Daos/ExBookDAO.java), [도서 DTO](../SB07Datasource/src/main/java/com/example/demo/Domain/Common/Dtos/BookDTO.java), [도서 컨트롤러](../SB07Datasource/src/main/java/com/example/demo/Controller/ExBookController.java), [도서 목록](../SB07Datasource/src/main/resources/templates/exbook/list.html), [도서 등록](../SB07Datasource/src/main/resources/templates/exbook/add.html), [도서 수정](../SB07Datasource/src/main/resources/templates/exbook/update.html)
