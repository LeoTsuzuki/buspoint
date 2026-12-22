package com.buspoint.viagem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public interface ViagemRepository
        extends JpaRepository<Viagem, Long> {

    
    //Busca todas as viagens de uma determinada data
    List<Viagem> findByDataViagem(LocalDate dataViagem);

    //busca as viagens de uma rota
    List<Viagem> findByRotaIdRota(Long idRota);

    // Viagens de várias rotas (usado para listar as viagens de um aluno)
    List<Viagem> findByRotaIdRotaIn(java.util.Collection<Long> idsRota);

    // O motorista tem alguma viagem nesta rota?
    boolean existsByRotaIdRotaAndMotoristaIdUsuario(Long idRota, Long idMotorista);

     //Busca as viagens de um motorista
     //obs: o nome depois de motorista é o ID para identificar o usuario
    List<Viagem> findByMotoristaIdUsuario(Long idMotorista);

    // busca as viagens de um onibus
    List<Viagem> findByOnibusIdOnibus(Long idOnibus);

    // Marca como NAO_REALIZADA as viagens pendentes cujo prazo de início já passou
    @Modifying
    @Query("update Viagem v set v.status = :novo where v.status = :atual "
            + "and (v.dataViagem < :limiteData "
            + "or (v.dataViagem = :limiteData and v.horaInicio < :limiteHora))")
    int marcarPendentesVencidas(@Param("atual") StatusViagem atual,
                                @Param("novo") StatusViagem novo,
                                @Param("limiteData") LocalDate limiteData,
                                @Param("limiteHora") LocalTime limiteHora);
}