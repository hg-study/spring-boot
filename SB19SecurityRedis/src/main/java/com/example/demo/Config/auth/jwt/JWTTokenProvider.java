package com.example.demo.Config.auth.jwt;

import com.example.demo.Config.auth.PrincipalDetails;
import com.example.demo.Domain.Common.Dtos.UserDTO;
import com.example.demo.Domain.Common.Entity.Signature;
import com.example.demo.Domain.Common.Repository.SignatureRepository;
import com.example.demo.Domain.Common.Repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

// =======================================
// 토큰 제공자
// 토큰 생성, 검증, 인증 정보 복원
// =======================================

// JWT(JSON Web Token) : header.payload.signature 세 부분으로 된 문자열. payload 에 사용자 정보(claim)와 만료 시간을 담고, 서버만 아는 키로 서명해 위조를 막음
// 서버가 세션을 저장하지 않아도 토큰만 검증하면 로그인 상태를 알 수 있음(무상태)
@Slf4j
@Component
public class JWTTokenProvider {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SignatureRepository signatureRepository;

    // 서명 키. DB(Signature 테이블)에 저장해 서버를 다시 시작해도 같은 키를 쓰고, 없으면 새로 만들어 저장함
    private Key key ;

    public Key getKey(){
            return this.key;
    }
        @PostConstruct
        public void init(){
            List<Signature> list = signatureRepository.findAll();
            if(list.isEmpty()){
                byte[] keyBytes = KeyGenerator.keyGen();
                this.key = Keys.hmacShaKeyFor(keyBytes);

                Signature signature = new Signature();
                signature.setKeyBytes(keyBytes);
                signature.setCreateAt(LocalDate.now());
                signatureRepository.save(signature);

            }else{
                Signature signature = list.get(0);
                this.key = Keys.hmacShaKeyFor(signature.getKeyBytes());
            }

        }

    public TokenInfo generateToken(Authentication authentication){

        //계정정보 - 계정명 / auth(role)
        //"ROLE_USER,ROLE_MANAGER"
        String authorities = authentication  .getAuthorities()// Collection<SimpleGrantedAuthority> authorities 반환
                .stream()   // Stream 함수 사용예정
                .map((role)->{return role.getAuthority();}) // 각각 GrantedAuthoriy("ROLE~")들을 문자열값으로 반환해서 map처리
                .collect(Collectors.joining(",")); //각각의 role(ROLE_ADMIN ROLE_USER...) 를 ','를 기준으로 묶음 ("ROLE_USER,ROLE_ADMIN")
        // AccessToken : 서비스 이용 권한을 증명하는 짧은 수명의 토큰. 사용자 이름과 권한을 claim 으로 담음
        long now = (new Date()).getTime();  //현재시간
        String accessToken = Jwts.builder()
                .setSubject(authentication.getName()) //본문 TITLE
                .setExpiration(new Date(now + JWTProperties.ACCESS_TOKEN_EXPIRATION_TIME )) //만료날짜(밀리초단위)
                .signWith(key, SignatureAlgorithm.HS256) // 서명값
                .claim("username",authentication.getName()) // 본문 내용
                .claim("auth",authorities) // 본문 내용
                .compact();
        // RefreshToken : AccessToken 이 만료되었을 때 새로 발급받기 위한 긴 수명의 토큰. 사용자 정보는 담지 않음
        String refreshToken = Jwts.builder()
                .setSubject("Refresh_Token_Title") //본문 TITLE
                .setExpiration(new Date(now + JWTProperties.REFRESH_TOKEN_EXPIRATION_TIME )) //만료날짜(밀리초단위)
                .signWith(key, SignatureAlgorithm.HS256) // 서명값
                .compact();

        //TokenInfo
        return TokenInfo.builder()
                .grantType("Bearer")
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    // 토큰의 claim 으로 Authentication 을 만들어 SecurityContext 에 넣을 수 있게 함. 만료된 토큰이면 ExpiredJwtException 이 발생
    public Authentication getAuthentication(String accessToken) throws ExpiredJwtException
    {
        Claims claims = Jwts.parser().setSigningKey(key).build().parseClaimsJws(accessToken).getBody();

        String username = claims.getSubject(); // username
        username = (String)claims.get("username"); //username
        String auth = (String)claims.get("auth"); //"ROLE_USER,ROLE_ADMIN"

        Collection<GrantedAuthority> authorities = new ArrayList<>();
        String roles [] = auth.split(","); //["ROLE_ADMIN","ROLE_USER"]
        for(String role : roles){
            authorities.add(new SimpleGrantedAuthority(role));
        }

        PrincipalDetails principalDetails = null;
        UserDTO dto = null;
        if(userRepository.existsById(username)){

            dto = new UserDTO();
            dto.setUsername(username);
            dto.setRole(auth);
            dto.setPassword(null);

            principalDetails = new PrincipalDetails(dto,null);
        }

        if(principalDetails!=null) {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(principalDetails, null, authorities);
            return authenticationToken;
        }

        return null;

    }

    // 토큰이 유효한지 서명과 만료를 검사함. 만료는 예외로 알려 호출한 쪽에서 refresh 처리를 하게 함
    public boolean validateToken(String token) throws Exception
    {
        boolean isValid = false;
        try {
            Jwts.parser().setSigningKey(key).build().parseClaimsJws(token);
            isValid = true;
        }catch(ExpiredJwtException e) {
            // 토큰 만료시 예외
            log.info("★ [ExpiredJwtException].." + e.getMessage());
            throw new ExpiredJwtException(null,null,null); //header,claims,message
        }
        return isValid;

        // SecurityException	서명 불일치	변조된 토큰 또는 잘못된 키
        // MalformedJwtException 형식 오류	JWT 구조(header.payload.signature) 깨짐
        // ExpiredJwtException	만료된 토큰	exp 클레임이 현재 시간 이전
        // UnsupportedJwtException	지원되지 않는 형식	비표준 JWT, 미지원 알고리즘
        // IllegalArgumentException	잘못된 입력	null 또는 빈 토큰
    }

}
