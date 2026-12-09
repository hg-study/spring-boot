# Scheduled

- [스케줄링이란](#스케줄링이란)
- [설정과 사용](#설정과-사용)
- [fixedRate와 fixedDelay](#fixedrate와-fixeddelay)
- [cron 표현식](#cron-표현식)
- [주의할 점](#주의할-점)

<br>

---

### 스케줄링이란

> 스케줄링은 정해진 시각이나 주기에 코드를 자동으로 실행하는 것이다.

통계 집계, 데이터 수집, 만료 데이터 정리에 `@Scheduled`를 쓴다.

---

### 설정과 사용

> `@EnableScheduling`을 켜고 Bean의 메서드에 `@Scheduled`를 붙인다. 메서드는 매개변수와 반환값이 없어야 한다.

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

> `cron`은 `초 분 시 일 월 요일` 6자리다. 리눅스 cron은 분부터 5자리다.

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

> 기본 스케줄러는 스레드가 하나다.

동시에 돌리려면 `spring.task.scheduling.pool.size`를 늘린다. 서버가 여러 대면 서버마다 실행되므로 잠금이나 배치 서버를 둔다.
