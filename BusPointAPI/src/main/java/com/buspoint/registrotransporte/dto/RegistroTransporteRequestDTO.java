package com.buspoint.registrotransporte.dto;

import com.buspoint.registrotransporte.TipoRegistro;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroTransporteRequestDTO(

        @NotNull(message = "O aluno é obrigatório")
        Long idAluno,

        @NotNull(message = "A viagem é obrigatória")
        Long idViagem,

        @NotNull(message = "O tipo do registro é obrigatório")
        TipoRegistro tipoRegistro,

        @Size(max = 255, message = "A justificativa deve possuir no máximo 255 caracteres")
        String justificativa

) {
}
