package com.example.demo.Batch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;

// =======================================
// 배치 설정
// 두 단계로 이루어진 Job 을 정의
// =======================================

// 배치 구조 : Job(작업 전체) > Step(단계) > Tasklet(단계 안에서 실행할 코드). Job 은 JobLauncher 가 실행하고 실행 기록은 JobRepository 가 DB 에 저장함
@Slf4j
@Configuration
public class BatchConfig {

    // Job : step1 을 실행한 뒤 step2 를 실행하는 작업. 이름(basicJob)으로 실행 기록을 구분함
    @Bean
    public Job basicJob(
            JobRepository jobRepository,
            Step step1,
            Step step2
    ){
        return new JobBuilder("basicJob",jobRepository)
                .start(step1)
                .next(step2)
                .build();
    }

    // Step1 : Tasklet 으로 한 번 실행하고 끝나는 단순 단계. 트랜잭션 매니저를 함께 넘김
    @Bean
    public Step step1(JobRepository jobRepository, JpaTransactionManager tx){

        return new StepBuilder("step1",jobRepository)
                .tasklet((contribution,chunkContext)->{
                    // contribution : 단계의 실행 상태 정보, chunkContext : 실행 환경 정보
                    log.info("[STEP1] - hello world batch..");
                    return RepeatStatus.FINISHED;
                },tx)
                .build();
    }

    // Step2 : 반복 로그 출력. 처리할 데이터가 많으면 Tasklet 대신 Reader, Processor, Writer 를 쓰는 chunk 방식을 사용
    @Bean
    public Step step2(JobRepository jobRepository, JpaTransactionManager tx){

        return new StepBuilder("step2",jobRepository)
                .tasklet((contribution,chunkContext)->{
                    // contribution : 단계의 실행 상태 정보, chunkContext : 실행 환경 정보
                    for(int i=1;i<=5;i++)
                        log.info("[STEP2] - hello world batch.."+i);
                    return RepeatStatus.FINISHED;
                },tx)
                .build();
    }
}
