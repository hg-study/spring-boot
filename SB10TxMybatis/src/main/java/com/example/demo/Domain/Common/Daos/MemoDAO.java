package com.example.demo.Domain.Common.Daos;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

// =======================================
// 메모 DAO
// SqlSession 으로 MemoMapper 의 SQL 을 실행
// =======================================

// 순수 JDBC 로 쓰던 코드(07 단계)를 MyBatis 의 SqlSession 호출로 바꿈. Connection, PreparedStatement, ResultSet 을 직접 다루지 않아도 됨
@Repository
public class MemoDAO {

    // SqlSession : SQL 을 실행하는 객체. MybatisConfig 의 SqlSessionTemplate 이 주입됨
    @Autowired
    private SqlSession sqlSession;

    // 호출할 SQL 의 이름 = 매퍼 namespace + "." + 태그의 id(메서드 이름)
    private String NAMESPACE="com.example.demo.Domain.Common.Mapper.MemoMapper.";

    // insert : @SelectKey 가 만든 id 가 dto 에 채워지므로 저장된 id 를 돌려줌
    public long insert(MemoDTO dto) {
        dto.setCreateAt(LocalDateTime.now());
        sqlSession.insert(NAMESPACE+"insert",dto);
        return dto.getId();
    }

    public List<MemoDTO> selectAll() {
        return sqlSession.selectList(NAMESPACE+"selectALL");
    }

    public MemoDTO selectOne(Long id) {
        return sqlSession.selectOne(NAMESPACE+"selectOneXML",id);
    }

    public int update(MemoDTO dto) {
        return sqlSession.update(NAMESPACE+"updateXML",dto);
    }

    public int delete(Long id) {
        return sqlSession.delete(NAMESPACE+"delete",id);
    }
}
