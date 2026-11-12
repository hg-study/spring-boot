package com.example.demo.Config;

import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

// =======================================
// MyBatis 설정 테스트
// SqlSessionFactory, SqlSession 이 만들어지고 DB 에 연결되는지 확인
// =======================================

@SpringBootTest
class MybatisConfigTest {

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Autowired
    private SqlSession sqlSession;

    // t1 : 공장에서 SqlSession 을 직접 열어 연결을 확인. openSession 으로 연 세션은 직접 닫아야 함
    @Test
    public void t1(){
        assertNotNull(sqlSessionFactory);
        try (SqlSession session = sqlSessionFactory.openSession()) {
            Connection conn = session.getConnection();
            System.out.println(conn);
        }
    }

    // t2 : 스프링이 주입한 SqlSession(SqlSessionTemplate)으로 연결 확인
    @Test
    public void t2(){
        assertNotNull(sqlSession);
        Connection conn =  sqlSession.getConnection();
        System.out.println(conn);
    }
}
