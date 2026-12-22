package com.buspoint.pontoparada;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PontoParadaRepository
        extends JpaRepository<PontoParada, Long> {
}