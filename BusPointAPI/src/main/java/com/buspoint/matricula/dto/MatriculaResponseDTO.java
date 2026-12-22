package com.buspoint.matricula.dto;

import com.buspoint.matricula.Matricula;

import com.buspoint.usuario.enums.*;

import java.time.LocalDate;


//Define os dados da matrícula que serão devolvidos pela API
public record MatriculaResponseDTO(

        Long idMatricula,

        Long idAluno,

        String nomeAluno,

        Long idRota,

        String nomeRota,

        LocalDate dataMatricula,

        StatusUsuario statusAluno

) {

    //Converte a entidade Matricula para o DTO de resposta
    public static MatriculaResponseDTO fromEntity(
            Matricula matricula) {

        return new MatriculaResponseDTO(

                matricula.getIdMatricula(),

                matricula.getAluno().getIdUsuario(),

                matricula.getAluno().getNomeUsuario(),

                matricula.getRota().getIdRota(),

                matricula.getRota().getNomeRota(),

                matricula.getDataMatricula(),

                matricula.getAluno().getStatusUsuario()
        );
    }
}