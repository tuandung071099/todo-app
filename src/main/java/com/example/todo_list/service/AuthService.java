package com.example.todo_list.service;

import com.example.todo_list.dto.request.LoginRequest;
import com.example.todo_list.dto.request.RegisterRequest;
import com.example.todo_list.dto.response.AuthResponse;
import com.example.todo_list.dto.response.UserResponse;
import com.example.todo_list.entity.Role;
import com.example.todo_list.entity.User;
import com.example.todo_list.repository.RoleRepository;
import com.example.todo_list.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest req) {
        if (userRepository.existsByUserName(req.username())) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại");
        }

        User user = new User();
        user.setUserName(req.username());
        user.setEncrytedPassword(passwordEncoder.encode(req.password())); // Đổi tên getter khớp với RegisterRequest của bạn
        user.setEnabled(true);

        Role userRole = roleRepository.findByRoleName("user")
                                      .orElseThrow(() -> new RuntimeException("Không tìm thấy role mặc định: user"));
        user.setRoles(Set.of(userRole));

        return UserResponse.fromEntity(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password())
        );

        User user = userRepository.findByUserName(req.username())
                                  .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        String token = jwtService.generateToken(user.getUserName());
        return new AuthResponse(token, UserResponse.fromEntity(user));
    }
}
