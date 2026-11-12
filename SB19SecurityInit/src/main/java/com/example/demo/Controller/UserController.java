package com.example.demo.Controller;

import com.example.demo.Domain.Common.Dtos.UserDTO;
import com.example.demo.Domain.Common.Entity.User;
import com.example.demo.Domain.Common.Repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

// =======================================
// 사용자 컨트롤러
// 로그인, 회원가입 화면과 권한별 화면
// =======================================

@Controller
@Slf4j
public class UserController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public void login(){
        log.info("★ GET /login...");
    }
    @GetMapping("/join")
    public void join_get(){
        log.info("★ GET /join");
    }
    // 회원가입 : 비밀번호는 반드시 PasswordEncoder 로 암호화해 저장하고 기본 권한은 ROLE_USER
    @PostMapping("/join")
    public String join_post(UserDTO userDTO){
        log.info("★ POST /join...{}",userDTO);
        User user = User.builder()
                .username(userDTO.getUsername())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .role("ROLE_USER")
                .build();
        userRepository.save(user);
        return "redirect:/login";
    }

    // 아래 세 주소는 SecurityConfig 의 권한 규칙으로 보호됨
    @GetMapping("/user")
    public void user(){
        log.info("★ >> GET /user");
    }
    @GetMapping("/manager")
    public void manager(){
        log.info("★ GET /manager");
    }
    @GetMapping("/admin")
    public void admin(){
        log.info("★ GET /admin");
    }
}
