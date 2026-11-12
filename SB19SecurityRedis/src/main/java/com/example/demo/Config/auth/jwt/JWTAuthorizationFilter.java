package com.example.demo.Config.auth.jwt;

import com.example.demo.Config.auth.redis.RedisUtil;
import com.example.demo.Domain.Common.Entity.User;
import com.example.demo.Domain.Common.Repository.JwtTokenRepository;
import com.example.demo.Domain.Common.Repository.UserRepository;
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
// 요청마다 토큰을 검사하고 Redis 의 refresh-token 으로 재발급
// =======================================

// 매 요청마다 access-token 을 검사하는 필터. 만료 처리는 Redis 의 refresh-token 으로 수행하고, 둘 다 만료되면 로그인 정보를 모두 지움
@Component
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    @Autowired
    JWTTokenProvider jwtTokenProvider;

    @Autowired
    JwtTokenRepository jwtTokenRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RedisUtil redisUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        System.out.println("★ JWTAuthorizationFilter's doFilterInternal invoke..!");

        // access-token 쿠키 받기
        String token = null;  // access-token 쿠키 받아 token=null;
        String username = null;

        Cookie[] cookies = request.getCookies();
        if(cookies!=null)
        {
            token = Arrays.stream(cookies)
                    .filter((cookie)->{return cookie.getName().equals(JWTProperties.ACCESS_TOKEN_COOKIE_NAME);})
                    .findFirst()
                    .map((cookie)->{return cookie.getValue();})
                    .orElse(null);

            username = Arrays.stream(cookies)
                    .filter((cookie)->{return cookie.getName().equals("username");})
                    .findFirst()
                    .map((cookie)->{return cookie.getValue();})
                    .orElse(null);
        }
        System.out.println("★ [Token]: "+token);
        System.out.println("★ [Username] : " + username);

        if(token!=null){

            // access-token is not null (null이 아닌지 확인)
            try {
                // access-token is Expired? (만료 여부 확인)
                if (jwtTokenProvider.validateToken(token)) {
                    //= no -> access-token -> Authentication -> SecurityContextholder 전달
                    Authentication authentication  = jwtTokenProvider.getAuthentication(token);
                    if(authentication!=null)
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                }
                else{

                }
            }catch(ExpiredJwtException e1) {
                System.out.println("★ ExpiredJwtException ...RefreshToken Expired.." + e1.getMessage());

                // ------------------------------------------------------------------------
                // access-token 이 만료되면 쿠키의 사용자명으로 Redis 에서 refresh-token 을 찾아, 유효하면 access-token 을 새로 발급함
                // ------------------------------------------------------------------------
                // yes -> refresh-token -> refresh-token is Expired?
                String refreshToken = (username != null) ? redisUtil.getRefreshToken("RT:"+username) : null;

                if (refreshToken != null) {
                    try {
                        if (jwtTokenProvider.validateToken(refreshToken)) {
                            //access-token 재발급
                            long now = (new Date()).getTime();  //현재시간

                            User user = userRepository.findById(username).orElse(null);

                            String accessToken = Jwts.builder()
                                    .setSubject(username) //본문 TITLE
                                    .setExpiration(new Date(now + JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME )) //만료날짜(밀리초단위)
                                    .signWith(jwtTokenProvider.getKey(), SignatureAlgorithm.HS256) // 서명값
                                    .claim("username",username) // 본문 내용
                                    .claim("auth",user.getRole()) // 본문 내용
                                    .compact();

                            Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,accessToken);

                            cookie.setMaxAge(JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME/1000);    //accesstoken 유지시간
                            cookie.setHttpOnly(true);
                            response.addCookie(cookie); //응답정보에 쿠키 포함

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

                        // refresh-token 도 만료되면 쿠키를 지움
                        Cookie cookie2 = new Cookie("username",null);
                        cookie2.setMaxAge(0);
                        cookie2.setPath("/");
                        response.addCookie(cookie2);

                        // - > REDIS에서 삭제
                        redisUtil.delete("RT:"+username);

                    } catch (Exception e3) {

                    }
                }
            }catch(Exception e4){
                System.out.println("Exception ...."  + e4.getMessage());
            }

        }else{
            // access-token 쿠키는 이미 사라졌지만(만료로 브라우저가 삭제) refresh-token 이 Redis 에 남아 있으면 같은 방식으로 재발급함
            String refreshToken = (username != null) ? redisUtil.getRefreshToken("RT:"+username) : null;
            if (refreshToken != null) {
                try {
                    if (jwtTokenProvider.validateToken(refreshToken)) {
                        //access-token 재발급
                        long now = (new Date()).getTime();  //현재시간
                        //
                        User user = userRepository.findById(username).orElse(null);

                        String accessToken = Jwts.builder()
                                .setSubject(username) //본문 TITLE
                                .setExpiration(new Date(now + JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME )) //만료날짜(밀리초단위)
                                .signWith(jwtTokenProvider.getKey(), SignatureAlgorithm.HS256) // 서명값
                                .claim("username",username) // 본문 내용
                                .claim("auth",user.getRole()) // 본문 내용
                                .compact();
                        Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,accessToken);

                        cookie.setMaxAge(JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME/1000);    //accesstoken 유지시간
                        cookie.setPath("/");    //쿠키 적용경로(/ : 모든경로)
                        cookie.setHttpOnly(true);
                        response.addCookie(cookie); //응답정보에 쿠키 포함

                        // 갱신된 accesstoken 으로 authentication
                        Authentication authentication  = jwtTokenProvider.getAuthentication(accessToken);
                        if(authentication!=null)
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        System.out.println("리프래시 갱신완료!!!");
                    }
                }catch(ExpiredJwtException e2){
                    System.out.println("★ ExpiredJwtException ...RefreshToken Expired.."  + e2.getMessage());
                    //access 만료, refresh 만료
                    // - > 쿠키만료
                    Cookie cookie = new Cookie(JWTProperties.ACCESS_TOKEN_COOKIE_NAME,null);
                    cookie.setMaxAge(0);
                    response.addCookie(cookie);

                    Cookie cookie2 = new Cookie("username",null);
                    cookie2.setMaxAge(0);
                    cookie2.setPath("/");
                    response.addCookie(cookie2);

                    // - > REDIS 에서 삭제
                    redisUtil.delete("RT:" + username);

                }catch(Exception e3){

                }

            }
            else{
                //Token(accesstoken) == null && refreshToken == null

            }

        }

        filterChain.doFilter(request,response);
    }
}
