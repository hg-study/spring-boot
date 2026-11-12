package com.example.demo;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

// =======================================
// war 배포용 초기화 클래스
// 외부 Tomcat 에서 스프링 부트를 시작하게 연결
// =======================================

// 외부 Tomcat 에 war 파일로 배포할 때의 진입점. 내장 Tomcat 으로 실행할 때는 사용되지 않음
public class ServletInitializer extends SpringBootServletInitializer {

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(DemoApplication.class);
	}

}
