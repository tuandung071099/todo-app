package com.example.todo_list.service;

import com.example.todo_list.entity.Role;
import com.example.todo_list.exception.ResourceNotFoundException;
import com.example.todo_list.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role getRoleById(Long id) {
        return roleRepository.findById(id)
                             .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Role với id: " + id));
    }

    public Role createRole(Role role) {
        return roleRepository.save(role);
    }

    public Role updateRole(Long id, Role roleDetails) {
        Role existingRole = getRoleById(id);

        existingRole.setRoleName(roleDetails.getRoleName());

        return roleRepository.save(existingRole);
    }

    public void deleteRole(Long id) {
        Role existingRole = getRoleById(id);
        roleRepository.delete(existingRole);
    }
}
