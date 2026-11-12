package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.Lend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// =======================================
// 대여 Repository
// JPQL 로 직접 쓴 쿼리
// =======================================

// @Query : JPQL 을 직접 씀. JPQL 은 테이블이 아니라 엔티티와 필드 이름으로 쓰는 객체 지향 쿼리
// JOIN FETCH : 연관된 엔티티를 한 번의 쿼리로 함께 조회해 N+1 문제(연관 객체마다 쿼리가 추가로 실행되는 문제)를 피함
// :이름 은 @Param 으로 이름을 붙인 매개변수에 바인딩됨
@Repository
public interface LendRepository extends JpaRepository<Lend,Long> {
    @Query("SELECT l FROM Lend AS l JOIN FETCH l.user WHERE l.user.username=:username")
    List<Lend> findAllLendsByUser(@Param("username") String username);

    @Query("SELECT l FROM Lend AS l JOIN FETCH l.book WHERE l.book.bookName=:bookName")
    List<Lend> findAllLendsByBook(@Param("bookName") String bookName);
}
