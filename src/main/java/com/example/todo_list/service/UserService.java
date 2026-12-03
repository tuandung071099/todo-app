package com.example.todo_list.service;

import com.example.todo_list.dto.request.CreateUserRequest;
import com.example.todo_list.dto.response.UserResponse;
import com.example.todo_list.entity.Role;
import com.example.todo_list.entity.User;
import com.example.todo_list.exception.ResourceNotFoundException;
import com.example.todo_list.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                             .stream()
                             .map(UserResponse::fromEntity)
                             .toList();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                             .orElseThrow(() -> new ResourceNotFoundException("Userid not found with: " + id));
    }

    public UserResponse createUser(CreateUserRequest req) {
        if (userRepository.existsByUserName(req.userName())) {
            throw new IllegalArgumentException("UserName '" + req.userName() + "' already exists");
        }

        User user = new User();
        user.setUserName(req.userName());
        // Mã hóa mật khẩu trước khi lưu để đăng nhập hoạt động được
        user.setEncrytedPassword(passwordEncoder.encode(req.encrytedPassword()));
        user.setEnabled(req.enabled() == null || req.enabled());

        // Đã sửa '||' thành '&&' để tránh lỗi NullPointerException
        if (req.roles() != null && !req.roles()
                                       .isEmpty()) {
            Set<Role> roles = req.roles()
                                 .stream()
                                 .map(roleService::getRoleById)
                                 .collect(Collectors.toSet());
            user.setRoles(roles);
        }

        User savedUser = userRepository.save(user);
        return UserResponse.fromEntity(savedUser);
    }

    public User updateUser(Long id, User userDetails) {
        User existingUser = getUserById(id);
        existingUser.setUserName(userDetails.getUserName());
        return userRepository.save(existingUser);
    }

    public void deleteUser(Long id) {
        User existingUser = getUserById(id);
        userRepository.delete(existingUser);
    }
}
