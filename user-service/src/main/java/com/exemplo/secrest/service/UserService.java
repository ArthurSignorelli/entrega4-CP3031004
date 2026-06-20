package com.exemplo.secrest.service;

import com.exemplo.secrest.dto.*;
import com.exemplo.secrest.entity.Role;
import com.exemplo.secrest.entity.User;
import com.exemplo.secrest.repository.RoleRepository;
import com.exemplo.secrest.repository.UserRepository;
import com.exemplo.secrest.security.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenService jwtTokenService;

    public void createUser(CreateUserDto dto) {
        User user = new User();
        user.setEmail(dto.email());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setIsTemporary(false);
        user.setRoles(dto.roles().stream().map(r -> {
            Role role = new Role();
            role.setName(r);
            return role;
        }).toList());
        userRepository.save(user);
    }

    public RecoveryJwtTokenDto authenticateUser(LoginUserDto dto) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.email(), dto.password()));
        return new RecoveryJwtTokenDto(
                jwtTokenService.generateToken((UserDetailsImpl) auth.getPrincipal()));
    }

    public UserProfileDto getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        return new UserProfileDto(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRoles().stream().map(Role::getName).toList()
        );
    }

    @Transactional
    public UserProfileDto updateProfile(String email, UpdateProfileDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        user.setName(dto.name());
        user.setIsTemporary(false);

        Role role = roleRepository.findByName(dto.role())
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(dto.role());
                    return roleRepository.save(newRole);
                });

        user.setRoles(new ArrayList<>(List.of(role)));

        User saved = userRepository.save(user);
        return new UserProfileDto(
                saved.getId(),
                saved.getEmail(),
                saved.getName(),
                saved.getRoles().stream().map(Role::getName).toList()
        );
    }
}