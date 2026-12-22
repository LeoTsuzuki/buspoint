package com.buspoint.registrotransporte.dto;

import com.buspoint.registrotransporte.RegistroTransporte;
import com.buspoint.registrotransporte.TipoRegistro;

import java.time.LocalDateTime;

public record RegistroTransporteResponseDTO(

        Long idAluno,
        String nomeAluno,
        Long idViagem,
        Long idRota,
        String nomeRota,
        TipoRegistro tipoRegistro,
        LocalDateTime dataHora,
        String justificativa,
        Boolean status

) {

    // Converte a entidade para DTO
    public static RegistroTransporteResponseDTO fromEntity(
            RegistroTransporte registro) {

        return new RegistroTransporteResponseDTO(
                registro.getAluno().getIdUsuario(),
                registro.getAluno().getNomeUsuario(),
                registro.getViagem().getIdViagem(),
                registro.getViagem().getRota().getIdRota(),
                registro.getViagem().getRota().getNomeRota(),
                registro.getTipoRegistro(),
                registro.getDataHora(),
                registro.getJustificativa(),
                registro.getStatus()
        );
    }
}
