package com.buspoint.matricula;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatriculaRepository
        extends JpaRepository<Matricula, Long> {

    // Verifica se a matrícula já existe
    boolean existsByAlunoIdUsuarioAndRotaIdRota(
            Long idAluno,
            Long idRota
    );

    // Busca as matrículas de um aluno
    List<Matricula> findByAlunoIdUsuario(Long idAluno);

    // Busca as matrículas de uma rota
    List<Matricula> findByRotaIdRota(Long idRota);

}