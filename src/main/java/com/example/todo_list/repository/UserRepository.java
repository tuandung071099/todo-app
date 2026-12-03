package com.example.todo_list.repository;

import com.example.todo_list.entity.User;
import com.example.todo_list.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    default User findUserById(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    Optional<User> findByUserName(String userName);


    boolean existsByUserName(String userName);
}
