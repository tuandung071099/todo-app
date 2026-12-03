package com.example.todo_list.dto.response;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
