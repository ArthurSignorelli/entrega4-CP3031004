package com.exemplo.secrest.dto;

import jakarta.validation.constraints.*;

public record VerifyCodeDto(
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email inválido")
    String email,
    
    @NotBlank(message = "Código é obrigatório")
    @Pattern(regexp = "\\d{6}", message = "Código deve ter 6 dígitos")
    String code
) {}