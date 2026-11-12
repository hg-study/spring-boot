# Batch

- [배치란](#배치란)
- [구조](#구조)
- [Job과 Step](#job과-step)
- [Job 실행](#job-실행)

<br>

---

### 배치란

> 배치(Batch)는 대량의 데이터를 사용자 요청 없이 일정 단위로 한꺼번에 처리하는 작업이다. 정산, 통계 집계, 데이터 이관처럼 오래 걸리는 작업에 쓴다. Spring Batch는 작업의 실행 기록 관리, 실패 후 재시작, 단계 나누기를 제공한다. `spring-boot-starter-batch`를 추가하고 `spring.batch.jdbc.initialize-schema=always`로 실행 기록 테이블을 시작할 때 만든다.

<br>

- 예제 코드: [build.gradle](../SB22Batch/build.gradle), [application.properties](../SB22Batch/src/main/resources/application.properties)

---

### 구조

| 구성 | 설명 |
| --- | --- |
| Job | 배치 작업 전체. 이름으로 실행 기록을 구분 |
| Step | Job을 이루는 단계. 하나 이상 |
| Tasklet | 단계 안에서 한 번 실행하는 코드 |
| Reader, Processor, Writer | 데이터를 읽고, 가공하고, 쓰는 chunk 방식의 세 부분 |
| JobRepository | Job 실행 기록을 DB에 저장 |
| JobLauncher | Job을 실행 |

---

### Job과 Step

> `JobBuilder`로 Job을 만들고 `start(step1).next(step2)`로 단계 순서를 정한다. 각 단계는 `StepBuilder`의 `tasklet`으로 코드를 지정하며 `RepeatStatus.FINISHED`를 반환하면 그 단계가 끝난다. 처리할 데이터가 많으면 Tasklet 대신 일정 개수(chunk)씩 읽고 가공하고 쓰는 chunk 방식을 쓴다.

<br>

```java
new JobBuilder("basicJob", jobRepository).start(step1).next(step2).build();
```

<br>

- 예제 코드: [배치 설정](../SB22Batch/src/main/java/com/example/demo/Batch/BatchConfig.java)

---

### Job 실행

> 같은 `JobParameters`로는 성공한 Job을 다시 실행할 수 없으므로, 현재 시각을 파라미터로 넣어 매번 새 실행으로 만든다. 스케줄러(`@Scheduled`)와 `JobLauncher.run`을 합치면 정해진 주기에 배치를 실행할 수 있다.

<br>

- 예제 코드: [배치 스케줄](../SB22Batch/src/main/java/com/example/demo/Scheduled/BatchScheduled.java), [스케줄 작업](../SB22Batch/src/main/java/com/example/demo/Scheduled/ScheduledTasks.java), [JPA 설정](../SB22Batch/src/main/java/com/example/demo/Config/JPAConfig.java), [시작 클래스](../SB22Batch/src/main/java/com/example/demo/DemoApplication.java)
