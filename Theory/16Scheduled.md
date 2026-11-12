# Scheduled

- [스케줄링이란](#스케줄링이란)
- [설정과 사용](#설정과-사용)
- [fixedRate와 fixedDelay](#fixedrate와-fixeddelay)
- [cron 표현식](#cron-표현식)
- [주의할 점](#주의할-점)

<br>

---

### 스케줄링이란

> 사람이 요청하지 않아도 정해진 시각이나 주기에 맞춰 코드가 자동으로 실행되게 하는 기능이다. 매일 새벽 통계 집계, 일정 시간마다 외부 데이터 수집, 만료된 데이터 정리 같은 작업에 쓴다. 스프링은 `@Scheduled` 어노테이션 하나로 별도 라이브러리 없이 지원한다.

---

### 설정과 사용

> 스케줄러를 켜려면 시작 클래스(또는 설정 클래스)에 `@EnableScheduling`을 붙인다. 실행할 메서드는 Bean 안에 만들고 `@Scheduled`를 붙인다. 이 메서드는 매개변수가 없고 반환값이 없어야 한다.

<br>

```java
@SpringBootApplication
@EnableScheduling
public class DemoApplication { ... }

@Component
public class ScheduledTasks {
    @Scheduled(fixedRate = 3000)
    public void task1() { ... }
}
```

<br>

- 예제 코드: [스케줄 작업](../SB16Scheduled/src/main/java/com/example/demo/Scheduled/ScheduledTasks.java), [시작 클래스](../SB16Scheduled/src/main/java/com/example/demo/DemoApplication.java), [build.gradle](../SB16Scheduled/build.gradle)

---

### fixedRate와 fixedDelay

| 속성 | 기준 | 설명 |
| --- | --- | --- |
| `fixedRate` | 이전 작업의 시작 시각 | 작업 시간이 길어도 시작 간격은 일정함 (밀리초) |
| `fixedDelay` | 이전 작업의 종료 시각 | 작업이 끝난 뒤 일정 시간 기다렸다 다음 작업을 시작함. 작업이 겹치지 않음 |
| `initialDelay` | 첫 실행 전 대기 시간 | 애플리케이션 시작 후 처음 실행까지 기다릴 시간 |

---

### cron 표현식

> `cron`은 시각을 6자리로 지정한다. 순서는 `초 분 시 일 월 요일`이고 공백으로 구분한다. 스프링의 cron은 6자리이며 리눅스 cron(분부터 시작하는 5자리)과 다르다.

<br>

| 위치 | 범위 | 특수 문자 |
| --- | --- | --- |
| 초 | 0-59 | `*` 모든 값, `,` 나열, `-` 범위, `/` 간격 |
| 분 | 0-59 | 같음 |
| 시 | 0-23 | 같음 |
| 일 | 1-31 | `?` 지정 안 함, `L` 마지막 날 |
| 월 | 1-12 또는 JAN-DEC | 같음 |
| 요일 | 0-7(0과 7은 일요일) 또는 SUN-SAT | `#` 몇 번째 요일, `?` |

<br>

| 표현식 | 의미 |
| --- | --- |
| `0 * * * * *` | 매분 0초 |
| `0 0 * * * *` | 매 시 정각 |
| `0 */5 * * * *` | 5분마다 |
| `0 0 9 * * MON-FRI` | 평일 오전 9시 |
| `0 0 0 * * *` | 매일 자정 |
| `0 0 0 1 * *` | 매달 1일 자정 |
| `0 0 10 ? * 2#1` | 매달 첫 번째 월요일 오전 10시 |

---

### 주의할 점

> 기본 스케줄러는 스레드가 하나라서 작업 하나가 오래 걸리면 다른 작업이 밀린다. 여러 작업을 동시에 돌리려면 스레드 풀 크기(`spring.task.scheduling.pool.size`)를 늘린다. 서버를 여러 대 띄우면 같은 작업이 서버마다 한 번씩 실행되므로, 한 번만 실행해야 하면 별도 잠금 장치나 배치 서버를 따로 둔다.
