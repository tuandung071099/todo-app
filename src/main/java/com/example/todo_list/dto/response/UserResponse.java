package com.example.todo_list.dto.response;

import com.example.todo_list.entity.Role;
import com.example.todo_list.entity.User;

import java.util.Set;
import java.util.stream.Collectors;

public record UserResponse(
        Long userId,
        String username,
        Boolean enabled,
        Set<String> roles
) {
    public static UserResponse fromEntity(User user) {
        Set<String> roleNames = user.getRoles()
                                    .stream()
                                    .map(Role::getRoleName)
                                    .collect(Collectors.toSet());

        return new UserResponse(
                user.getUserId(),
                user.getUserName(),
                user.isEnabled(),
                roleNames
        );
    }
}
