package com.buspoint.rota.dto;

import com.buspoint.rota.Rota;

import java.time.LocalTime;

public record RotaResponseDTO(

        Long idRota,
        String nomeRota,
        LocalTime horarioInicio,
        LocalTime horarioFim,
        Boolean statusRota,
        String tipo

) {

    public static RotaResponseDTO fromEntity(Rota rota) {

        return new RotaResponseDTO(
                rota.getIdRota(),
                rota.getNomeRota(),
                rota.getHorarioInicio(),
                rota.getHorarioFim(),
                rota.getStatusRota(),
                rota.getTipo()
        );
    }
}