package com.example.demo.Controller;

import com.example.demo.Domain.Common.Daos.ProductDAO;
import com.example.demo.Domain.Common.Dtos.ProductDTO;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// =======================================
// 상품 컨트롤러 (연습문제)
// 상품 목록 검색과 등록
// =======================================

// 흐름 : ProductController -> ProductDAO -> ProductMapper(@Mapper / XML)
// 화면 : templates/product/list.html, add.html. 서버 포트 8090
// 준비 : create table tbl_product(id bigint primary key, pname varchar(100), price int, stock int);
@Controller
@Slf4j
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductDAO productDAO;

    // 목록과 검색 : 결과를 list 로, 검색어는 폼에 다시 채우도록 함께 화면에 전달
    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer minStock,
                       Model model) {
        log.info("GET /product/list... keyword=" + keyword + ", minStock=" + minStock);
        model.addAttribute("list", productDAO.search(keyword, minStock));
        model.addAttribute("keyword", keyword);
        model.addAttribute("minStock", minStock);
        return "product/list";
    }

    // 등록 폼. 반환 타입이 void 이므로 templates/product/add.html 이 열림
    @GetMapping("/add")
    public void add() {
        log.info("GET /product/add...");
    }

    // 등록 처리 : 검증에 실패하면 폼으로 되돌리고, 성공하면 저장한 뒤 메시지와 함께 목록으로 redirect
    @PostMapping("/add")
    public String addPost(@Valid ProductDTO productDTO, BindingResult bindingResult,
                          Model model, RedirectAttributes redirectAttributes) {
        log.info("POST /product/add..." + productDTO);

        if (bindingResult.hasErrors()) {
            for (FieldError error : bindingResult.getFieldErrors()) {
                model.addAttribute(error.getField(), error.getDefaultMessage());
            }
            return "product/add";
        }

        productDAO.insert(productDTO);
        redirectAttributes.addFlashAttribute("message", "상품추가 성공!");
        return "redirect:/product/list";
    }
}
