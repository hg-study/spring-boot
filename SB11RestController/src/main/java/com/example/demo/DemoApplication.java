package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

// =======================================
// 애플리케이션 시작 클래스
// main 메서드로 스프링 부트를 실행
// =======================================

// @SpringBootApplication : 설정(@Configuration), 자동 설정(@EnableAutoConfiguration), 컴포넌트 검색(@ComponentScan)을 합친 어노테이션
// 이 클래스가 있는 패키지(com.example.demo)와 그 아래 패키지를 검색해 Bean 으로 등록함
@SpringBootApplication
// Page 객체를 JSON 으로 변환할 때 내부 구현 대신 안정된 DTO 형식(content, page 정보)으로 직렬화함
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class DemoApplication {

	public static void main(String[] args) {
		// 내장 Tomcat 을 띄우고 스프링 컨테이너를 만들어 애플리케이션을 시작함
		SpringApplication.run(DemoApplication.class, args);
	}

}
