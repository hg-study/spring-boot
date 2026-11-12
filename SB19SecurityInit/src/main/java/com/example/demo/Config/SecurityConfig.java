package com.example.demo.Config;

import com.example.demo.Config.auth.handler.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

// =======================================
// 보안 설정
// 인증, 인가, 로그인, 로그아웃, 예외 처리 규칙을 정의
// =======================================

// @EnableWebSecurity : Spring Security 설정을 켬. SecurityFilterChain Bean 으로 보안 규칙을 정의함
// Spring Security 는 서블릿 필터 묶음으로 동작해 요청이 컨트롤러에 도달하기 전에 인증과 인가를 검사함
@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    protected SecurityFilterChain configure(HttpSecurity http, HandlerExceptionResolver handlerExceptionResolver) throws Exception
    {
        // CSRF(사이트 간 요청 위조) 방어를 끔. 켜 두면 POST 요청마다 CSRF 토큰이 필요하고 logout 도 POST 만 허용함(실습 편의를 위해 끔)
        http.csrf((config)->{config.disable();});

        // 인가 : 주소별 접근 권한. 위에서부터 차례로 적용되므로 구체적인 규칙을 먼저, anyRequest 를 마지막에 둠
        // permitAll 누구나, authenticated 로그인한 사용자, hasAnyRole 해당 권한(내부적으로 ROLE_ 접두어가 붙음)
        http.authorizeHttpRequests((auth)->{
            auth.requestMatchers("/","/join","/login").permitAll();
            //
            auth.requestMatchers("/user").hasAnyRole("USER","ADMIN"); //
            auth.requestMatchers("/manager").hasAnyRole("MANAGER"); //
            auth.requestMatchers("/admin").hasAnyRole("ADMIN"); //

            auth.anyRequest().authenticated();
        });

        // 로그인 : 폼 로그인. 직접 만든 로그인 화면과 성공, 실패 핸들러를 지정
        http.formLogin((login)->{
            login.permitAll();
            login.loginPage("/login");
            login.successHandler( new CustomLoginSuccessHandler()); // 로그인 성공 시 동작하는 핸들러
            login.failureHandler(new CustomLoginFailureHandler());  // 로그인 실패 시 동작(ID 미존재, PW 불일치..)
        });
        // 로그아웃
        http.logout((logout)->{
            logout.permitAll();
            logout.addLogoutHandler(new CustomLogoutHandler());             // 로그아웃 직접 처리 핸들러
            logout.logoutSuccessHandler(new CustomLogoutSuccessHandler());  // 로그아웃 성공 시 동작하는 핸들러

        });

        // 예외 처리 : 로그인하지 않았을 때(EntryPoint)와 권한이 부족할 때(AccessDenied)의 동작
        http.exceptionHandling(exception->{
            exception.authenticationEntryPoint(new CustomAuthenticationEntryPoint()); //미인증된 상태+ 권한이 필요한 Endpoint 접근시 예외 처리
            exception.accessDeniedHandler(new CustomAccessDeniedHandler()); //인증이후 권한이 부족할때
        });

        return http.build();
    }

    // 메모리에 임시 계정을 만드는 방법(DB 없이 실습). {noop} 은 암호화하지 않은 비밀번호라는 표시. 이 프로젝트는 DB 계정을 쓰므로 주석으로 둠
//    @Bean
//    UserDetailsService users() {
//        UserDetails user = User.withUsername("user")
//                .password("{noop}YOUR_PASSWORD")   // 비밀번호 인코딩 없음 (실습용)
//                .roles("USER")            // ROLE_USER
//                .build();
//
//        UserDetails manager = User.withUsername("manager")
//                .password("{noop}YOUR_PASSWORD")
//                .roles("MANAGER")         // ROLE_MANAGER
//                .build();
//
//        UserDetails admin = User.withUsername("admin")
//                .password("{noop}YOUR_PASSWORD")
//                .roles("ADMIN")           // ROLE_ADMIN
//                .build();
//
//        return new InMemoryUserDetailsManager(user, manager, admin);
//    }

    // 비밀번호 암호화 방식. BCrypt 는 같은 비밀번호도 매번 다른 해시를 만들고(솔트) 되돌릴 수 없음
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

}
