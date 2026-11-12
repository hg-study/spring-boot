package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// =======================================
// 애플리케이션 시작 클래스
// main 메서드로 스프링 부트를 실행
// =======================================

// @SpringBootApplication : 설정(@Configuration), 자동 설정(@EnableAutoConfiguration), 컴포넌트 검색(@ComponentScan)을 합친 어노테이션
// 이 클래스가 있는 패키지(com.example.demo)와 그 아래 패키지를 검색해 Bean 으로 등록함
@SpringBootApplication
// @EnableScheduling : @Scheduled 어노테이션을 인식해 스케줄러를 동작시킴
@EnableScheduling
public class DemoApplication {

	public static void main(String[] args) {
		// 내장 Tomcat 을 띄우고 스프링 컨테이너를 만들어 애플리케이션을 시작함
		SpringApplication.run(DemoApplication.class, args);
	}

}
