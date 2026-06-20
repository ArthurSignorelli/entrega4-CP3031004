package com.exemplo.secrest.dto;

import jakarta.validation.constraints.*;

public record RequestCodeDto(
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email inválido")
    String email
) {}