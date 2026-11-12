package com.example.demo.Controller;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import com.example.demo.Domain.Common.Dtos.PageDTO;
import com.example.demo.Domain.Common.Service.MemoService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

// =======================================
// 메모 REST 컨트롤러
// 화면(뷰) 요청과 JSON 요청(REST)을 한 컨트롤러에서 처리하고 CORS 를 허용
// =======================================

// CORS(Cross-Origin Resource Sharing) : 다른 출처(주소, 포트)의 페이지가 이 서버에 요청할 수 있게 허용하는 설정
// 브라우저는 출처가 다르면 기본적으로 응답을 막음. React 같은 별도 서버의 화면에서 호출할 때 필요
// originPatterns 허용할 출처 패턴, allowCredentials 쿠키 등 인증정보 허용(세션 기반이면 true, 토큰 기반이면 false)
@Controller
@Slf4j
@RequestMapping("/memo")
@CrossOrigin(
        originPatterns = {
                "http://192.168.10.*:[*]",      // 192.168.10.x 대역의 모든 포트
                "http://localhost:[*]"          // 로컬의 모든 포트
        },
        allowCredentials = "false",
        allowedHeaders = {"Content-Type","application/json"},
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE}
)
public class MemoRestController {

    @Autowired
    private MemoService memoService;

    @ExceptionHandler
    public String SQLExceptionHandler(Exception e , Model model){
        log.error("MEMO SQLEXCEPTION.." + e);
        model.addAttribute("ex",e.getMessage());
        e.printStackTrace();
        return "memo/error";
    }

    // ===== REST 화면 : 같은 REST API 를 XHR, fetch, jQuery, axios 로 호출하는 화면들 =====

    @GetMapping("/rest/xhr")
    public String restIndex_xhr(){
        log.info("GET /memo/rest/xhr");
        return "memo/rest/xhr";
    }

    @GetMapping("/rest/fetch")
    public String restIndex_fetch(){
        log.info("GET /memo/rest/fetch");
        return "memo/rest/fetch";
    }

    @GetMapping("/rest/jquery")
    public String restIndex_jquery(){
        log.info("GET /memo/rest/jquery");
        return "memo/rest/jquery";
    }

    @GetMapping("/rest/axios")
    public String restIndex_axios(){
        log.info("GET /memo/rest/axios");
        return "memo/rest/axios";
    }

    // ===== REST API : JSON 으로 요청을 받고 JSON 으로 응답 =====

    // @ResponseBody : 반환값을 뷰 이름이 아니라 응답 본문으로 보냄(이 클래스는 @Controller 이므로 메서드마다 붙임)
    // consumes : 요청의 Content-Type 이 JSON 일 때만 처리. 요청에 Content-Type: application/json 헤더를 꼭 보내야 함
    // 목록 조회 (GET /memo/rest/list?pageNo=0&amount=10)
    @ResponseBody
    @GetMapping(value = "/rest/list" , consumes = MediaType.APPLICATION_JSON_VALUE,produces =  MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity< Map<String,Object>  > rest_list_get(PageDTO pageDTO) throws Exception {
        log.info("GET /rest/list..."+pageDTO);
        Map<String,Object> responseMap = new HashMap<>();

        // 서비스(+페이징 처리)
        Map<String,Object> r = memoService.getMemoList(pageDTO);

        responseMap.put("page",r.get("page")   );
        responseMap.put("list",r.get("list")    );
        responseMap.put("pageBlock",r.get("pageBlock")  );

        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }

    // 등록 (POST /memo/rest/add). @RequestBody 가 JSON 본문을 MemoDTO 로 바꾸고 @Valid 로 검증
    // 검증에 실패하면 필드별 메시지를 JSON 으로 담아 400(Bad Request)으로 응답
    @ResponseBody
    @PostMapping(value = "/rest/add",consumes = MediaType.APPLICATION_JSON_VALUE,produces =  MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity< Map<String,Object>  > memoAddPost_rest( @RequestBody @Valid MemoDTO memoDTO, BindingResult bindingResult) throws Exception {
        Map<String,Object> responseMap = new HashMap<>();
        // 1. 파라미터 받기
        log.info("POST /memo/rest/add..." + memoDTO);

        // 2. 유효성 검증
        if(bindingResult.hasErrors()){
            for(FieldError error  : bindingResult.getFieldErrors()){
                log.info("Error Field : "+error.getField()+" Error Message : "+error.getDefaultMessage());
                responseMap.put(error.getField(),error.getDefaultMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseMap);
        }

        // 3. 서비스 실행
        memoService.memoRegistration(memoDTO);

        // 4. 응답 : 화면 이동 대신 결과 메시지를 JSON 으로 돌려줌
        responseMap.put("message","메모추가 성공!");
        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }

    // 수정 (PUT /memo/rest/update). 자원 전체를 교체하는 요청
    @ResponseBody
    @PutMapping(value = "/rest/update",consumes = MediaType.APPLICATION_JSON_VALUE,produces =  MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity< Map<String,Object>  > memoUpdatePut_rest( @RequestBody @Valid MemoDTO memoDTO, BindingResult bindingResult) throws Exception {
        Map<String,Object> responseMap = new HashMap<>();
        log.info("PUT /memo/rest/update..." + memoDTO);

        if(bindingResult.hasErrors()){
            for(FieldError error  : bindingResult.getFieldErrors()){
                log.info("Error Field : "+error.getField()+" Error Message : "+error.getDefaultMessage());
                responseMap.put(error.getField(),error.getDefaultMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseMap);
        }

        memoService.updateMemo(memoDTO);

        responseMap.put("message","메모수정 성공!");
        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }

    // 삭제 (DELETE /memo/rest/delete). 삭제할 id 를 JSON 본문으로 받음
    @ResponseBody
    @DeleteMapping(value = "/rest/delete",consumes = MediaType.APPLICATION_JSON_VALUE,produces =  MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity< Map<String,Object>  > memoDelete_rest( @RequestBody MemoDTO dto) throws Exception {
        Map<String,Object> responseMap = new HashMap<>();
        log.info("DELETE /memo/rest/delete..." + dto.getId());

        memoService.removeMemo(dto.getId());

        responseMap.put("message","메모삭제 성공!");
        return ResponseEntity.status(HttpStatus.OK).body(responseMap);
    }

    // ===== 일반 화면 요청 (10 단계의 컨트롤러와 같은 동작) =====

    @GetMapping("/add")
    public void memoAdd() {
        log.info("GET /memo/add...");
    }

    @PostMapping("/add")
    public String memoAddPost(@Valid MemoDTO memoDTO, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) throws Exception {
        log.info("POST /memo/add..." + memoDTO);

        if(bindingResult.hasErrors()){
            for(FieldError error  : bindingResult.getFieldErrors()){
                log.info("Error Field : "+error.getField()+" Error Message : "+error.getDefaultMessage());
                model.addAttribute(error.getField(),error.getDefaultMessage());
            }
            return "memo/add";
        }

        boolean isRegistration = memoService.memoRegistration(memoDTO);
        if(isRegistration)
            redirectAttributes.addFlashAttribute("message","메모추가 성공!");
        return "redirect:/memo/list";
    }

    @GetMapping("/list")
    public void list_get(PageDTO pageDTO, Model model) throws Exception {
        log.info("GET /memo/list..."+pageDTO);
        Map<String,Object> r = memoService.getMemoList(pageDTO);

        model.addAttribute("page",r.get("page"));
        model.addAttribute("list",r.get("list"));
        model.addAttribute("pageBlock",r.get("pageBlock"));
    }

    @GetMapping("/update")
    public void memo_update(Long id,Model model) throws Exception {
        log.info("GET /memo/update...." + id);
        MemoDTO dto = memoService.getMemo(id);
        model.addAttribute("dto",dto);
    }

    @PostMapping("/update")
    public String memo_update_post(MemoDTO dto,Model model,RedirectAttributes redirectAttributes) throws Exception {
        log.info("POST /memo/update...." + dto);
        boolean isUpdated = memoService.updateMemo(dto);
        if(isUpdated)
            redirectAttributes.addFlashAttribute("message",dto.getId() + " 업데이트 성공!");
        return "redirect:/memo/list";
    }

    @GetMapping("/delete")
    public String memo_delete(Long id,RedirectAttributes redirectAttributes) throws Exception {
        log.info("GET /memo/delete...." + id);
        boolean isRemoved = memoService.removeMemo(id);
        if(isRemoved)
            redirectAttributes.addFlashAttribute("message",id + " 삭제 성공!");
        return "redirect:/memo/list";
    }
}
