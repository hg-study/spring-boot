# Lombok DI

- [Lombok](#lombok)
- [Lombok 어노테이션](#lombok-어노테이션)
- [Bean과 스프링 컨테이너](#bean과-스프링-컨테이너)
- [Bean 등록 방법](#bean-등록-방법)
- [의존성 주입](#의존성-주입)

<br>

---

### Lombok

> Lombok은 getter, setter, 생성자, `toString` 같은 반복 코드를 어노테이션으로 만들어 주는 라이브러리다.

- `build.gradle`에 `compileOnly`, `annotationProcessor`로 추가하고 IDE의 Annotation Processing을 켠다.
- 코드는 컴파일할 때 생기며 구조 보기(`Ctrl + F12`)에서 확인한다.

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

> `@AllArgsConstructor`만 쓰면 기본 생성자가 없으므로 `@NoArgsConstructor`를 같이 쓴다. `@Builder`는 원하는 값만 골라 객체를 만든다.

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

> 스프링 컨테이너가 만들고 관리하는 객체를 Bean이라고 한다.

Bean은 기본적으로 하나만 만들어(싱글톤) 필요한 곳에 넣어 준다. 컨테이너는 `ApplicationContext`이며 `getBean("이름")`으로 꺼낸다.

---

### Bean 등록 방법

> Bean은 두 가지 방법으로 등록한다.

| 방법 | 대상 | Bean 이름 |
| --- | --- | --- |
| `@Component`, `@Controller`, `@Service`, `@Repository` | 직접 만든 클래스 | 클래스 이름(첫 글자 소문자) |
| `@Configuration`의 `@Bean` 메서드 | 직접 생성해야 하는 객체 | 메서드 이름 |

이름은 `@Bean(name = "personBean")`처럼 정할 수 있다.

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

> 의존성 주입(DI)은 필요한 객체를 직접 만들지 않고 스프링에게서 받는 방식이다.

`@Autowired` 필드에는 같은 타입의 Bean이 들어온다. 같은 타입이 여러 개면 필드 이름과 같은 Bean이 들어온다(`personBean01`, `personBean`).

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
