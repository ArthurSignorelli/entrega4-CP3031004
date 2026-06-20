package com.exemplo.secrest.service;

import com.exemplo.secrest.dto.EmailDto;
import com.exemplo.secrest.entity.Role;
import com.exemplo.secrest.entity.User;
import com.exemplo.secrest.enums.RoleName;
import com.exemplo.secrest.producer.EmailProducer;
import com.exemplo.secrest.repository.UserRepository;
import com.exemplo.secrest.security.service.JwtTokenService;
import com.exemplo.secrest.security.service.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthOtpService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpCacheService otpCacheService;

    @Autowired
    private OtpGeneratorService otpGeneratorService;

    @Autowired
    private EmailProducer emailProducer;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Transactional
    public void requestCode(String email) {
        String code = otpGeneratorService.generateCode();
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> createTemporaryUser(email));

        otpCacheService.storeCode(email, code);

        EmailDto emailDto = EmailDto.builder()
                .emailTo(email)
                .subject("Seu código de acesso")
                .text("Seu código de verificação é: " + code + "\n\nEste código expira em 5 minutos.")
                .userId(user.getId())
                .build();

        emailProducer.publishEmailMessage(emailDto);
    }

    public Optional<String> verifyCodeAndGenerateToken(String email, String code) {
        boolean isValid = otpCacheService.isCodeValid(email, code);
        if (!isValid) {
            return Optional.empty();
        }
        otpCacheService.removeCode(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        String token = jwtTokenService.generateToken(userDetails);
        return Optional.of(token);
    }

    private User createTemporaryUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setIsTemporary(true);

        Role customerRole = new Role();
        customerRole.setName(RoleName.ROLE_CUSTOMER);
        user.setRoles(List.of(customerRole));

        return userRepository.save(user);
    }
}
