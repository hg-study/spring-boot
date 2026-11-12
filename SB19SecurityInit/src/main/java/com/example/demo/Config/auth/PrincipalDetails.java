package com.example.demo.Config.auth;

import com.example.demo.Domain.Common.Dtos.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;

// =======================================
// 로그인 사용자 정보
// Spring Security 가 사용하는 UserDetails 구현
// =======================================

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
// UserDetails : Spring Security 가 인증에 사용하는 사용자 정보 규격. DB 의 사용자 DTO 를 감싸 이 규격에 맞춰 줌
public class PrincipalDetails implements UserDetails {

    private UserDTO userDTO;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        Collection<GrantedAuthority> authorities = new ArrayList();

        // 권한은 "ROLE_USER,ROLE_ADMIN" 처럼 쉼표로 구분해 저장하고 하나씩 GrantedAuthority 로 만듦
        String[] roles =userDTO.getRole().split(","); //"ROLE_USER,ROLE_ADMIN" ->["",""]
        for(String role : roles){
            authorities.add(new SimpleGrantedAuthority(role));
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return userDTO.getPassword();
    }

    @Override
    public String getUsername() {
        return userDTO.getUsername();
    }

    @Override
    // 계정 만료, 잠김, 비밀번호 만료, 사용 가능 여부. 실습에서는 모두 true
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
