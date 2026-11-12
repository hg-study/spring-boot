package com.example.demo.Domain.Common.Daos;

import com.example.demo.Domain.Common.Dtos.BookDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// =======================================
// 도서 DAO (연습문제)
// DataSource 와 JDBC 로 tbl_book 의 등록, 조회, 수정, 삭제를 처리
// =======================================

// 연결 : ExBookController 가 Service 없이 이 DAO 를 직접 호출함
// DB : MySQL jdbc:mysql://localhost:3306/testdb, 테이블 tbl_book(id, title, author, price)
@Repository
@Slf4j
public class ExBookDAO {

    // 빌려 쓸 DataSource. 타입이 DataSource 인 Bean 이 하나뿐이므로 변수 이름과 관계없이 주입됨
    @Autowired
    private DataSource dataSource;

    // 등록 : 값을 순서대로 바인딩하고 영향받은 행 수를 반환
    public int insert(BookDTO dto) throws SQLException {
        log.info("ExBookDao.insert... " + dto);
        try(
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("insert into tbl_book values(?,?,?,?)");
                ){
            pstmt.setLong(1,dto.getId());
            pstmt.setString(2,dto.getTitle());
            pstmt.setString(3,dto.getAuthor());
            pstmt.setInt(4,dto.getPrice());
            return pstmt.executeUpdate();
        }
    }

    // 전체 목록 : 행마다 BookDTO 를 만들어 List 에 담아 반환
    public List<BookDTO> findAll() throws SQLException {
        log.info("ExBookDao.findAll...");
        try(
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("select * from tbl_book order by id desc");
                ResultSet rs = pstmt.executeQuery();
                ){
            List<BookDTO> list = new ArrayList<>();
            while(rs.next()) {
                list.add(BookDTO.builder()
                        .id(rs.getLong("id"))
                        .title(rs.getString("title"))
                        .author(rs.getString("author"))
                        .price(rs.getInt("price"))
                        .build());
            }
            return list;
        }
    }

    // 단건 조회 : 결과가 있으면 BookDTO, 없으면 null
    public BookDTO findById(Long id) throws SQLException {
        log.info("ExBookDao.findById... id=" + id);
        try(
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("select * from tbl_book where id=?");
        ) {
            pstmt.setLong(1,id);
            try(ResultSet rs = pstmt.executeQuery();) {
                BookDTO dto = null;
                if (rs.next()) {
                    dto = BookDTO.builder()
                            .id(rs.getLong("id"))
                            .title(rs.getString("title"))
                            .author(rs.getString("author"))
                            .price(rs.getInt("price"))
                            .build();
                }
                return dto;
            }
        }
    }

    // 수정 : 제목, 저자, 가격을 바꾸고 영향받은 행 수를 반환
    public int update(BookDTO dto) throws SQLException {
        log.info("ExBookDao.update... " + dto);
        try(
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("update tbl_book set title=?,author=?,price=? where id=?");
        ) {
            pstmt.setString(1, dto.getTitle());
            pstmt.setString(2, dto.getAuthor());
            pstmt.setInt(3, dto.getPrice());
            pstmt.setLong(4, dto.getId());
            return pstmt.executeUpdate();
        }
    }

    // 삭제 : id 로 지우고 영향받은 행 수를 반환
    public int delete(Long id) throws SQLException {
        log.info("ExBookDao.delete... id=" + id);
        try(
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("delete from tbl_book where id=?");
        ) {
            pstmt.setLong(1, id);
            return pstmt.executeUpdate();
        }
    }
}
