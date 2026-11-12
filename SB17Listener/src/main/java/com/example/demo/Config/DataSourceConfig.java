package com.example.demo.Config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

// =======================================
// DataSource 설정
// DB 연결을 만들어 주는 커넥션 풀을 Bean 으로 등록
// =======================================

// DataSource : DB 연결(Connection)을 만들고 관리하는 객체. 커넥션 풀은 연결을 미리 여러 개 만들어 두고 빌려주는 방식이라 매번 연결을 새로 만들 때보다 빠름
// HikariCP : Spring Boot 의 기본 커넥션 풀. spring-boot-starter-jdbc 에 포함되어 있음
@Configuration
public class DataSourceConfig {

    // DBCP2(Apache Commons) 로 만드는 방법. setInitialSize, setMaxTotal 등으로 풀 크기를 정함
//    @Bean
//    public DataSource dataSource2(){
//        BasicDataSource dataSource = new BasicDataSource();
//        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
//        dataSource.setUrl("jdbc:mysql://localhost:3306/testdb");
//        dataSource.setUsername("root");
//        dataSource.setPassword("YOUR_PASSWORD");
//        dataSource.setInitialSize(5);   // 처음 만들어 둘 연결 개수
//        dataSource.setMaxTotal(10);     // 최대 연결 개수
//        dataSource.setMaxIdle(8);       // 놀고 있어도 유지할 최대 연결 수
//        dataSource.setMinIdle(3);       // 놀고 있어도 유지할 최소 연결 수
//        return dataSource;
//    }

    // HikariCP 로 만드는 방법. 메서드 이름 dataSource 가 Bean 이름이 됨
    // password 는 본인 DB 비밀번호로 바꿔 사용
    @Bean
    public DataSource dataSource()
    {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setJdbcUrl("jdbc:mysql://localhost:3306/testdb");
        dataSource.setUsername("root");
        dataSource.setPassword("YOUR_PASSWORD");
        return dataSource;
    }
}
