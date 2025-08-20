package com.foro.forohub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TopicoUpdateDTO(
        @NotNull Long id,
        @NotBlank String titulo,
        @NotBlank String mensaje
) {}

