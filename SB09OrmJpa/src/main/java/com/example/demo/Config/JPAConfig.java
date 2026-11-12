package com.example.demo.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.DatabasePopulator;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

// =======================================
// JPA 설정
// EntityManagerFactory 와 Repository 위치를 지정하고 시작할 때 SQL 파일을 실행
// =======================================

// @EntityScan : @Entity 클래스를 찾을 패키지
// @EnableJpaRepositories : JpaRepository 를 상속한 인터페이스를 찾아 구현체를 만들 패키지
// Spring Boot 는 application.properties(spring.jpa.*)만으로 자동 설정되지만, 여기서는 자바 설정으로 직접 만들어 구성을 확인함
@Configuration
@EntityScan(basePackages = {"com.example.demo.Domain.Common.Entity"})
@EnableJpaRepositories(basePackages = {"com.example.demo.Domain.Common.Repository"})
public class JPAConfig {

    @Autowired
    private DataSource dataSource;

    // EntityManagerFactory : 엔티티를 DB 에 저장하고 조회하는 EntityManager 를 만들어 내는 공장
    // JpaVendorAdapter 는 JPA 구현체를 지정하는 것으로, 여기서는 Hibernate 를 사용
    @Bean
    LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean entityManagerFactoryBean = new LocalContainerEntityManagerFactoryBean();
        entityManagerFactoryBean.setDataSource(dataSource);
        entityManagerFactoryBean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        entityManagerFactoryBean.setPackagesToScan("com.example.demo.Domain.Common.Entity");

        Map<String, Object> properties = new HashMap<>();
        // hbm2ddl.auto : 엔티티에 맞춰 테이블을 자동으로 만들지 정함
        // none 사용 안 함, validate 검증만, update 바뀐 부분만 수정, create 시작할 때마다 새로 생성, create-drop 종료할 때 삭제
        properties.put("hibernate.hbm2ddl.auto", "update");
        // properties.put("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");   // DB 종류에 맞는 문법. 최신 Hibernate 는 자동으로 감지
        // 실행되는 SQL 을 콘솔에 출력
        properties.put("hibernate.show_sql", true);
        // properties.put("hibernate.format_sql", true);   // SQL 을 보기 좋게 줄바꿈

        // 대량 저장 성능 설정 (필요할 때 사용)
        // properties.put("hibernate.jdbc.batch_size", 1000);
        // properties.put("hibernate.order_inserts", true);
        // properties.put("hibernate.order_updates", true);
        // properties.put("hibernate.jdbc.batch_versioned_data", true);

        entityManagerFactoryBean.setJpaPropertyMap(properties);
        return entityManagerFactoryBean;
    }

    // 애플리케이션이 시작될 때 DB 를 초기화하는 설정
    @Bean
    public DataSourceInitializer dataSourceInitializer() {
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);
        initializer.setDatabasePopulator(databasePopulator());
        return initializer;
    }

    // schema.sql 과 data.sql 을 순서대로 실행하는 ResourceDatabasePopulator. 파일은 src/main/resources 에서 읽음
    private DatabasePopulator databasePopulator() {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        Resource schemaScript = new ClassPathResource("schema.sql");
        Resource dataScript = new ClassPathResource("data.sql");
        populator.addScript(schemaScript);
        populator.addScript(dataScript);
        return populator;
    }
}
