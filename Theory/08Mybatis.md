# Mybatis

- [SQL 매퍼](#sql-매퍼)
- [의존성과 설정](#의존성과-설정)
- [어노테이션 SQL](#어노테이션-sql)
- [XML SQL](#xml-sql)
- [파라미터 바인딩](#파라미터-바인딩)
- [결과 매핑](#결과-매핑)
- [동적 SQL](#동적-sql)
- [DAO와 SqlSession](#dao와-sqlsession)
- [연습문제](#연습문제)

<br>

---

### SQL 매퍼

> 순수 JDBC는 연결 열기, 바인딩, 결과 변환, 닫기를 메서드마다 반복해야 한다. MyBatis는 SQL을 자바 코드와 분리해 XML이나 어노테이션으로 관리하고, 파라미터 바인딩과 조회 결과의 DTO 변환을 자동으로 해 주는 SQL 매퍼 프레임워크이다. SQL을 직접 작성하므로 복잡한 쿼리와 DB 전용 기능을 그대로 쓸 수 있다.

<br>

| 구분 | JDBC | MyBatis |
| --- | --- | --- |
| SQL 위치 | 자바 문자열 | 어노테이션 또는 XML |
| 결과 변환 | `ResultSet`을 직접 순회 | DTO, Map으로 자동 변환 |
| 연결 관리 | 직접 닫음 | MyBatis가 처리 |

---

### 의존성과 설정

> `mybatis-spring-boot-starter`를 추가하면 MyBatis와 스프링 연동 라이브러리가 들어온다. 설정은 `DataSource`와 Mapper XML 위치를 알려 주는 것이 핵심이다. `SqlSessionFactory`(SQL 실행 객체를 만드는 공장)를 Bean으로 만들고 `setDataSource`, `setMapperLocations`를 지정한다. `SqlSessionTemplate`은 스프링이 관리하는 `SqlSession`이며 트랜잭션과 함께 동작한다. `application.properties`의 `mybatis.mapper-locations=classpath*:mapper/*.xml`로 같은 설정을 할 수도 있다.

<br>

```java
@Bean
public SqlSessionFactory sqlSessionFactory() throws Exception {
    SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
    factory.setDataSource(dataSource);
    factory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/*.xml"));
    return factory.getObject();
}
```

<br>

- 예제 코드: [build.gradle](../SB08Mybatis/build.gradle), [MyBatis 설정](../SB08Mybatis/src/main/java/com/example/demo/Config/MybatisConfig.java), [설정 테스트](../SB08Mybatis/src/test/java/com/example/demo/Config/MybatisConfigTest.java), [DataSource 테스트](../SB08Mybatis/src/test/java/com/example/demo/Config/DataSourceTest.java), [application.properties](../SB08Mybatis/src/main/resources/application.properties), [스키마](../SB08Mybatis/sql/schema.sql)

---

### 어노테이션 SQL

> 인터페이스에 `@Mapper`를 붙이고 메서드 위에 `@Insert`, `@Select`, `@Update`, `@Delete`로 SQL을 쓰면 MyBatis가 구현체를 자동으로 만든다. SQL 안의 `#{이름}`은 매개변수 DTO의 필드(또는 Map의 키)를 `PreparedStatement`의 `?`로 바인딩한다. 간단한 SQL에는 편하지만 SQL이 길어지면 XML이 읽기 쉽다.

<br>

```java
@Mapper
public interface MemoMapper {
    @Insert("insert into tbl_memo values(#{id},#{title},#{writer},#{text},#{createAt})")
    int insert(MemoDTO memoDTO);

    @Select("select * from tbl_memo order by id desc")
    List<MemoDTO> selectALL();
}
```

<br>

> `@SelectKey`는 `insert` 후 자동 증가된 id를 조회해 DTO의 `id`에 채워 준다. 실무에서는 `@Options(useGeneratedKeys = true, keyProperty = "id")`가 더 안전하다.

<br>

- 예제 코드: [메모 매퍼](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Mapper/MemoMapper.java), [메모 매퍼 테스트](../SB08Mybatis/src/test/java/com/example/demo/Domain/Common/Mapper/MemoMapperTest.java)

---

### XML SQL

> SQL을 XML 파일(`resources/mapper/*.xml`)에 쓰는 방식이다. `<mapper namespace="...">`의 namespace는 매퍼 인터페이스의 전체 이름과 같아야 하고, 각 태그(`<select>`, `<insert>`, `<update>`, `<delete>`)의 `id`는 인터페이스의 메서드 이름과 같아야 한다. 조회 태그에는 결과를 담을 타입을 `resultType`으로 지정한다. XML 안에서 부등호는 `&gt;`(>), `&lt;`(<)로 써야 한다.

<br>

```xml
<mapper namespace="com.example.demo.Domain.Common.Mapper.MemoMapper">
    <select id="selectOneXML" resultType="com.example.demo.Domain.Common.Dtos.MemoDTO" parameterType="long">
        select * from tbl_memo where id=#{id}
    </select>
</mapper>
```

<br>

- 예제 코드: [메모 매퍼 XML](../SB08Mybatis/src/main/resources/mapper/MemoMapper.xml)

---

### 파라미터 바인딩

> `#{}`는 `?`로 바인딩해서 안전하다. `${}`는 값을 SQL 문자열에 그대로 붙이므로 컬럼 이름처럼 `?`로 바인딩할 수 없는 곳에만 쓰고, 사용자 입력을 넣으면 SQL 인젝션 위험이 있어서 허용한 값만 넘긴다. 매개변수가 두 개 이상이면 `@Param("이름")`으로 이름을 붙여야 SQL에서 이름으로 쓸 수 있다.

<br>

```java
@Select("select * from tbl_memo where ${type} like concat('%',#{keyword},'%')")
List<MemoDTO> selectAllContains(@Param("type") String type, @Param("keyword") String keyword);
```

---

### 결과 매핑

> 조회 결과는 컬럼 이름과 같은 이름의 DTO 필드에 자동으로 채워진다. DTO가 없으면 `Map<String, Object>`로 받아 컬럼 이름을 키로 쓴다. 컬럼과 필드 이름이 다를 때는 `@Results`와 `@Result(property, column)`(XML에서는 `<resultMap>`)으로 연결한다.

---

### 동적 SQL

> 조건에 따라 SQL이 달라져야 할 때 XML 태그로 SQL을 조립한다.

<br>

| 태그 | 설명 |
| --- | --- |
| `<if test="">` | 조건이 참일 때만 SQL을 붙임 |
| `<where>` | 안에 조건이 있을 때만 `where`를 붙이고 앞의 `and`, `or`를 자동으로 제거 |
| `<choose>`, `<when>`, `<otherwise>` | `switch`처럼 여러 경우 중 하나만 선택 |
| `<foreach>` | 컬렉션을 순회하며 SQL을 반복해서 만듦 |

<br>

```xml
<select id="searchXML" resultType="java.util.Map" parameterType="java.util.Map">
    select * from tbl_product
    <where>
        <if test="keyword != null and keyword != ''">pname like concat('%', #{keyword}, '%')</if>
        <if test="minStock != null">and stock &gt;= #{minStock}</if>
    </where>
</select>
```

---

### DAO와 SqlSession

> `SqlSession`은 SQL을 실행하는 객체이다. `selectOne`, `selectList`, `insert`, `update`, `delete`에 SQL의 이름(`namespace.id`)과 파라미터를 넘긴다. 인터페이스를 직접 주입받아 호출하는 방식(`@Mapper`)이 더 간단해서 많이 쓴다. 이 단계의 메모 DAO는 `SqlSession`으로 호출하고, 연습문제의 상품 DAO는 `@Mapper` 인터페이스를 주입받아 호출한다.

<br>

```java
List<MemoDTO> list = sqlSession.selectList("com.example.demo.Domain.Common.Mapper.MemoMapper.selectALL");
```

<br>

- 예제 코드: [메모 DAO](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Daos/MemoDAO.java), [메모 컨트롤러](../SB08Mybatis/src/main/java/com/example/demo/Controller/MemoController.java), [메모 목록 화면](../SB08Mybatis/src/main/resources/templates/memo/list.html)

---

### 연습문제

> 상품(Product) 테이블로 어노테이션 SQL(등록, 조회, 수정, 삭제), XML 조회, 동적 SQL 검색(상품명 LIKE와 재고 이상)을 구현하고, DAO와 컨트롤러까지 연결했다.

<br>

- 예제 코드: [상품 매퍼](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Mapper/ProductMapper.java), [상품 매퍼 XML](../SB08Mybatis/src/main/resources/mapper/ProductMapper.xml), [상품 DAO](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Daos/ProductDAO.java), [상품 DTO](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Dtos/ProductDTO.java), [상품 컨트롤러](../SB08Mybatis/src/main/java/com/example/demo/Controller/ProductController.java), [상품 목록 화면](../SB08Mybatis/src/main/resources/templates/product/list.html), [상품 등록 화면](../SB08Mybatis/src/main/resources/templates/product/add.html)
