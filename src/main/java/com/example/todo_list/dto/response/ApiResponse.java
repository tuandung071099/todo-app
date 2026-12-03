package com.example.todo_list.dto.response;

public record ApiResponse<T>(
        int status,
        String message,
        T data
) {}
