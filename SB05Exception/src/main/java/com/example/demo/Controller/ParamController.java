package com.example.demo.Controller;

import com.example.demo.Dtos.PersonDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Map;

// =======================================
// 파라미터 컨트롤러
// 요청 파라미터를 받는 방법과 뷰로 값을 전달하는 방법
// =======================================

// @RequestMapping("/param") : 이 컨트롤러의 모든 주소 앞에 /param 이 붙음
@Controller
@Slf4j
@RequestMapping(value = "/param")
public class ParamController {

    // ===== 사용자가 보낸 파라미터를 서버가 받는 방법 =====

    // p01 : @RequestParam(required = false) 는 파라미터가 없어도 오류 없이 null 로 받음. 기본값은 required = true 라서 없으면 400 오류
    // @GetMapping("/p01") 은 @RequestMapping(value = "/p01", method = RequestMethod.GET) 과 같은 의미
    // 테스트 주소: http://localhost:8090/param/p01?name=홍길동
    @GetMapping("/p01")
    public String paramHandler_1(@RequestParam(required = false) String name){
        log.info("GET /param/p01.."+name);
        return "param/page01";
        //WEB-INF/views/param/page01.jsp
    }

    // p02 : @RequestParam(name = "username") 은 파라미터 이름과 변수 이름이 다를 때 파라미터 이름을 지정함. @PostMapping 은 POST 전용
    // form 이 필요하므로 Postman 으로 확인
    // 테스트 주소: http://localhost:8090/param/p02
    @PostMapping("/p02")
    public String paramHandler_2(@RequestParam(name="username") String name){
        log.info("POST /param/p02.."+name);
        return "param/page02";
        //WEB-INF/views/param/page02.jsp
    }

    // p03 : String, int 같은 단순 타입은 @RequestParam 을 생략해도 이름이 같은 파라미터를 받음
    // 테스트 주소: http://localhost:8090/param/p03?name=홍길동
    @RequestMapping(value="/p03",method = RequestMethod.GET)
    public String paramHandler_3(String name){
        log.info("GET /param/p03.."+name);
        return "param/page03";
        //WEB-INF/views/param/page03.jsp
    }

    // p04 : 여러 파라미터를 각각 받음. int 는 문자열에서 자동으로 형변환되고, 숫자가 아닌 값이면 400 오류
    // 테스트 주소: http://localhost:8090/param/p04?name=홍길동&age=10&addr=대구
    @RequestMapping(value="/p04",method = RequestMethod.GET)
    public String paramHandler_4(
            @RequestParam String name,
            @RequestParam int age,
            @RequestParam String addr

    ){
        log.info("GET /param/p04.."+name+" "+age+" "+addr);
        return "param/page04";
    }

    // p05 : @ModelAttribute 는 파라미터를 DTO 의 같은 이름 필드에 채워 줌(커맨드 객체). setter 로 값을 넣으므로 기본 생성자와 setter 가 필요
    // 테스트 주소: http://localhost:8090/param/p05?name=홍길동&age=10&addr=대구
    @RequestMapping(value="/p05",method = RequestMethod.GET)
    public String paramHandler_5(@ModelAttribute PersonDTO dto){
        log.info("GET /param/p05.."+dto);
        return "param/page05";
    }

    // p06 : 사용자 정의 클래스는 @ModelAttribute 를 생략해도 커맨드 객체로 처리됨
    // 테스트 주소: http://localhost:8090/param/p06?name=홍길동&age=10&addr=대구
    @RequestMapping(value="/p06",method = RequestMethod.GET)
    public String paramHandler_6(PersonDTO dto){
        log.info("GET /param/p06.."+dto);
        return "param/page06";
    }

    // p07 : @PathVariable 은 주소 경로의 {name} 자리에 있는 값을 변수로 받음(REST 방식 주소)
    // 테스트 주소: http://localhost:8090/param/p07/홍길동/10/대구
    @RequestMapping(value="/p07/{name}/{age}/{addr}",method = RequestMethod.GET)
    public String paramHandler_7(
            @PathVariable String name,
            @PathVariable int age,
            @PathVariable String addr

    ){
        log.info("GET /param/p07.."+name+" "+age+" "+addr);
        return "param/page07";
    }

    // p08 : 경로 변수의 이름이 DTO 필드 이름과 같으면 DTO 로 한 번에 받을 수 있음
    // 테스트 주소: http://localhost:8090/param/p08/홍길동/10/대구
    @RequestMapping(value="/p08/{name}/{age}/{addr}",method = RequestMethod.GET)
    public String paramHandler_8(PersonDTO dto){
        log.info("GET /param/p08.."+dto);
        return "param/page08";
    }
    // @RequestParam, @ModelAttribute : form 으로 전달된 값을 받음(form-data 도 가능, JSON 은 받을 수 없음)
    // @RequestBody : 요청 본문 전체를 읽어 객체로 바꿈. JSON, 파일 데이터를 받는 비동기 요청에 씀

    // p09 : POST form 값을 @ModelAttribute 로 받음. form 이 필요하므로 Postman 으로 확인
    // 테스트 주소: http://localhost:8090/param/p09
    @RequestMapping(value="/p09",method = RequestMethod.POST)
    public String paramHandler_rp(@ModelAttribute PersonDTO dto){
        log.info("POST /param/p09.."+dto);
        return "param/page09";
    }

    // p10 : @RequestBody 는 JSON 본문을 DTO 로 변환해 받음
    // Postman 설정 : Content-Type 을 application/json 으로 하고 Body 에서 raw 를 선택해 JSON 형식으로 입력
    // 테스트 주소: http://localhost:8090/param/p10
    @RequestMapping(value="/p10",method = RequestMethod.POST)
    public String paramHandler_rb(@RequestBody PersonDTO dto){
        log.info("POST /param/p10.."+dto);
        return "param/page10";
    }

    // ===== 서버가 뷰(JSP)로 값을 전달하는 방법 =====

    // p11 : Model 에 addAttribute 로 담은 값은 뷰(JSP)에서 ${name} 으로 꺼낼 수 있음. 요청 처리는 4단계(파라미터 받기, 유효성 검증, 서비스, 뷰 이동)로 나눠 생각함
    // 테스트 주소: http://localhost:8090/param/p11?name=홍길동&age=10&addr=대구
    @RequestMapping(value="/p11",method = RequestMethod.GET)
    public String paramHandler_11(PersonDTO dto, Model model){
        log.info("GET /param/p11.."+dto);

        // 1 파라미터 받기(o)

        // 2 유효성 검증(x)

        // 3 서비스(x)

        // 4 뷰로 이동(+값 전달)
        model.addAttribute("name",dto.getName());
        model.addAttribute("age",dto.getAge());
        model.addAttribute("addr",dto.getAddr());
        model.addAttribute("now", LocalDateTime.now());

        return "param/page11";
    }

    // p12 : DTO 를 통째로 담으면 뷰에서 ${dto.name} 처럼 필드를 꺼낼 수 있음
    // 테스트 주소: http://localhost:8090/param/p12?name=홍길동&age=10&addr=대구
    @RequestMapping(value="/p12",method = RequestMethod.GET)
    public String paramHandler_12(PersonDTO dto, Model model){
        log.info("GET /param/p12.."+dto);

        // 1 파라미터 받기(o)

        // 2 유효성 검증(x)

        // 3 서비스(x)

        // 4 뷰로 이동(+값 전달)
        model.addAttribute("dto",dto);
        model.addAttribute("now", LocalDateTime.now());

        return "param/page12";
    }

    // p13 : ModelAndView 는 뷰에 전달할 값(addObject)과 뷰 이름(setViewName)을 함께 담아 반환함
    // 테스트 주소: http://localhost:8090/param/p13?name=홍길동&age=10&addr=대구
    @RequestMapping(value="/p13",method = RequestMethod.GET)
    public ModelAndView paramHandler_13(PersonDTO dto){
        log.info("GET /param/p13.."+dto);

        // 1 파라미터 받기(o)

        // 2 유효성 검증(x)

        // 3 서비스(x)

        // 4 뷰로 이동(+값 전달)
        ModelAndView modelAndView = new ModelAndView();

        modelAndView.addObject("dto",dto);
        modelAndView.addObject("now", LocalDateTime.now());

        modelAndView.setViewName("param/page13");
        
        return modelAndView;
    }

    // ===== 서블릿 객체를 직접 사용하는 방법 =====

    // p14 : 서블릿의 HttpServletRequest, HttpServletResponse 를 직접 받아 JSP 때처럼 처리함. 반환 타입이 void 이고 forward 로 직접 이동함
    // 테스트 주소: http://localhost:8090/param/p14?name=홍길동&age=10&addr=대구
    @RequestMapping(value="/p14",method = RequestMethod.GET)
    public void paramHandler_14(HttpServletRequest request, HttpServletResponse response) throws Exception {
        log.info("GET /param/p14..");

        // 1 파라미터 받기(o)
        String name = request.getParameter("name");

        int age = -1;
        if(request.getParameter("age") != null)
            age = Integer.parseInt(request.getParameter("age"));

        String addr = request.getParameter("addr");
        // 2 유효성 검증(x)

        // 3 서비스(x)

        // 4 뷰로 이동(+값 전달)
        PersonDTO dto = new PersonDTO(name,age,addr);
        request.setAttribute("dto", dto);
        request.setAttribute("now", LocalDateTime.now());
        request.getRequestDispatcher("/WEB-INF/views/param/page14.jsp").forward(request,response);


    }

    // ===== Forward 와 Redirect =====

    // forward : 서버 안에서 다른 주소로 요청을 넘김. 주소창은 바뀌지 않고 Model 에 담은 값이 다음 단계까지 유지됨
    // 테스트 주소: http://localhost:8090/param/forward/init
    @GetMapping("/forward/init")
    public String forward_init_handler(Model model){
        log.info("GET /param/forward/init...");
        model.addAttribute("init","init_value");
        return "forward:/param/forward/step1";
    }

    // 테스트 주소: http://localhost:8090/param/forward/init
    @GetMapping("/forward/step1")
    public String forward_step1_handler(Model model){
        log.info("GET /param/forward/step1...");
        model.addAttribute("step1","step1_value");
        return "forward:/param/forward/step2";
    }

    // 테스트 주소: http://localhost:8090/param/forward/init
    @GetMapping("/forward/step2")
    public String forward_step2_handler(Model model){
        log.info("GET /param/forward/step2...");
        model.addAttribute("step2","step2_value");
        return "param/forward/step2";
    }

    // ------------------------------------------------------------

    // redirect : 브라우저가 새로 요청하게 함. 주소창이 바뀌고 Model 값은 사라지므로 RedirectAttributes 로 전달함
    // addAttribute 는 쿼리 스트링에 붙이고, addFlashAttribute 는 세션에 잠깐 저장했다가 다음 요청 한 번만 쓰고 지움
    // 테스트 주소: http://localhost:8090/param/redirect/init
    @GetMapping("/redirect/init")
    public String redirect_init_handler(Model model, RedirectAttributes redirectAttributes){
        log.info("GET /param/redirect/init...");

        // redirectAttributes.addAttribute("init", "init_value");   // 쿼리 스트링으로 전달
        redirectAttributes.addFlashAttribute("init", "init_value");   // 세션 기반으로 한 번만 전달
        return "redirect:/param/redirect/step1";
    }

    // 테스트 주소: http://localhost:8090/param/redirect/init
    @GetMapping("/redirect/step1")
    public String redirect_step1_handler(Model model, RedirectAttributes redirectAttributes){
        log.info("GET /param/redirect/step1...");
        redirectAttributes.addFlashAttribute("step1", "step1_value");   // 세션 기반으로 한 번만 전달

        return "redirect:/param/redirect/step2";
    }

    // 테스트 주소: http://localhost:8090/param/redirect/init
    @GetMapping("/redirect/step2")
    public String redirect_step2_handler(Model model){
        log.info("GET /param/redirect/step2...");
        model.addAttribute("step2","step2_value");
        return "param/redirect/step2";
    }

    // ===== Map 으로 받기 =====

    // Map 으로 받으면 어떤 파라미터가 올지 모를 때 전부 받을 수 있음. @RequestParam 은 쿼리 스트링과 form, @RequestBody 는 JSON 본문을 Map 으로 받음
    // 테스트 주소: http://localhost:8090/param/mso?m=1&n=2&k=3&d=4
    @GetMapping("/mso")
    public void mapStringObjectParamTest(@RequestParam Map<String,Object> param){
        log.info("GET /param/mso..." + param);
    }

    // POST 는 JSON 본문으로 요청. 테스트 주소: http://localhost:8090/param/mso
    @PostMapping("/mso")
    public void mapStringObjectParamTest_Post(@RequestBody Map<String,Object> param){
        log.info("POST /param/mso..." + param);
    }
}
