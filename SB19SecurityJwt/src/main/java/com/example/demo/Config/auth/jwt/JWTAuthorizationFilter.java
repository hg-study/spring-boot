package com.example.demo.Config.auth.jwt;

import com.example.demo.Domain.Common.Entity.JwtToken;
import com.example.demo.Domain.Common.Repository.JwtTokenRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Date;

// =======================================
// 토큰 인증 필터
// 요청마다 토큰을 검사하고 필요하면 재발급
// =======================================

// OncePerRequestFilter : 요청당 한 번만 실행되는 필터. 매 요청마다 쿠키의 access-token 을 검사해 로그인 상태를 복원함
// 흐름 : 토큰 없음 -> 그대로 진행(비로그인), 유효 -> 인증 정보 설정, 만료 -> refresh-token 이 유효하면 access-token 재발급, refresh 도 만료 -> 쿠키와 DB 기록 삭제
@Component
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    @Autowired
    JWTTokenProvider jwtTokenProvider;

    @Autowired
    JwtTokenRepository jwtTokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        System.out.println("★ JWTAuthorizationFilter's doFilterInternal invoke..!");

        // access-token 쿠키 받기
        String token = null;  // access-token 쿠키 받아 token=null;

        Cookie[] cookies = request.getCookies();
        if(cookies!=null)
        {
            token = Arrays.stream(cookies)
                    .filter((cookie)->{return cookie.getName().equals(JWTProperties.ACCESS_TOKEN_COOKIE_NAME);})
                    .findFirst()
                    .map((cookie)->{return cookie.getValue();})
                    .orElse(null);
        }
        System.out.println("★ [Token]: "+token);

        if(token!=null){
            // access-token is not null (null이 아닌지 확인)
            try {
                // access-token is Expired? (만료 여부 확인)
                if (jwtTokenProvider.validateToken(token)) {
                    // no -> access-token -> Authentication-> SecurityContext holder 전달
                    Authentication authentication = jwtTokenProvider.getAuthentication(token);
                    if(authentication!=null){
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }else{
                }
            }catch(ExpiredJwtException e1) {
                System.out.println("★ ExpiredJwtException ...RefreshToken Expired.." + e1.getMessage());
                // yes -> refresh-token -> refresh-token is Expired?
                JwtToken entity =  jwtTokenRepository.findByAccessToken(token);
                System.out.println("★ entity : " + entity);

                if (entity != null) {
                    try {
                        if (jwtTokenProvider.validateToken(entity.getRefreshToken())) {
                            //access-token 재발급
                            long now = (new Date()).getTime();  //현재시간
                            String accessToken = Jwts.builder()
                                    .setSubject(entity.getUsername()) //본문 TITLE
                                    .setExpiration(new Date(now + JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME )) //만료날짜(밀리초단위)
                                    .signWith(jwtTokenProvider.getKey(), SignatureAlgorithm.HS256) // 서명값
                                    .claim("username",entity.getUsername()) // 본문 내용
                                    .claim("auth",entity.getAuth()) // 본문 내용
                                    .compact();

                            Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,accessToken);

                            //        cookie.setMaxAge(JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME/1000);    //accesstoken 유지시간
                            cookie.setMaxAge(JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME/1000);    // 쿠키 유지 시간(초 단위라서 밀리초 상수를 1000 으로 나눔)
                            cookie.setPath("/");    //쿠키 적용경로(/ : 모든경로)
                            // HttpOnly : JavaScript 가 쿠키를 읽지 못하게 막아 XSS 로 토큰을 훔치는 것을 방지. HTTPS 환경에서는 setSecure(true)도 함께 씀
        cookie.setHttpOnly(true);
                            response.addCookie(cookie); //응답정보에 쿠키 포함

                            //db 에 갱신된 access-token 저장
                            entity.setAccessToken(accessToken);
                            jwtTokenRepository.save(entity);

                            // 갱신된 accesstoken 으로 authentication
                            Authentication authentication  = jwtTokenProvider.getAuthentication(accessToken);
                            if(authentication!=null){
                                SecurityContextHolder.getContext().setAuthentication(authentication);
                            }
                        }
                } catch (ExpiredJwtException e2) {
                    System.out.println("★ ExpiredJwtException ...RefreshToken Expired.." + e2.getMessage());
                    // access 만료, refresh 만료
                    // - > 쿠키만료
                    Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,null);
                    cookie.setMaxAge(0);
                    response.addCookie(cookie);
                    // - > db 삭제
                    jwtTokenRepository.deleteById(entity.getId());
                } catch (Exception e3) {

                }
            } else {
                ;
            }
            }catch(Exception e4){
                System.out.println("Exception ...."  + e4.getMessage());
            }

        }else{

        }

        filterChain.doFilter(request,response);
    }
}
