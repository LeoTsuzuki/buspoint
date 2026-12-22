package com.buspoint.matricula.dto;

import jakarta.validation.constraints.NotNull;

//dados necessários para matricular
public record MatriculaRequestDTO(

        // Identifica o aluno que será matriculado
        @NotNull(message = "O aluno é obrigatório")
        Long idAluno,

        // Identifica a rota escolhida
        @NotNull(message = "A rota é obrigatória")
        Long idRota

) {
}