package com.buspoint.viagem.dto;

import com.buspoint.viagem.StatusViagem;
import com.buspoint.viagem.Viagem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

//define os dados que seram devolvidos pela API
public record ViagemResponseDTO(

        Long idViagem,

        LocalDate dataViagem,

        LocalTime horaInicio,

        LocalTime horaFim,

        StatusViagem status,

        String observacaoFinalizacao,

        Long idRota,

        String nomeRota,

        Long idMotorista,

        String nomeMotorista,

        Long idOnibus,

        String placaOnibus,

        LocalDateTime iniciadaEm

) {

    //Converte a entidade Viagem para o DTO de resposta
    public static ViagemResponseDTO fromEntity(Viagem viagem) {

        return new ViagemResponseDTO(

                viagem.getIdViagem(),

                viagem.getDataViagem(),

                viagem.getHoraInicio(),

                viagem.getHoraFim(),

                viagem.getStatus(),

                viagem.getObservacaoFinalizacao(),

                viagem.getRota().getIdRota(),

                viagem.getRota().getNomeRota(),

                viagem.getMotorista().getIdUsuario(),

                viagem.getMotorista().getNomeUsuario(),

                viagem.getOnibus().getIdOnibus(),

                viagem.getOnibus().getPlacaOnibus(),
                
                viagem.getIniciadaEm()
        );
    }
}