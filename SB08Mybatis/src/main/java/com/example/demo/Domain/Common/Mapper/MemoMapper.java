package com.example.demo.Domain.Common.Mapper;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

// =======================================
// 메모 매퍼
// 어노테이션 SQL 과 XML SQL 로 tbl_memo 를 처리하는 인터페이스
// =======================================

// @Mapper : MyBatis 가 이 인터페이스의 구현체를 자동으로 만들어 Bean 으로 등록함. 메서드 이름과 SQL 의 id 가 연결됨
// SQL 의 #{이름} 은 매개변수(DTO 필드, Map 키)의 값을 PreparedStatement 의 ? 로 바인딩함
@Mapper
public interface MemoMapper {

    // ===== 어노테이션으로 SQL 작성 =====

    // @SelectKey : insert 후 자동 증가된 id 를 조회해 매개변수 DTO 의 id 에 채워 줌(before = false 는 insert 이후 실행)
    // select max(id) 방식은 동시에 여러 요청이 오면 어긋날 수 있어서, 실무에서는 @Options(useGeneratedKeys = true, keyProperty = "id") 를 씀
    @SelectKey(statement = "SELECT max(id) FROM testdb.tbl_memo",keyProperty = "id",before = false,resultType = Long.class)
    @Insert("insert into tbl_memo values(#{id},#{title},#{writer},#{text},#{createAt})")
    public int insert(MemoDTO memoDTO);

    @Update("update tbl_memo set text=#{text} where id=#{id}")
    public int update(MemoDTO memoDTO);

    @Delete("delete from tbl_memo where id=#{id}")
    public int delete(Long id);

    @Select("select * from tbl_memo order by id desc")
    public List<MemoDTO> selectALL();

    // ${} 는 값을 SQL 문자열에 그대로 붙임(컬럼 이름처럼 ? 로 바인딩할 수 없는 곳에 사용). 사용자 입력을 넣으면 SQL 인젝션 위험이 있어 허용된 값만 넘겨야 함
    // 매개변수가 두 개 이상이면 @Param 으로 이름을 붙여 #{keyword}, ${type} 으로 사용
    @Select("select * from tbl_memo where ${type} like concat('%',#{keyword},'%')")
    public List<MemoDTO> selectAllContains(@Param(value = "type") String type,@Param("keyword") String keyword);

    // @Results, @Result : 조회 결과의 컬럼(column)을 결과 객체의 필드(property)에 연결하는 규칙
    @Results(id="MemoResultMap",value={
            @Result(property = "text",column = "text"),
            @Result(property = "writer",column = "writer")
    })
    @Select("select text,writer from tbl_memo")
    public List<Map<String,Object>> selectAllWithResultMap();

    // ===== XML 로 SQL 작성 (resources/mapper/MemoMapper.xml 의 id 와 같은 이름) =====
    public int insertXML(MemoDTO memoDTO);
    public int updateXML(MemoDTO memoDTO);
    public int deleteXML(Long id);
    public MemoDTO selectOneXML(Long id);
    public List<MemoDTO> selectAllXML();
    public List< Map<String,Object> > selectAllMapXML();

    // ===== 동적 SQL : 조건에 따라 SQL 이 달라짐 =====
    public List< Map<String,Object> > selectAllIfXML(Map<String,Object> param);
    public List< Map<String,Object> > selectAllChooseXML(Map<String,Object> param);
    public List< Map<String,Object> > selectAllIfAndXML(Map<String,Object> param);
    public List< Map<String,Object> > selectForEachAnd(Map<String,Object> param);
}
