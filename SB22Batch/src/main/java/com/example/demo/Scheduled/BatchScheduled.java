package com.example.demo.Scheduled;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// =======================================
// 배치 스케줄
// 주기적으로 배치 Job 을 실행
// =======================================

// 스케줄러가 주기적으로 배치 Job 을 실행함
@Slf4j
@Component
public class BatchScheduled {

    @Autowired
    JobLauncher jobLauncher;

    @Autowired
    Job basicJob;

    // 시작 3초 뒤 첫 실행, 이후 작업이 끝나고 10초 뒤마다 실행
    @Scheduled(initialDelay = 3000,fixedDelay = 10000)
    public void batchScheduled_1() throws Exception {
        log.info("batchScheduled_1 invoke..!");

        // 같은 파라미터로는 성공한 Job 을 다시 실행할 수 없으므로 현재 시각을 파라미터로 넣어 매번 새 실행으로 만듦
        JobParameters params = new JobParametersBuilder()
                                .addLong("time",System.currentTimeMillis())
                                .toJobParameters();

        jobLauncher.run(basicJob,params);
    }
}
