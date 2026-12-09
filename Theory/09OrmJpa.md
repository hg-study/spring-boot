# ORM JPA

- [ORM과 JPA](#orm과-jpa)
- [의존성과 설정](#의존성과-설정)
- [엔티티 매핑](#엔티티-매핑)
- [Repository와 기본 CRUD](#repository와-기본-crud)
- [쿼리 메서드](#쿼리-메서드)
- [JPQL](#jpql)
- [페이징](#페이징)
- [연관관계 매핑](#연관관계-매핑)
- [연습문제](#연습문제)

<br>

---

### ORM과 JPA

> ORM은 객체와 테이블을 연결해 SQL을 대신 만들어 주는 기술이다.

| 이름 | 역할 |
| --- | --- |
| JPA | 자바 ORM 표준 인터페이스 |
| Hibernate | JPA 구현체 |
| Spring Data JPA | Repository로 CRUD 제공 |

<br>

| 구분 | MyBatis | JPA |
| --- | --- | --- |
| SQL | 직접 작성 | 객체 조작으로 자동 생성 |
| 매핑 | 결과를 DTO로 변환 | 엔티티와 테이블을 1:1 매핑 |
| 강점 | 복잡한 쿼리, SQL 제어 | 단순 CRUD 생산성, 객체 중심 설계 |

---

### 의존성과 설정

> `spring-boot-starter-data-jpa`를 추가한다.

| `ddl-auto` | 동작 |
| --- | --- |
| `none` | 사용 안 함 |
| `validate` | 검증만 |
| `update` | 바뀐 부분 수정 |
| `create` | 시작할 때마다 새로 생성 |

`show_sql`은 SQL을 콘솔에 보여 준다. 이 단계는 `JPAConfig`로 직접 설정한다.

<br>

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

<br>

<span style="color:brown">운영 DB에서 `create`나 `update`는 테이블을 지우거나 의도하지 않게 바꿀 수 있다. 개발 단계에서만 쓰고 운영에서는 `none`이나 `validate`를 쓴다.</span>

<br>

- 예제 코드: [JPA 설정](../SB09OrmJpa/src/main/java/com/example/demo/Config/JPAConfig.java), [build.gradle](../SB09OrmJpa/build.gradle), [application.properties](../SB09OrmJpa/src/main/resources/application.properties), [스키마 SQL](../SB09OrmJpa/src/main/resources/schema.sql), [데이터 SQL](../SB09OrmJpa/src/main/resources/data.sql), [DataSource 설정](../SB09OrmJpa/src/main/java/com/example/demo/Config/DataSourceConfig.java), [DataSource 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Config/DataSourceTest.java)

---

### 엔티티 매핑

> 엔티티는 테이블과 매핑되는 클래스다.

- `@Entity`, `@Id`, 기본 생성자가 필요하다.
- `@Table(name)`, `@Column`(`length`, `nullable`)으로 속성을 정한다.
- `GenerationType.IDENTITY`는 `auto_increment`다.
- `camelCase` 필드는 `snake_case` 컬럼이 된다.

<br>

```java
@Entity
@Table(name = "memo")
public class Memo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 100, nullable = false)
    private String writer;
}
```

<br>

- 예제 코드: [메모 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/Memo.java), [도서 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/Book.java), [회원 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/User.java)

---

### Repository와 기본 CRUD

> `JpaRepository<엔티티, 기본키 타입>`을 상속하면 CRUD 메서드가 생긴다.

`save`는 새 데이터면 `insert`, 있으면 `update`다. `findById`는 `Optional`을 돌려준다.

<br>

| 메서드 | 설명 |
| --- | --- |
| `save(entity)` | 저장 또는 수정. 저장 후 반환값(같은 객체)에 id가 채워짐 |
| `findById(id)` | 한 건 조회, `Optional` |
| `findAll()` | 전체 조회 |
| `deleteById(id)` | 삭제 |
| `count()` | 개수 |

<br>

- 예제 코드: [메모 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/MemoRepository.java), [메모 컨트롤러](../SB09OrmJpa/src/main/java/com/example/demo/Controller/MemoController.java), [메모 Repository 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/MemoRepositoryTest.java), [메모 목록 화면](../SB09OrmJpa/src/main/resources/templates/memo/list.html), [메모 수정 화면](../SB09OrmJpa/src/main/resources/templates/memo/update.html), [전체 오류 화면](../SB09OrmJpa/src/main/resources/templates/error/error3.html)

---

### 쿼리 메서드

> 쿼리 메서드는 메서드 이름으로 쿼리를 만든다.

| 키워드 | 의미 |
| --- | --- |
| `findBy필드` | 일치 조회 |
| `And`, `Or` | 조건 연결 |
| `Contains`, `StartingWith` | `like` |
| `Between`, `OrderBy필드Asc` | 범위, 정렬 |
| `countBy`, `deleteBy` | 개수, 삭제 |

<br>

```java
List<Book> findByBookName(String bookName);
List<Book> findByBookNameAndPublisher(String bookName, String publisher);
List<Book> findByBookNameContains(String keyword);
int countByBookName(String bookName);
```

<br>

- 예제 코드: [도서 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/BookRepository.java), [도서 Repository 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/BookRepositoryTest.java)

---

### JPQL

> JPQL은 엔티티와 필드 이름으로 쓰는 쿼리이며 `@Query`에 작성한다.

파라미터는 `?1`이나 `:role`(`@Param`)로 받는다.

<br>

```java
@Query("SELECT u FROM User as u where u.role=:role")
List<User> selectAllByRole_2(@Param("role") String r);
```

<br>

- 예제 코드: [회원 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/UserRepository.java), [회원 Repository 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/UserRepositoryTest.java)

---

### 페이징

> 페이징은 목록을 한 페이지씩 가져온다.

`PageRequest.of(번호, 건수, 정렬)`을 `findAll`에 넘기면 `Page`가 온다. 번호는 0부터이고 화면의 번호 블럭은 전체 페이지 수로 계산한다.

<br>

```java
Pageable pageable = PageRequest.of(pageNo, amount, Sort.by("id").descending());
Page<Memo> page = memoRepository.findAll(pageable);
page.getContent();       // 이번 페이지의 목록
page.getTotalPages();    // 전체 페이지 수
```

<br>

- 예제 코드: [페이지 DTO](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Dtos/PageDTO.java), [페이지 블럭](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Dtos/PageBlock.java), [메모 DTO](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java)

---

### 연관관계 매핑

> 테이블 관계는 객체 참조로 표현한다.

- `@ManyToOne`은 외래키가 있는 쪽에 붙이고 `@JoinColumn`으로 컬럼을 정한다.
- `EAGER`는 함께 조회, `LAZY`는 쓸 때 조회한다.
- N+1 문제는 `JOIN FETCH`로 줄인다.

<br>

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "username")
private User user;
```

<br>

> 연관 객체의 필드는 `findByBoard_Id`처럼 언더스코어로 적는다.

<br>

- 예제 코드: [대여 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/Lend.java), [대여 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/LendRepository.java), [대여 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Entity/LendTest.java)

---

### 연습문제

> 게시글(1)과 댓글(N)을 매핑해 Thymeleaf 화면까지 만든다. 화면은 `http://localhost:8090/exrel/board`다.

<br>

- 예제 코드: [게시글 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/ex/ExBoard.java), [댓글 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/ex/ExReply.java), [게시글 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/ex/ExBoardRepository.java), [댓글 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/ex/ExReplyRepository.java), [컨트롤러](../SB09OrmJpa/src/main/java/com/example/demo/Controller/ex/ExRelController.java), [화면](../SB09OrmJpa/src/main/resources/templates/exrel/board.html), [게시글 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/ex/ExBoardRepositoryTest.java), [댓글 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/ex/ExReplyRepositoryTest.java)
