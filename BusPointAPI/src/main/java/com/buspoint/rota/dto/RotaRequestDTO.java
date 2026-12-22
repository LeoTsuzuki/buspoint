package com.buspoint.rota.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record RotaRequestDTO(

        @NotBlank(message = "O nome da rota é obrigatório")
        @Size(max = 100, message = "O nome da rota deve possuir no máximo 100 caracteres")
        String nomeRota,

        @NotNull(message = "O horário de início é obrigatório")
        LocalTime horarioInicio,

        @NotNull(message = "O horário de fim é obrigatório")
        LocalTime horarioFim,

        @NotBlank(message = "O tipo da rota é obrigatório")
        @Size(max = 50, message = "O tipo da rota deve possuir no máximo 50 caracteres")
        String tipo

) {
}