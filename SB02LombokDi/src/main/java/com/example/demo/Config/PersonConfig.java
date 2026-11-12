package com.example.demo.Config;

import com.example.demo.Dtos.PersonDTO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// =======================================
// 사람 설정
// @Bean 메서드로 PersonDTO Bean 을 두 개 등록
// =======================================

// @Configuration : Bean 을 직접 만들어 등록하는 설정 클래스
@Configuration
public class PersonConfig {

    // @Bean : 메서드가 반환한 객체를 Bean 으로 등록함. Bean 이름은 메서드 이름(personBean01)
    @Bean
    public PersonDTO personBean01(){
        return PersonDTO.builder()
                .name("김범수")
                .age(50)
                .addr("인천")
                .build();
    }

    // name 으로 Bean 이름을 직접 정할 수 있음
    @Bean(name = "personBean")
    public PersonDTO personBean02(){
        return PersonDTO.builder()
                .name("김나영")
                .age(31)
                .addr("인천")
                .build();
    }
}
