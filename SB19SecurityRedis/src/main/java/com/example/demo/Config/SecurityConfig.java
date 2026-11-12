package com.example.demo.Config;

import com.example.demo.Config.auth.handler.*;
import com.example.demo.Config.auth.jwt.JWTAuthorizationFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

// =======================================
// 보안 설정
// JWT 기반 무상태 인증 규칙을 정의
// =======================================

// 세션 대신 JWT 로 인증하는 보안 설정. 로그인하면 토큰을 쿠키로 내려 주고, 이후 요청은 JWTAuthorizationFilter 가 토큰을 검사함
@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    JWTAuthorizationFilter jwtAuthorizationFilter;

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
        //CSRF 비활성화(비활성화하지 않으면 logout 요청은 기본적으로 POST방식을 따른다)
        http.csrf((config)->{config.disable();});

        //권한처리
        http.authorizeHttpRequests((auth)->{
            auth.requestMatchers("/","/join","/login","/error", "/.well-known/**","/favicon.ico").permitAll();
            //
            auth.requestMatchers("/user").hasAnyRole("USER","ADMIN"); //
            auth.requestMatchers("/manager").hasAnyRole("MANAGER"); //
            auth.requestMatchers("/admin").hasAnyRole("ADMIN"); //

            auth.anyRequest().authenticated();
        });

        //로그인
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

        //예외처리
        http.exceptionHandling(exception->{
            exception.authenticationEntryPoint(customAuthenticationEntryPoint); //미인증된 상태+ 권한이 필요한 Endpoint 접근시 예외 처리
            exception.accessDeniedHandler(customAccessDeniedHandler); //인증이후 권한이 부족할때
        });

        http.oauth2Login(oauth2->{
            oauth2.loginPage("/login");
        });

        // 세션을 만들지 않음(STATELESS). 인증 정보는 요청마다 토큰에서 복원함
        http.sessionManagement(sessionConfig -> {
            sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        });

        // 토큰 검사 필터를 LogoutFilter 앞에 추가해 모든 요청에서 먼저 토큰을 확인함
        http.addFilterBefore(jwtAuthorizationFilter, LogoutFilter.class);

        return http.build();
    }

    // 임시계정 생성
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

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

}
