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

> 트랜잭션은 여러 DB 작업을 모두 확정(commit)하거나 모두 취소(rollback)하는 단위다.

계좌 이체의 출금과 입금이 대표적인 예다.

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

> 트랜잭션은 서비스 계층 메서드에 둔다.

`Controller -> Service -> Repository` 구조이며, 컨트롤러는 서비스 인터페이스를 주입받는다. `MemoDTO`의 `toEntity()`, `from()`으로 엔티티와 바꾼다.

<br>

- 예제 코드: [서비스 인터페이스](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/MemoService.java), [서비스 구현](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/MemoServiceImpl.java), [메모 DTO](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Dtos/MemoDTO.java), [메모 컨트롤러](../SB10TxJpa/src/main/java/com/example/demo/Controller/MemoController.java), [서비스 테스트](../SB10TxJpa/src/test/java/com/example/demo/Domain/Common/Service/MemoServiceTest.java), [JPA 설정](../SB10TxJpa/src/main/java/com/example/demo/Config/JPAConfig.java)

---

### 트랜잭션 매니저 설정

> 트랜잭션 매니저는 트랜잭션의 시작과 종료를 관리한다.

| 기술 | 매니저 |
| --- | --- |
| JPA | `JpaTransactionManager` |
| MyBatis, JDBC | `DataSourceTransactionManager` |

`@EnableTransactionManagement` 설정에서 Bean으로 등록한다.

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

> `@Transactional` 메서드는 정상 종료하면 commit, 예외가 나면 rollback 한다.

프록시가 처리하므로 같은 클래스 안에서 직접 호출하면 적용되지 않는다. 매니저는 `transactionManager` 속성에 Bean 이름으로 지정한다.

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

> 기본으로 `RuntimeException`과 `Error`만 rollback 한다.

검사 예외는 `rollbackFor`를 지정한다. `try-catch`로 잡고 다시 던지지 않으면 commit 된다.

---

### 트랜잭션 테스트

> `TxTestService`는 세 번 저장한 뒤 `SQLException`을 던진다.

| 메서드 | 결과 |
| --- | --- |
| `addMemo()` | 세 건이 남음 |
| `addMemoTx()` | 모두 rollback |

<br>

- 예제 코드: [JPA 트랜잭션 테스트 서비스](../SB10TxJpa/src/main/java/com/example/demo/Domain/Common/Service/TxTestService.java), [JPA 트랜잭션 테스트](../SB10TxJpa/src/test/java/com/example/demo/Domain/Common/Service/TxTestServiceTest.java), [MyBatis 트랜잭션 테스트 서비스](../SB10TxMybatis/src/main/java/com/example/demo/Domain/Common/Service/TxTestService.java), [MyBatis 트랜잭션 테스트](../SB10TxMybatis/src/test/java/com/example/demo/Domain/Common/Service/TxTestServiceTest.java)
