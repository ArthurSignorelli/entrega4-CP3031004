package com.exemplo.secrest.dto;

import com.exemplo.secrest.enums.RoleName;
import java.util.List;

public record CreateUserDto(String email, String password, List<RoleName> roles) {}