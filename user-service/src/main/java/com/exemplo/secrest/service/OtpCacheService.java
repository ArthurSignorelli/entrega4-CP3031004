package com.exemplo.secrest.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class OtpCacheService {

    private final Cache<String, String> otpCache;

    public OtpCacheService(@Value("${otp.expiration.minutes:5}") int expirationMinutes) {
        this.otpCache = Caffeine.newBuilder()
                .expireAfterWrite(expirationMinutes, TimeUnit.MINUTES)
                .maximumSize(10000)
                .build();
    }

    public void storeCode(String email, String code) {
        otpCache.put(email.toLowerCase(), code);
    }

    public String getCode(String email) {
        return otpCache.getIfPresent(email.toLowerCase());
    }

    public void removeCode(String email) {
        otpCache.invalidate(email.toLowerCase());
    }

    public boolean isCodeValid(String email, String code) {
        String storedCode = getCode(email);
        return storedCode != null && storedCode.equals(code);
    }
}