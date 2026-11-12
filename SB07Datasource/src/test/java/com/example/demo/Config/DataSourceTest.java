package com.example.demo.Config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;

// =======================================
// DataSource 테스트
// DataSource Bean 이 만들어지고 DB 에 연결되는지 확인
// =======================================

// 실행하려면 MySQL 에 testdb 와 tbl_memo 가 있어야 함(sql/schema.sql 참고)
@SpringBootTest
public class DataSourceTest {

    @Autowired
    private DataSource dataSource;

    // assertNotNull : null 이면 테스트가 실패함. DataSource Bean 이 주입됐는지 확인
    // 연결을 직접 빌려 insert 를 실행함. 풀에서 빌린 연결이므로 close 하면 반납됨
    @Test
    public void t2() throws SQLException {
        assertNotNull(dataSource);
        System.out.println(dataSource);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("insert into tbl_memo values(?,?,?,?,?)")) {
            pstmt.setLong(1,3L);
            pstmt.setString(2,"제목1");
            pstmt.setString(3,"example@example.com");
            pstmt.setString(4,"내용~~~1");
            pstmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();
        }
    }
}
