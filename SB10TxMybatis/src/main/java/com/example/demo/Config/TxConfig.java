package com.example.demo.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

// =======================================
// 트랜잭션 설정 (MyBatis)
// DataSource 기반 트랜잭션 매니저를 Bean 으로 등록
// =======================================

// MyBatis 와 JDBC 는 DataSourceTransactionManager 를 사용함. JPA 는 JpaTransactionManager 를 씀
@Configuration
@EnableTransactionManagement
public class TxConfig {

    @Autowired
    private DataSource dataSource;

    // 기본 트랜잭션 매니저. @Transactional(transactionManager = "dataSourceTransactionManager") 로 지정해 사용함
    @Bean(name = "dataSourceTransactionManager")
    public DataSourceTransactionManager transactionManager() {
        return new DataSourceTransactionManager(dataSource);
    }
}
