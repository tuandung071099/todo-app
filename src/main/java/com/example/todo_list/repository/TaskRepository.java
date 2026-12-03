package com.example.todo_list.repository;

import com.example.todo_list.entity.Task;
import com.example.todo_list.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    default Task findTaskById(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }
}
