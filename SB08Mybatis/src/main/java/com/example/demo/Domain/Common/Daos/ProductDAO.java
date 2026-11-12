package com.example.demo.Domain.Common.Daos;

import com.example.demo.Domain.Common.Dtos.ProductDTO;
import com.example.demo.Domain.Common.Mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// =======================================
// 상품 DAO (연습문제)
// ProductMapper 를 감싸 컨트롤러에 제공하는 계층
// =======================================

// 흐름 : ProductController -> ProductDAO -> ProductMapper(@Mapper / XML)
@Repository
@Slf4j
public class ProductDAO {

    // 매퍼는 @Mapper 로 자동 등록되므로 주입받아 사용
    @Autowired
    private ProductMapper productMapper;

    public int insert(ProductDTO dto) {
        log.info("ProductDAO.insert..." + dto);
        return productMapper.insert(dto);
    }

    public List<ProductDTO> selectAll() {
        log.info("ProductDAO.selectAll...");
        return productMapper.selectAllXML();
    }

    public ProductDTO selectOne(Long id) {
        log.info("ProductDAO.selectOne... id=" + id);
        return productMapper.selectOne(id);
    }

    public int update(ProductDTO dto) {
        log.info("ProductDAO.update..." + dto);
        return productMapper.update(dto);
    }

    public int delete(Long id) {
        log.info("ProductDAO.delete... id=" + id);
        return productMapper.delete(id);
    }

    // 검색 : keyword 와 minStock 을 Map 으로 묶어 동적 SQL(searchXML)에 전달
    public List<Map<String, Object>> search(String keyword, Integer minStock) {
        log.info("ProductDAO.search... keyword=" + keyword + ", minStock=" + minStock);
        Map<String, Object> param = new HashMap<>();
        param.put("keyword", keyword);
        param.put("minStock", minStock);
        return productMapper.searchXML(param);
    }
}
