package com.homecare.demo.controller;
import com.homecare.demo.config.JwtService;
import com.homecare.demo.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.homecare.demo.repository.UserRepository;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // ============= ĐĂNG KÝ =============
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest req) {

        // kiểm tra email trùng
        if (userRepository.findByEmail(req.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }


         if (userRepository.findByFullName(req.fullName()).isPresent()) {
             throw new ResponseStatusException(HttpStatus.CONFLICT, "Full name already exists");
         }

        User u = User.builder()
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password())) // HASH mật khẩu
                .fullName(req.fullName())
                .role(req.role())           // "CUSTOMER" | "PROVIDER" | "ADMIN"
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build();

        userRepository.save(u);

        String token = jwtService.generateToken(
                u.getEmail(),                  // subject = email
                Map.of(
                        "id", u.getId(),
                        "role", u.getRole(),
                        "fullName", u.getFullName()
                )
        );

        return Map.of(
                "accessToken", token,
                "id", u.getId(),
                "email", u.getEmail(),
                "fullName", u.getFullName(),
                "role", u.getRole()
        );
    }

    // ============= ĐĂNG NHẬP =============
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {

        // identifier = email hoặc fullName
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.identifier(), req.password())
        );
        // Nếu sai mật khẩu → trên dòng trên sẽ ném exception, không chạy tiếp.

        User u = userRepository.findByEmailOrFullName(req.identifier())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        String token = jwtService.generateToken(
                u.getEmail(), // subject = email
                Map.of(
                        "id", u.getId(),
                        "role", u.getRole(),
                        "fullName", u.getFullName()
                )
        );

        return Map.of(
                "accessToken", token,
                "id", u.getId(),
                "email", u.getEmail(),
                "fullName", u.getFullName(),
                "role", u.getRole()
        );
    }

    // ========= DTO =========
    public record RegisterRequest(
            @Email String email,
            @Size(min = 6) String password,
            @NotBlank String fullName,
            @NotBlank String role
    ) {}

    public record LoginRequest(
            @NotBlank String identifier,  // email hoặc fullName
            @Size(min = 6) String password
    ) {}
}
