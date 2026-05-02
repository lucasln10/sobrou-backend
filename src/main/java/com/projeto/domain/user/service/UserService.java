package com.projeto.domain.user.service;

import com.projeto.domain.user.dto.UserDTO;
import com.projeto.domain.user.entity.Role;
import com.projeto.domain.user.entity.User;
import com.projeto.domain.user.repository.UserRepository;
import com.projeto.exceptions.BusinessException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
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

    public User getUserByEmail(String email){
        return repository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado: " + email));
    }
}
