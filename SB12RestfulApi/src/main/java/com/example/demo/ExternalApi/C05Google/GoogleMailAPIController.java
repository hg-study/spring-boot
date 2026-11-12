package com.example.demo.ExternalApi.C05Google;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

// =======================================
// 구글 메일
// SMTP 로 메일 발송
// =======================================

// 구글 SMTP 로 메일 발송. application.properties 의 spring.mail.* 설정(Gmail 주소와 앱 비밀번호)을 JavaMailSender 가 사용함
@Controller
@Slf4j
@RequestMapping("/google/mail")
public class GoogleMailAPIController {

    @Autowired
    JavaMailSender javaMailSender;

    @ResponseBody
    @GetMapping("/{recv}/{text}")
    public void send_mail(
            @PathVariable String recv,
            @PathVariable String text
    ){
        log.info("GET /google/mail....{},{}",recv,text);
        log.info("javaMailSender....{}",javaMailSender);

        // SimpleMailMessage : 텍스트만 있는 간단한 메일. 받는 사람, 제목, 본문을 지정
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recv);
        message.setSubject("[WEB발신] 메일 테스트");
        message.setText(text);

        javaMailSender.send(message);
    }

}
