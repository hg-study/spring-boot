package com.example.demo.Config;

import com.example.demo.Config.auth.handler.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
// 폼 로그인과 소셜 로그인 규칙을 정의
// =======================================

// @EnableWebSecurity : Spring Security 설정을 켬. SecurityFilterChain Bean 으로 보안 규칙을 정의함
@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    CustomLoginSuccessHandler customLoginSuccessHandler;

    @Autowired
    CustomLoginFailureHandler customLoginFailureHandler;

    @Autowired
    CustomLogoutHandler customLogoutHandler;

    @Autowired
    CustomLogoutSuccessHandler customLogoutSuccessHandler;

    @Autowired
    CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Autowired
    CustomAccessDeniedHandler customAccessDeniedHandler;

    @Bean
    protected SecurityFilterChain configure(HttpSecurity http, HandlerExceptionResolver handlerExceptionResolver) throws Exception
    {
        // CSRF 방어를 끔. 켜 두면 POST 요청마다 CSRF 토큰이 필요하고 logout 도 POST 만 허용함
        // CSRF 방어를 끔(실습 편의)
        http.csrf((config)->{config.disable();});

        // 인가 : 주소별 접근 권한. 위에서부터 차례로 적용되므로 구체적인 규칙을 먼저, anyRequest 를 마지막에 둠
        http.authorizeHttpRequests((auth)->{
            auth.requestMatchers("/","/join","/login").permitAll();
            //
            auth.requestMatchers("/user").hasAnyRole("USER","ADMIN"); //
            auth.requestMatchers("/manager").hasAnyRole("MANAGER"); //
            auth.requestMatchers("/admin").hasAnyRole("ADMIN"); //

            auth.anyRequest().authenticated();
        });

        // 로그인 : 폼 로그인
        http.formLogin((login)->{
            login.permitAll();
            login.loginPage("/login");
            login.successHandler(customLoginSuccessHandler); // 로그인 성공 시 동작하는 핸들러
            login.failureHandler(customLoginFailureHandler);  // 로그인 실패 시 동작(ID 미존재, PW 불일치..)
        });
        //로그아웃
        http.logout((logout)->{
            logout.permitAll();
            logout.addLogoutHandler(customLogoutHandler);             // 로그아웃 직접 처리 핸들러
            logout.logoutSuccessHandler(customLogoutSuccessHandler);  // 로그아웃 성공 시 동작하는 핸들러

        });

        // 예외 처리 : 미인증 접근(EntryPoint)과 권한 부족(AccessDenied)
        http.exceptionHandling(exception->{
            exception.authenticationEntryPoint(customAuthenticationEntryPoint); //미인증된 상태+ 권한이 필요한 Endpoint 접근시 예외 처리
            exception.accessDeniedHandler(customAccessDeniedHandler); //인증이후 권한이 부족할때
        });

        // 소셜 로그인 : 로그인 화면은 직접 만든 /login 을 쓰고, 로그인 후 사용자 정보를 읽는 서비스와 성공, 실패 핸들러를 지정함
        http.oauth2Login(oauth2->{
            oauth2.loginPage("/login");
        });

        return http.build();
    }

    // 메모리 임시 계정 예시 (DB 계정을 쓰므로 주석으로 둠)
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

    // 비밀번호 암호화 방식(BCrypt)
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

}
