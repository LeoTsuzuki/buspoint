package com.buspoint.rotapontoparada;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RotaPontoParadaRepository
        extends JpaRepository<RotaPontoParada, RotaPontoParadaId> {

    List<RotaPontoParada> findByRotaIdRotaOrderByOrdemAsc(Long idRota);

    boolean existsByRotaIdRotaAndPontoParadaIdPonto(
            Long idRota,
            Long idPonto
    );

    boolean existsByRotaIdRotaAndOrdem(
            Long idRota,
            Integer ordem
    );
}