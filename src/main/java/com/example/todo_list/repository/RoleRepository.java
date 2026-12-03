package com.example.todo_list.repository;

import com.example.todo_list.entity.Role;
import com.example.todo_list.entity.User;
import com.example.todo_list.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    default Role findRoleById(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }

    Optional<Role> findByRoleName(String roleName);

}
