package com.example.todo_list.dto.request;
import java.util.Set;

public record CreateUserRequest(
        String userName,
        String encrytedPassword,
        Boolean enabled,
        Set<Long> roles
) {}
