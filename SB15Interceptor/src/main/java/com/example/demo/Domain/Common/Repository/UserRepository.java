package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// =======================================
// 회원 Repository
// JPQL 의 파라미터 바인딩 방식 비교
// =======================================

// JPQL 파라미터 바인딩 : ?1, ?2 는 순서(위치) 기반, :이름 은 이름 기반(@Param). 이름 기반이 순서가 바뀌어도 안전함
@Repository
public interface UserRepository extends JpaRepository<User,String> {

    @Query("SELECT u FROM User as u where u.role=?1")
    List<User> selectAllByRole(String role);

    @Query("SELECT u FROM User as u where u.role=?1 and u.password=?2")
    List<User> selectAllByRoleAndPwd(String role, String password);

    @Query("SELECT u FROM User as u where u.role=:role")
    List<User> selectAllByRole_2(@Param("role") String r);

    @Query("SELECT u FROM User as u where u.username like concat('%',:user,'%')")
    List<User> selectAllLikeUsername(@Param("user") String username);

}
