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

> MyBatis는 SQL을 XML이나 어노테이션으로 관리하는 SQL 매퍼다.

파라미터 바인딩과 결과의 DTO 변환을 대신 해 주고, SQL은 직접 작성한다.

<br>

| 구분 | JDBC | MyBatis |
| --- | --- | --- |
| SQL 위치 | 자바 문자열 | 어노테이션 또는 XML |
| 결과 변환 | `ResultSet`을 직접 순회 | DTO, Map으로 자동 변환 |
| 연결 관리 | 직접 닫음 | MyBatis가 처리 |

---

### 의존성과 설정

> `mybatis-spring-boot-starter`를 추가하고 `DataSource`와 Mapper XML 위치를 설정한다.

| Bean | 역할 |
| --- | --- |
| `SqlSessionFactory` | `setDataSource`, `setMapperLocations` |
| `SqlSessionTemplate` | 트랜잭션과 함께 동작하는 `SqlSession` |

`mybatis.mapper-locations=classpath*:mapper/*.xml`로도 설정한다.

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

> `@Mapper` 인터페이스의 메서드에 `@Select` 같은 어노테이션으로 SQL을 쓰면 구현체가 만들어진다.

`#{이름}`은 DTO 필드나 Map 키를 `?`로 바인딩한다. SQL이 길면 XML에 쓴다.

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

> `@SelectKey`는 `insert` 뒤에 생긴 id를 DTO에 채운다. `@Options(useGeneratedKeys = true, keyProperty = "id")`도 쓴다.

<br>

- 예제 코드: [메모 매퍼](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Mapper/MemoMapper.java), [메모 매퍼 테스트](../SB08Mybatis/src/test/java/com/example/demo/Domain/Common/Mapper/MemoMapperTest.java)

---

### XML SQL

> SQL을 `resources/mapper/*.xml`에 쓰는 방식이다.

- `namespace`는 매퍼 인터페이스의 전체 이름
- 태그의 `id`는 메서드 이름
- 조회 결과 타입은 `resultType`
- 부등호는 `&gt;`, `&lt;`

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

> `#{}`와 `${}`는 값을 넣는 방식이 다르다.

| 문법 | 방식 | 쓰는 곳 |
| --- | --- | --- |
| `#{}` | `?` 바인딩 | 값 |
| `${}` | 문자열 그대로 삽입 | 컬럼 이름, 허용한 값만 |

매개변수가 둘 이상이면 `@Param("이름")`을 붙인다.

<br>

```java
@Select("select * from tbl_memo where ${type} like concat('%',#{keyword},'%')")
List<MemoDTO> selectAllContains(@Param("type") String type, @Param("keyword") String keyword);
```

---

### 결과 매핑

> 결과는 컬럼과 이름이 같은 필드에 채워진다.

DTO가 없으면 `Map<String, Object>`로 받고, 이름이 다르면 `@Results`(`<resultMap>`)로 연결한다.

---

### 동적 SQL

> 조건에 따라 달라지는 SQL은 XML 태그로 조립한다.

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

> `SqlSession`은 `selectOne`, `selectList`, `insert`에 `namespace.id`와 파라미터를 넘겨 SQL을 실행한다.

메모 DAO는 `SqlSession`, 상품 DAO는 `@Mapper` 인터페이스를 쓴다.

<br>

```java
List<MemoDTO> list = sqlSession.selectList("com.example.demo.Domain.Common.Mapper.MemoMapper.selectALL");
```

<br>

- 예제 코드: [메모 DAO](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Daos/MemoDAO.java), [메모 컨트롤러](../SB08Mybatis/src/main/java/com/example/demo/Controller/MemoController.java), [메모 목록 화면](../SB08Mybatis/src/main/resources/templates/memo/list.html)

---

### 연습문제

> 상품(Product) 테이블로 어노테이션 SQL, XML 조회, 동적 검색(상품명 LIKE, 재고 이상)을 만든다.

<br>

- 예제 코드: [상품 매퍼](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Mapper/ProductMapper.java), [상품 매퍼 XML](../SB08Mybatis/src/main/resources/mapper/ProductMapper.xml), [상품 DAO](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Daos/ProductDAO.java), [상품 DTO](../SB08Mybatis/src/main/java/com/example/demo/Domain/Common/Dtos/ProductDTO.java), [상품 컨트롤러](../SB08Mybatis/src/main/java/com/example/demo/Controller/ProductController.java), [상품 목록 화면](../SB08Mybatis/src/main/resources/templates/product/list.html), [상품 등록 화면](../SB08Mybatis/src/main/resources/templates/product/add.html)
