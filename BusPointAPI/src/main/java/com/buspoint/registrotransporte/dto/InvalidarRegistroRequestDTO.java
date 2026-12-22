package com.buspoint.registrotransporte.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvalidarRegistroRequestDTO(

        @NotBlank(message = "A justificativa é obrigatória")
        @Size(max = 255, message = "A justificativa deve possuir no máximo 255 caracteres")
        String justificativa

) {
}
