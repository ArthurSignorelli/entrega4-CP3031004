package com.exemplo.secrest.controller;

import com.exemplo.secrest.dto.*;
import com.exemplo.secrest.service.AuthOtpService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthOtpController {

    @Autowired
    private AuthOtpService authOtpService;

    @PostMapping("/request-code")
    public ResponseEntity<Map<String, String>> requestCode(
            @Valid @RequestBody RequestCodeDto requestCodeDto) {
        authOtpService.requestCode(requestCodeDto.email());
        return ResponseEntity.ok(Map.of(
            "message", "Código enviado com sucesso para " + requestCodeDto.email()
        ));
    }

    @PostMapping("/verify-code")
    public ResponseEntity<Map<String, Object>> verifyCode(
            @Valid @RequestBody VerifyCodeDto verifyCodeDto) {
        Optional<String> token = authOtpService.verifyCodeAndGenerateToken(
                verifyCodeDto.email(), verifyCodeDto.code());

        if (token.isPresent()) {
            return ResponseEntity.ok(Map.of(
                "message", "Código verificado com sucesso",
                "valid", true,
                "token", token.get()
            ));
        } else {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "Código inválido ou expirado",
                "valid", false
            ));
        }
    }
}
