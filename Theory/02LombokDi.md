# Lombok DI

- [Lombok](#lombok)
- [Lombok 어노테이션](#lombok-어노테이션)
- [Bean과 스프링 컨테이너](#bean과-스프링-컨테이너)
- [Bean 등록 방법](#bean-등록-방법)
- [의존성 주입](#의존성-주입)

<br>

---

### Lombok

> Lombok은 getter, setter, 생성자, `toString` 같은 반복 코드를 어노테이션으로 대신 만들어 주는 라이브러리이다. 컴파일할 때 코드를 생성하므로 소스에는 보이지 않는다. 사용하려면 `build.gradle`에 `compileOnly`와 `annotationProcessor`로 추가하고, IDE에서는 어노테이션 처리(Annotation Processing)를 켜야 한다. 생성된 메서드는 IntelliJ의 구조 보기(`Ctrl + F12`)에서 확인한다.

---

### Lombok 어노테이션

| 어노테이션 | 생성하는 코드 |
| --- | --- |
| `@Getter`, `@Setter` | getter, setter |
| `@ToString` | `toString()` |
| `@Data` | getter, setter, `toString`, `equals`, `hashCode`, 필수 인자 생성자를 한 번에 |
| `@NoArgsConstructor` | 기본 생성자 |
| `@AllArgsConstructor` | 모든 필드를 받는 생성자 |
| `@Builder` | 빌더 패턴 |
| `@Slf4j` | 로그 객체 `log` |

<br>

> `@AllArgsConstructor`를 쓰면 기본 생성자가 자동으로 만들어지지 않으므로 기본 생성자가 필요하면 `@NoArgsConstructor`를 같이 쓴다. `@Builder`는 필드 순서와 관계없이 원하는 값만 골라 객체를 만들 수 있다.

<br>

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PersonDTO {
    private String name;
    private int age;
    private String addr;
}

PersonDTO dto = PersonDTO.builder().name("서길동").addr("울산").build();   // age 는 기본값 0
```

<br>

- 예제 코드: [DTO](../SB02LombokDi/src/main/java/com/example/demo/Dtos/PersonDTO.java), [DTO 테스트](../SB02LombokDi/src/test/java/com/example/demo/Dtos/PersonDTOTest.java)

---

### Bean과 스프링 컨테이너

> 스프링 컨테이너는 객체를 만들고 관리하는 공간이고, 컨테이너가 관리하는 객체를 Bean이라고 한다. 프로그래머가 `new`로 직접 만드는 대신 스프링이 Bean을 하나 만들어 두고(기본은 싱글톤) 필요한 곳에 넣어 준다. 컨테이너 자체는 `ApplicationContext`로 주입받을 수 있고, `getBean("이름")`으로 Bean을 꺼낼 수 있다.

---

### Bean 등록 방법

> Bean을 등록하는 방법은 두 가지이다. 클래스 위에 `@Component`(또는 `@Controller`, `@Service`, `@Repository`)를 붙이면 스프링이 컴포넌트 검색으로 찾아 등록한다. 직접 만들어야 하는 객체는 `@Configuration` 클래스 안에 `@Bean` 메서드를 만들어 반환한 객체를 등록한다. Bean 이름은 클래스 이름의 첫 글자를 소문자로 한 것(컴포넌트) 또는 메서드 이름(`@Bean`)이고, `@Bean(name = "personBean")`처럼 직접 정할 수도 있다.

<br>

```java
@Component
public class PersonComponent { ... }

@Configuration
public class PersonConfig {
    @Bean
    public PersonDTO personBean01() { return PersonDTO.builder().name("김범수").build(); }

    @Bean(name = "personBean")
    public PersonDTO personBean02() { return PersonDTO.builder().name("김나영").build(); }
}
```

<br>

- 예제 코드: [컴포넌트](../SB02LombokDi/src/main/java/com/example/demo/Component/PersonComponent.java), [설정](../SB02LombokDi/src/main/java/com/example/demo/Config/PersonConfig.java)

---

### 의존성 주입

> 의존성 주입(DI, Dependency Injection)은 클래스가 필요한 객체를 직접 만들지 않고 외부(스프링)에서 넣어 받는 방식이다. 객체 사이의 결합이 약해지고 테스트하기 쉬워진다. `@Autowired`를 필드에 붙이면 같은 타입의 Bean을 찾아 주입한다. 같은 타입의 Bean이 여러 개이면 필드 이름이 Bean 이름과 같은 것을 주입하므로, `personBean01`, `personBean`처럼 이름을 맞춰 구분한다.

<br>

```java
@Autowired
private PersonDTO personBean01;     // 이름이 personBean01 인 Bean 이 주입됨

@Autowired
private ApplicationContext applicationContext;
applicationContext.getBean("personBean");   // 이름으로 직접 꺼내기
```

<br>

<span style="color:brown">같은 타입 Bean이 여러 개일 때 이름이 맞지 않으면 `NoUniqueBeanDefinitionException`이 발생한다.</span>

<br>

- 예제 코드: [DI 테스트](../SB02LombokDi/src/test/java/com/example/demo/DiTest/DiTest.java)
