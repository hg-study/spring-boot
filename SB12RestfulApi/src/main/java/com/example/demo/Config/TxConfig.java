package com.example.demo.Config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

// =======================================
// 트랜잭션 설정 (JPA)
// JPA 용 트랜잭션 매니저를 Bean 으로 등록
// =======================================

// 트랜잭션 : 여러 DB 작업을 하나로 묶어 모두 성공하면 확정(commit)하고, 하나라도 실패하면 모두 되돌리는(rollback) 단위
// 트랜잭션 매니저 : 트랜잭션의 시작과 종료를 관리하는 객체. 사용하는 기술(JDBC, JPA)에 맞는 구현체를 써야 함
// @EnableTransactionManagement : @Transactional 어노테이션을 인식해 트랜잭션을 적용하는 기능을 켬
@Configuration
@EnableTransactionManagement
public class TxConfig {

    @Autowired
    private DataSource dataSource;

    // JPA 용 트랜잭션 매니저. Bean 이름(jpaTransactionManager)을 @Transactional 의 transactionManager 로 지정해 사용함
    @Bean(name="jpaTransactionManager")
    public JpaTransactionManager jpaTransactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        transactionManager.setDataSource(dataSource);
        return transactionManager;
    }
}
