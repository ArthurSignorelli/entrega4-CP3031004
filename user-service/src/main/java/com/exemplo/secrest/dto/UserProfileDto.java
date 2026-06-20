package com.exemplo.secrest.dto;

import com.exemplo.secrest.enums.RoleName;
import java.util.List;
import java.util.UUID;

public record UserProfileDto(UUID id, String email, String name, List<RoleName> roles) {}
