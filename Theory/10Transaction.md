# Transaction

- [트랜잭션이란](#트랜잭션이란)
- [ACID](#acid)
- [서비스 계층](#서비스-계층)
- [트랜잭션 매니저 설정](#트랜잭션-매니저-설정)
- [@Transactional](#transactional)
- [rollback 규칙](#rollback-규칙)
- [트랜잭션 테스트](#트랜잭션-테스트)

<br>

---

### 트랜잭션이란

> 트랜잭션은 여러 DB 작업을 하나로 묶은 처리 단위이다. 묶인 작업이 모두 성공하면 확정(commit)하고, 하나라도 실패하면 처음 상태로 되돌린다(rollback). 계좌 이체에서 출금은 성공했는데 입금이 실패하면 돈이 사라지므로, 두 작업을 하나의 트랜잭션으로 묶어 함께 성공하거나 함께 실패하게 한다.

---

### ACID

| 성질 | 설명 |
| --- | --- |
| 원자성(Atomicity) | 전부 실행되거나 전혀 실행되지 않음 |
| 일관성(Consistency) | 트랜잭션 전후에 데이터가 규칙에 맞는 상태를 유지 |
| 격리성(Isolation) | 동시에 실행되는 트랜잭션이 서로 영향을 주지 않음 |
| 지속성(Durability) | commit된 결과는 장애가 나도 유지됨 |

---

### 서비스 계층

> 트랜잭션의 경계는 서비스 계층 메서드에 둔다. 서비스는 Repository(DAO)를 여러 번 호출하는 업무 단위이기 때문이다. 이 단계에서 `Controller -> Service -> Repository` 구조가 완성된다. 서비스는 인터페이스로 기능을 정의하고 구현 클래스에서 구현하며, 컨트롤러는 인터페이스 타입으로 주입받는다. JPA 엔티티를 화면에 그대로 노출하지 않으려고 `MemoDTO`에 엔티티와 서로 바꾸는 `toEntity()`, `from()`을 만들었다.

<br>

- 예제 코드: [서비스 인터페이스](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/MemoService.java), [서비스 구현](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java), [메모 DTO](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java), [메모 컨트롤러](../SB10TxJpa/src/main/java/com/example/demo/Controller/MemoController.java), [서비스 테스트](../SB10TxJpa/src/test/java/com/example/demo/Domain/Common/Service/MemoServiceTest.java), [JPA 설정](../SB10TxJpa/src/main/java/com/example/demo/Config/JPAConfig.java)

---

### 트랜잭션 매니저 설정

> 트랜잭션 매니저는 트랜잭션의 시작과 종료를 관리하는 객체이며 사용하는 기술에 맞는 구현체를 써야 한다. JPA는 `JpaTransactionManager`, MyBatis와 순수 JDBC는 `DataSourceTransactionManager`를 사용한다. `@EnableTransactionManagement`를 붙인 설정 클래스에서 매니저를 Bean으로 등록하고, `@Transactional`이 이름으로 찾아 사용한다. Spring Boot는 이 설정을 자동으로 해 주지만 구성 요소를 확인하려고 직접 만들었다.

<br>

```java
@Configuration
@EnableTransactionManagement
public class TxConfig {
    @Bean(name = "jpaTransactionManager")
    public JpaTransactionManager jpaTransactionManager(EntityManagerFactory emf) {
        JpaTransactionManager tm = new JpaTransactionManager();
        tm.setEntityManagerFactory(emf);
        return tm;
    }
}
```

<br>

- 예제 코드: [JPA 트랜잭션 설정](../SB10TxJpa/src/main/java/com/example/demo/Config/TxConfig.java), [MyBatis 트랜잭션 설정](../SB10TxMybatis/src/main/java/com/example/demo/Config/TxConfig.java)

---

### @Transactional

> 메서드(또는 클래스)에 `@Transactional`을 붙이면 메서드가 시작될 때 트랜잭션이 열리고, 정상 종료하면 commit, 예외가 발생하면 rollback 된다. 스프링은 프록시 객체로 서비스를 감싸 메서드 호출 앞뒤에서 트랜잭션을 처리한다. 그래서 같은 클래스 안에서 다른 메서드를 직접 호출하면 프록시를 거치지 않아 트랜잭션이 적용되지 않는다. 사용할 매니저는 `transactionManager` 속성에 Bean 이름으로 지정한다.

<br>

```java
@Transactional(rollbackFor = SQLException.class, transactionManager = "jpaTransactionManager")
public boolean memoRegistration(MemoDTO memoDTO) throws Exception { ... }
```

<br>

| 속성 | 설명 |
| --- | --- |
| `transactionManager` | 사용할 트랜잭션 매니저 Bean 이름 |
| `rollbackFor` | rollback 할 예외 클래스 |
| `readOnly` | 읽기 전용(조회에 지정하면 최적화) |
| `propagation` | 이미 진행 중인 트랜잭션에 참여할지 정하는 전파 방식 |
| `isolation` | 격리 수준 |

---

### rollback 규칙

> 기본값에서는 `RuntimeException`과 `Error`가 발생할 때만 rollback 한다. `SQLException`, `IOException` 같은 검사 예외(Checked Exception)는 commit 되므로, 검사 예외에서도 rollback 하려면 `rollbackFor`를 지정해야 한다. 서비스 메서드 안에서 예외를 `try-catch`로 잡고 다시 던지지 않으면 트랜잭션은 예외가 없었다고 보고 commit 한다.

---

### 트랜잭션 테스트

> `TxTestService`에서 같은 저장을 세 번 한 뒤 일부러 `SQLException`을 던진다. 트랜잭션이 없는 `addMemo()`는 각 저장이 즉시 확정되어 예외가 나도 세 건이 DB에 남고, `@Transactional`을 붙인 `addMemoTx()`는 세 건이 모두 rollback 되어 한 건도 남지 않는다. 같은 구조를 JPA와 MyBatis 두 방식으로 확인했다.

<br>

- 예제 코드: [JPA 트랜잭션 테스트 서비스](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/TxTestService.java), [JPA 트랜잭션 테스트](../SB10TxJpa/src/test/java/com/example/demo/Domain/Common/Service/TxTestServiceTest.java), [MyBatis 트랜잭션 테스트 서비스](../SB10TxMybatis/src/main/java/com/example/demo/Domain/Common/Service/TxTestService.java), [MyBatis 트랜잭션 테스트](../SB10TxMybatis/src/test/java/com/example/demo/Domain/Common/Service/TxTestServiceTest.java)
