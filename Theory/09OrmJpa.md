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

> ORM(Object Relational Mapping)은 객체와 관계형 DB의 테이블을 연결해, SQL을 직접 쓰지 않고 객체를 다루면 SQL이 만들어져 실행되게 하는 기술이다. JPA는 자바의 ORM 표준 인터페이스이고, Hibernate가 가장 널리 쓰이는 구현체이다. Spring Data JPA는 JPA 위에 Repository 인터페이스를 얹어 반복되는 CRUD 코드를 없앤다.

<br>

| 구분 | MyBatis | JPA |
| --- | --- | --- |
| SQL | 직접 작성 | 객체 조작으로 자동 생성 |
| 매핑 | 결과를 DTO로 변환 | 엔티티와 테이블을 1:1 매핑 |
| 강점 | 복잡한 쿼리, SQL 제어 | 단순 CRUD 생산성, 객체 중심 설계 |

---

### 의존성과 설정

> `spring-boot-starter-data-jpa`를 추가한다. `hbm2ddl.auto`(Spring Boot 설정은 `spring.jpa.hibernate.ddl-auto`)는 엔티티에 맞춰 테이블을 만들지 정한다. `none`은 사용 안 함, `validate`는 검증만, `update`는 바뀐 부분만 수정, `create`는 시작할 때마다 새로 생성한다. `show_sql`을 켜면 실행되는 SQL을 콘솔에서 볼 수 있다. 이 단계는 설정을 자바 코드(`JPAConfig`)로 직접 만들어 어떤 Bean이 필요한지 확인했다.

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

> 엔티티는 DB 테이블과 매핑되는 클래스이다. `@Entity`를 붙이고 `@Id`로 기본키를 지정한다. 기본 생성자가 반드시 있어야 한다. `@Table(name)`은 테이블 이름, `@Column`은 컬럼 속성(`length`, `nullable`)을 정한다. 기본키를 DB가 만들게 하려면 `@GeneratedValue(strategy = GenerationType.IDENTITY)`를 붙이며 MySQL의 `auto_increment`에 해당한다. 필드 이름은 `camelCase`에서 컬럼의 `snake_case`로 바뀐다.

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

> `JpaRepository<엔티티, 기본키 타입>`을 상속한 인터페이스를 만들면 구현 없이 CRUD 메서드가 제공된다. `save`는 기본키가 없거나 DB에 없으면 `insert`, 있으면 `update`를 실행한다. `findById`는 결과가 없을 수 있어 `Optional`로 돌려주고, `findAll`, `deleteById`, `count`가 있다.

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

> 메서드 이름을 규칙에 맞게 선언하면 JPA가 이름을 분석해 쿼리를 만든다. `findBy필드`는 일치 조회, `And`, `Or`로 조건을 연결하고, `Contains`는 `like '%값%'`, `StartingWith`는 `like '값%'`, `Between`, `OrderBy필드Asc`, `countBy필드`, `deleteBy필드` 같은 키워드를 쓴다.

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

> 이름 규칙으로 표현하기 어려운 쿼리는 `@Query`에 JPQL을 쓴다. JPQL은 테이블이 아니라 엔티티와 필드 이름으로 쓰는 객체 지향 쿼리 언어이다. 파라미터는 위치(`?1`, `?2`) 또는 이름(`:role`, `@Param`)으로 바인딩하며 이름 방식이 순서가 바뀌어도 안전하다.

<br>

```java
@Query("SELECT u FROM User as u where u.role=:role")
List<User> selectAllByRole_2(@Param("role") String r);
```

<br>

- 예제 코드: [회원 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/UserRepository.java), [회원 Repository 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/UserRepositoryTest.java)

---

### 페이징

> 목록이 많을 때 한 페이지씩 나눠 가져오는 기능이다. `PageRequest.of(페이지번호, 건수, 정렬)`로 `Pageable`을 만들어 `findAll(pageable)`에 넘기면 `Page`가 돌아온다. 페이지 번호는 0부터 시작한다. `Page`에서 현재 페이지, 전체 페이지 수, 전체 건수, 이전, 다음 페이지 여부와 내용(`getContent`)을 얻는다. 화면 아래 번호 묶음(블럭)은 전체 페이지 수와 현재 페이지로 계산한다.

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

> 테이블 사이의 관계를 객체 참조로 표현한다. `@ManyToOne`은 다대일(여러 대여가 한 회원에 속함)이며 외래키를 가진 쪽(N)에 붙인다. `@JoinColumn`은 외래키 컬럼을 지정한다. `fetch`는 연관 객체를 가져오는 시점으로, `EAGER`는 함께 즉시 조회하고 `LAZY`는 실제로 사용할 때 조회한다. 연관 객체를 매번 따로 조회하면 쿼리가 많아지는 N+1 문제가 생길 수 있어, JPQL의 `JOIN FETCH`로 한 번에 가져온다.

<br>

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "username")
private User user;
```

<br>

> 연관 객체의 필드로 조회하는 쿼리 메서드는 언더스코어로 경로를 표현한다(`findByBoard_Id`).

<br>

- 예제 코드: [대여 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/Lend.java), [대여 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/LendRepository.java), [대여 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Entity/LendTest.java)

---

### 연습문제

> 게시글(1)과 댓글(N)의 관계를 엔티티로 매핑하고, Repository와 컨트롤러, Thymeleaf 화면까지 연결했다. 댓글을 저장할 때 게시글 엔티티를 넣으면 외래키(`board_id`)가 저장된다. 화면은 `http://localhost:8090/exrel/board`에서 확인한다.

<br>

- 예제 코드: [게시글 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/ex/ExBoard.java), [댓글 엔티티](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Entity/ex/ExReply.java), [게시글 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/ex/ExBoardRepository.java), [댓글 Repository](../SB09OrmJpa/src/main/java/com/example/demo/Domain/Common/Repository/ex/ExReplyRepository.java), [컨트롤러](../SB09OrmJpa/src/main/java/com/example/demo/Controller/ex/ExRelController.java), [화면](../SB09OrmJpa/src/main/resources/templates/exrel/board.html), [게시글 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/ex/ExBoardRepositoryTest.java), [댓글 테스트](../SB09OrmJpa/src/test/java/com/example/demo/Domain/Common/Repository/ex/ExReplyRepositoryTest.java)
