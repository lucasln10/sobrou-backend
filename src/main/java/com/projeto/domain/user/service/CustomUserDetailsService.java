package com.projeto.domain.user.service;

import com.projeto.domain.user.dto.UserDTO;
import com.projeto.domain.user.entity.Role;
import com.projeto.domain.user.entity.User;
import com.projeto.domain.user.repository.UserRepository;
import com.projeto.exceptions.BusinessException;
import com.projeto.exceptions.ResourceNotFoundException;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public CustomUserDetailsService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = repository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuário não encontrado"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    public void createUser(UserDTO user) {
        if (user == null) throw new BusinessException("User null");
        User newUser = new User();

        newUser.setEmail(user.email());
        newUser.setName(user.name());
        newUser.setPassword(passwordEncoder.encode(user.password()));
        newUser.setRole(Role.USER);
        repository.save(newUser);
    }

}
