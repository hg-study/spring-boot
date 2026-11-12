package com.example.demo.Config.auth;

import com.example.demo.Domain.Common.Dtos.UserDTO;
import com.example.demo.Domain.Common.Entity.User;
import com.example.demo.Domain.Common.Repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

// =======================================
// 사용자 조회 서비스
// 폼 로그인 사용자 조회
// =======================================

@Service
@Slf4j
// 폼 로그인 때 아이디로 DB 사용자를 조회함
public class PrincipalDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("★ PrincipalDetailsService's loadUserByUsername...{}" ,username);
        Optional<User> userOptional = userRepository.findById(username);
        PrincipalDetails principalDetails = null;
        if(userOptional.isPresent()) {
            User user = userOptional.get();
            UserDTO userDTO = UserDTO.builder()
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .role(user.getRole())
                    .build();
            principalDetails = PrincipalDetails.builder().userDTO(userDTO).build();
        }

        else
            throw new UsernameNotFoundException(username+"이/가 존재하지 않습니다.");
        return principalDetails;
    }
}
