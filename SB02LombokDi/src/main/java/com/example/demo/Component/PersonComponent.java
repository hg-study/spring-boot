package com.example.demo.Component;

import lombok.Data;
import org.springframework.stereotype.Component;

// =======================================
// 사람 컴포넌트
// @Component 로 등록하는 Bean
// =======================================

// @Component : 스프링이 객체를 만들어 Bean 으로 관리함. 값은 생성자에서 정해 둠
@Data
@Component
public class PersonComponent {
    private String name;
    private int age;
    private String addr;

    // 기본값을 넣는 생성자. 스프링이 Bean 을 만들 때 호출함
    PersonComponent(){
        this.name = "티모";
        this.age = 100;
        this.addr = "창원";
    }
}
