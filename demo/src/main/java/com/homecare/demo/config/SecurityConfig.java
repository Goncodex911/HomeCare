package com.homecare.demo.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;      // filter JWT của bạn
    private final DbUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // BẬT CORS (để CorsConfig hoạt động)
                .cors(cors -> {})
                // Tắt CSRF cho API
                .csrf(csrf -> csrf.disable())
                // Stateless vì dùng JWT
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // CẤU HÌNH QUYỀN
                .authorizeHttpRequests(auth -> auth
                        // các endpoint public (KHÔNG cần token)
                        .requestMatchers(
                                "/api/auth/**",      // login, register
                                "/api/homecare",     // tuỳ bạn có dùng hay không
                                "/api/v1/categories",
                                "/api/v1/services"
                        ).permitAll()
                        // mọi request khác đều cần token
                        .anyRequest().authenticated()
                )
                // dùng UserDetailsService của bạn
                .userDetailsService(userDetailsService)
                // chèn JWT filter trước UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }
}
