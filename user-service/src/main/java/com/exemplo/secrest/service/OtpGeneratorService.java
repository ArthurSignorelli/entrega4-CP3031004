package com.exemplo.secrest.service;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;

@Service
public class OtpGeneratorService {

    private final SecureRandom random = new SecureRandom();

    public String generateCode() {
        int code = random.nextInt(999999);
        return String.format("%06d", code);
    }
}