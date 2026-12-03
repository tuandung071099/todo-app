package com.example.todo_list.service;

import com.example.todo_list.entity.User;
import com.example.todo_list.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUserName(username)
                                  .orElseThrow(() -> new UsernameNotFoundException("Account not found: " + username));

        var authorities = user.getRoles()
                              .stream()
                              .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleName()
                                                                                    .toUpperCase()))
                              .toList();

        return new org.springframework.security.core.userdetails.User(
                user.getUserName(),
                user.getEncrytedPassword(),
                user.isEnabled(),
                true, true, true,
                authorities
        );
    }
}
