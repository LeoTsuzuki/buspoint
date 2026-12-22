package com.buspoint.viagem.dto;

import jakarta.validation.constraints.Size;

public record FinalizarViagemRequestDTO(

        @Size(max = 255, message = "A observação deve possuir no máximo 255 caracteres")
        String observacaoFinalizacao

) {
}
