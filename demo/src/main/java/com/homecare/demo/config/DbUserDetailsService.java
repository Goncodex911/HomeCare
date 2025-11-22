package com.homecare.demo.config;

import com.homecare.demo.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import com.homecare.demo.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class DbUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        // identifier = email hoặc fullName
        User u = userRepository.findByEmailOrFullName(identifier)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())         // username chuẩn = email
                .password(u.getPasswordHash())      // mật khẩu đã hash
                .roles(u.getRole())                 // ADMIN/CUSTOMER/PROVIDER
                .build();
    }
}
