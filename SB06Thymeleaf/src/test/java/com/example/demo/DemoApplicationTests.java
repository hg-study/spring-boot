package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// =======================================
// 컨텍스트 로딩 테스트
// 스프링 컨테이너가 정상적으로 뜨는지 확인
// =======================================

// @SpringBootTest : 스프링 컨테이너를 실제로 띄워서 테스트함
@SpringBootTest
class DemoApplicationTests {

	// contextLoads : 스프링 컨테이너가 오류 없이 만들어지는지만 확인함
	@Test
	void contextLoads() {
	}

}
