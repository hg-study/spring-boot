package com.example.demo.Controller;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// =======================================
// REST 기본 컨트롤러
// 문자열, JSON, XML, 응답 상태코드를 반환하는 방법
// =======================================

// @RestController : @Controller + @ResponseBody. 반환값이 뷰 이름이 아니라 응답 본문(body)으로 바로 나감
// 문자열은 그대로, 객체는 HttpMessageConverter 가 JSON 이나 XML 로 변환해 보냄
// produces : 응답의 Content-Type. 요청의 Accept 헤더와 맞아야 함
@RestController
@Slf4j
@RequestMapping("/rest")
public class RestBasicController {

    // 문자열 응답
    @GetMapping(value="/getText",produces = MediaType.TEXT_PLAIN_VALUE)
    public String t1(){
        log.info("GET /rest/getText");
        return "HELLOWORLD";
    }

    // 객체를 JSON 으로 응답 (Jackson 이 변환)
    @GetMapping(value="/getJson",produces = MediaType.APPLICATION_JSON_VALUE)
    public MemoDTO t2(){
        log.info("GET /rest/getJson");
        return new MemoDTO(1L,"title1","text1","a@a.com", LocalDateTime.now());
    }

    // 같은 객체를 XML 로 응답. jackson-dataformat-xml 의존성이 있어야 함
    @GetMapping(value="/getXml",produces = MediaType.APPLICATION_XML_VALUE)
    public MemoDTO t3(){
        log.info("GET /rest/getXml");
        return new MemoDTO(1L,"title1","text1","a@a.com", LocalDateTime.now());
    }

    // 목록은 JSON 배열로 응답
    @GetMapping(value="/getListJson",produces = MediaType.APPLICATION_JSON_VALUE)
    public List<MemoDTO> t4(){
        log.info("GET /rest/getListJson");
        List<MemoDTO> list = new ArrayList<>();
        for(long i=0;i<10;i++){
            list.add(new MemoDTO(i,"t"+i,"t"+i,"w"+i,LocalDateTime.now()));
        }
        return list;
    }

    @GetMapping(value="/getListXml",produces = MediaType.APPLICATION_XML_VALUE)
    public List<MemoDTO> t5(){
        log.info("GET /rest/getListXml");
        List<MemoDTO> list = new ArrayList<>();
        for(long i=0;i<10;i++){
            list.add(new MemoDTO(i,"t"+i,"t"+i,"w"+i,LocalDateTime.now()));
        }
        return list;
    }

    // ResponseEntity : 본문과 함께 HTTP 상태코드, 헤더를 직접 정해서 응답함
    // show 가 true 이면 200, false 이면 502 상태코드로 응답
    @GetMapping(value="/getListJson2/{show}",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<MemoDTO>> t6(@PathVariable("show") boolean show){
        log.info("GET /rest/getListJson2..." + show);
        List<MemoDTO> list = new ArrayList<>();
        for(long i=0;i<10;i++){
            list.add(new MemoDTO(i,"t"+i,"t"+i,"w"+i,LocalDateTime.now()));
        }
        if(show)
            return ResponseEntity.status(HttpStatus.OK).body(list);
        else
            return new ResponseEntity<>(null, HttpStatus.BAD_GATEWAY);
    }
}
