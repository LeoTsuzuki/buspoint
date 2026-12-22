package com.buspoint.registrotransporte;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistroTransporteRepository
        extends JpaRepository<RegistroTransporte, RegistroTransporteId> {

    // Busca os registros de um aluno
    List<RegistroTransporte> findByAlunoIdUsuario(Long idAluno);

    // Busca os registros de uma viagem
    List<RegistroTransporte> findByViagemIdViagem(Long idViagem);

    // Verifica se o registro já existe
    boolean existsByAlunoIdUsuarioAndViagemIdViagemAndTipoRegistro(
            Long idAluno,
            Long idViagem,
            TipoRegistro tipoRegistro
    );

    // Conta os registros ativos de um tipo na viagem
    long countByViagemIdViagemAndTipoRegistroAndStatusTrue(
            Long idViagem,
            TipoRegistro tipoRegistro
    );

    // Verifica se existe um registro ativo
    boolean existsByAlunoIdUsuarioAndViagemIdViagemAndTipoRegistroAndStatusTrue(
            Long idAluno,
            Long idViagem,
            TipoRegistro tipoRegistro
    );

    // Busca os registros ativos de um aluno por tipo
    List<RegistroTransporte> findByAlunoIdUsuarioAndTipoRegistroAndStatusTrue(
            Long idAluno,
            TipoRegistro tipoRegistro
    );

    // Busca os registros ativos de uma viagem por tipo
    List<RegistroTransporte> findByViagemIdViagemAndTipoRegistroAndStatusTrue(Long idViagem, TipoRegistro tipoRegistro);
}