package com.example.moviebooking.Controller;

import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.moviebooking.Repository.UserRepository;
import com.example.moviebooking.Security.JwtUtil;
import com.example.moviebooking.entity.Role;
import com.example.moviebooking.entity.User;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Registration API
    @PostMapping("/register")
    public String register(@RequestBody Map<String, String> req) {
        User user = new User();
        user.setUsername(req.get("username"));
        user.setPassword(passwordEncoder.encode(req.get("password")));
        user.setFullName(req.get("fullName"));
        user.setRole(Role.valueOf(req.get("role"))); // ROLE_ADMIN or ROLE_CUSTOMER
        userRepository.save(user);
        return "User registered successfully!";
    }

    //  Login API
    @PostMapping("/login")
    public String login(@RequestBody Map<String, String> req) {
        User user = userRepository.findByUsername(req.get("username"))
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(req.get("password"), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        return jwtUtil.generateToken(user.getUsername(), user.getRole().name());
    }
}
