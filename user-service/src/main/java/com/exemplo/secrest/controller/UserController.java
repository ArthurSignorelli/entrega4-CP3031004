package com.exemplo.secrest.controller;

import com.exemplo.secrest.dto.*;
import com.exemplo.secrest.security.service.UserDetailsImpl;
import com.exemplo.secrest.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<Void> createUser(@RequestBody CreateUserDto dto) {
        userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<RecoveryJwtTokenDto> login(@RequestBody LoginUserDto dto) {
        return ResponseEntity.ok(userService.authenticateUser(dto));
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Autenticação OK!");
    }

    @GetMapping("/test/customer")
    public ResponseEntity<String> testCustomer() {
        return ResponseEntity.ok("Endpoint protegido acessado com sucesso! Role: CUSTOMER");
    }

    @GetMapping("/test/administrator")
    public ResponseEntity<String> testAdmin() {
        return ResponseEntity.ok("Endpoint protegido acessado com sucesso! Role: ADMINISTRATOR");
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl user = (UserDetailsImpl) auth.getPrincipal();
        return ResponseEntity.ok(userService.getUserProfile(user.getUsername()));
    }

    @PostMapping("/update-profile")
    public ResponseEntity<UserProfileDto> updateProfile(
            Authentication authentication,
            @RequestBody UpdateProfileDto dto) {
        String email = authentication.getName();
        return ResponseEntity.ok(userService.updateProfile(email, dto));
    }
}
