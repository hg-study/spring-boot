package com.example.demo.Controller;

import com.example.demo.Domain.Common.Dtos.BookRestDTO;
import com.example.demo.Domain.Common.Dtos.PageDTO;
import com.example.demo.Domain.Common.Service.BookRestService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

// =======================================
// 도서 REST 컨트롤러 (연습문제)
// 도서의 등록, 목록, 수정, 삭제를 JSON 으로 처리하고 네 가지 방식의 화면을 제공
// =======================================

// 메모 REST 컨트롤러(MemoRestController)의 구조를 도서에 맞게 만든 연습문제
@Controller
@Slf4j
@RequestMapping("/book")
public class BookRestController {

    @Autowired
    private BookRestService bookService;

    // 예외가 나면 로그를 남기고 메시지를 담아 오류 화면으로 보냄
    @ExceptionHandler
    public String exceptionHandler(Exception e , Model model){
        log.error("BOOK EXCEPTION.." + e);
        model.addAttribute("ex",e.getMessage());
        return "book/error";
    }

    // ===== REST 화면 : XHR, fetch, jQuery ajax, axios 로 같은 API 를 호출하는 화면 =====

    @GetMapping("/rest/xhr")
    public String restIndex_xhr(){
        return "book/rest/xhr";
    }

    @GetMapping("/rest/fetch")
    public String restIndex_fetch(){
        return "book/rest/fetch";
    }

    @GetMapping("/rest/ajax")
    public String restIndex_ajax(){
        return "book/rest/ajax";
    }

    @GetMapping("/rest/axios")
    public String restIndex_axios(){
        return "book/rest/axios";
    }

    // ===== REST API =====

    // 목록 : 서비스 결과의 page, list, pageBlock 을 Map 에 담아 200 으로 응답
    @ResponseBody
    @GetMapping(value = "/rest/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,Object>> list(PageDTO pageDTO) throws Exception {
        Map<String,Object> r = bookService.getBookList(pageDTO);
        Map<String,Object> responseMap = new HashMap<>();
        responseMap.put("page", r.get("page"));
        responseMap.put("list", r.get("list"));
        responseMap.put("pageBlock", r.get("pageBlock"));
        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }

    // 등록 : 검증 실패 시 필드별 메시지를 400 으로 응답
    @ResponseBody
    @PostMapping(value = "/rest/add", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,Object>> add(@RequestBody @Valid BookRestDTO dto, BindingResult bindingResult) throws Exception {
        Map<String,Object> responseMap = new HashMap<>();
        if(bindingResult.hasErrors()){
            for(FieldError error : bindingResult.getFieldErrors()){
                responseMap.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseMap);
        }
        bookService.bookRegistration(dto);
        responseMap.put("message","도서추가 성공!");
        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }

    // 수정 : 등록과 같은 방식
    @ResponseBody
    @PutMapping(value = "/rest/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,Object>> update(@RequestBody @Valid BookRestDTO dto, BindingResult bindingResult) throws Exception {
        Map<String,Object> responseMap = new HashMap<>();
        if(bindingResult.hasErrors()){
            for(FieldError error : bindingResult.getFieldErrors()){
                responseMap.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseMap);
        }
        bookService.updateBook(dto);
        responseMap.put("message","도서수정 성공!");
        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }

    // 삭제 : 본문의 bookCode 로 삭제
    @ResponseBody
    @DeleteMapping(value = "/rest/delete", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,Object>> delete(@RequestBody BookRestDTO dto) throws Exception {
        bookService.removeBook(dto.getBookCode());
        Map<String,Object> responseMap = new HashMap<>();
        responseMap.put("message","도서삭제 성공!");
        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }
}
