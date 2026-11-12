package com.example.demo.Domain.Common.Mapper;

import com.example.demo.Domain.Common.Dtos.ProductDTO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

// =======================================
// 상품 매퍼 (연습문제)
// 어노테이션 SQL 과 XML 동적 SQL 로 tbl_product 를 처리
// =======================================

// DB : MySQL testdb, 테이블 tbl_product(id, pname, price, stock)
// XML 매퍼 위치 : src/main/resources/mapper/ProductMapper.xml
@Mapper
public interface ProductMapper {

    // 어노테이션으로 INSERT
    @Insert("insert into tbl_product values(#{id},#{pname},#{price},#{stock})")
    int insert(ProductDTO dto);

    // 전체 조회
    @Select("select * from tbl_product")
    List<ProductDTO> selectAll();

    // 단건 조회
    @Select("select * from tbl_product where id=#{id}")
    ProductDTO selectOne(Long id);

    // 수정
    @Update("update tbl_product set pname=#{pname},price=#{price},stock=#{stock} where id=#{id}")
    int update(ProductDTO dto);

    // 삭제
    @Delete("delete from tbl_product where id=#{id}")
    int delete(Long id);

    // ===== XML 매퍼 =====

    // XML 로 전체 조회 (ProductMapper.xml 의 selectAllXML)
    List<ProductDTO> selectAllXML();

    // 동적 SQL 검색 (XML). param 의 keyword 는 상품명 LIKE, minStock 은 재고 이상. 조건이 없으면 전체 조회
    List<Map<String, Object>> searchXML(Map<String, Object> param);
}
