package com.example.demo.DiTest;

import com.example.demo.Component.PersonComponent;
import com.example.demo.Config.PersonConfig;
import com.example.demo.Dtos.PersonDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

// =======================================
// DI 테스트
// 스프링 컨테이너가 관리하는 Bean 을 주입받아 확인
// =======================================

// DI(의존성 주입) : 필요한 객체를 직접 new 로 만들지 않고 스프링이 만들어 둔 Bean 을 주입받아 사용하는 방식
// @Autowired : 타입이 같은 Bean 을 찾아 주입함. 같은 타입이 여러 개이면 필드 이름이 Bean 이름과 같은 것을 주입함
@SpringBootTest
public class DiTest {

    // PersonDTO 는 @Component 로 등록된 Bean 이 주입됨
    @Autowired
    private PersonDTO personDTO;
    @Autowired
    private PersonComponent personComponent;

    // t1 : @Component 로 등록한 Bean 확인
    @Test
    public void t1(){
        System.out.println(personDTO);
        System.out.println(personComponent);

    }

    // 설정 클래스도 Bean 이고, @Bean 메서드의 이름(personBean01, personBean)으로 주입받음
    @Autowired
    private PersonConfig personConfig;
    @Autowired
    private PersonDTO personBean01;
    @Autowired
    private PersonDTO personBean;
    // t2 : @Bean 으로 등록한 Bean 확인
    @Test
    public void t2(){
        System.out.println(personConfig);
        System.out.println(personBean01);
        System.out.println(personBean);
    }

    // ApplicationContext : 스프링 컨테이너. getBean 으로 이름을 지정해 Bean 을 직접 꺼낼 수 있음
    @Autowired
    private ApplicationContext applicationContext;

    // t3 : 컨테이너에서 이름으로 Bean 꺼내기
    @Test
    public void t3(){
        System.out.println(applicationContext.getBean("personBean"));
        System.out.println(applicationContext.getBean("personBean01"));
    }

}
