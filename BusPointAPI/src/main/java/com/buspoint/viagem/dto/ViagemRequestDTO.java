package com.buspoint.viagem.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/*Dados que entram para criar uma nova viagem
 
 obs: Recebemos apenas os IDs das entidades relacionadas,
 e não os objetos completos */
public record ViagemRequestDTO(

        // Data em que a viagem será realizada
        @NotNull(message = "A data da viagem é obrigatória")
        LocalDate dataViagem,

        // Horario previsto para o inicio da viagem
        @NotNull(message = "O horário de início é obrigatório")
        LocalTime horaInicio,

        // Identifica a rota da viagem
        @NotNull(message = "A rota é obrigatória")
        Long idRota,

        // Identifica o motorista responsavel
        @NotNull(message = "O motorista é obrigatório")
        Long idMotorista,

        // Identifica o onibus utilizado
        @NotNull(message = "O ônibus é obrigatório")
        Long idOnibus

) {
}