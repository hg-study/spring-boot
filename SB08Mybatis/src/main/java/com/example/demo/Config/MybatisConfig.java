package com.example.demo.Config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

// =======================================
// MyBatis 설정
// DataSource 와 Mapper XML 위치를 연결해 SqlSession 을 만듦
// =======================================

// MyBatis : SQL 을 자바 코드와 분리해 XML 이나 어노테이션으로 관리하고, 조회 결과를 DTO 로 자동 변환해 주는 SQL 매퍼 프레임워크
// 설정 파일(application.properties)의 mybatis.mapper-locations 로도 같은 설정을 할 수 있으며, 여기서는 자바 설정으로 직접 만듦
@Configuration
public class MybatisConfig {

    @Autowired
    private DataSource dataSource;

    // SqlSessionFactory : SqlSession(SQL 을 실행하는 객체)을 만들어 내는 공장. DataSource 와 Mapper XML 위치를 알려 줌
    @Bean
    public SqlSessionFactory sqlSessionFactory() throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);

        // Mapper XML 파일의 위치 설정 : classpath 의 mapper 폴더 안의 모든 xml
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath*:mapper/*.xml");
        sessionFactory.setMapperLocations(resources);

        return sessionFactory.getObject();
    }

    // SqlSessionTemplate : 스프링이 관리하는 SqlSession. 스레드에 안전하고 트랜잭션과 연동되어 DAO 에서 주입받아 사용함
    @Bean
    public SqlSessionTemplate sqlSessionTemplate() throws Exception {
        return new SqlSessionTemplate(sqlSessionFactory());
    }
}
