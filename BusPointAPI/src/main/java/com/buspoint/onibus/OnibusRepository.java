package com.buspoint.onibus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OnibusRepository extends JpaRepository<Onibus, Long> {

    boolean existsByPlacaOnibus(String placaOnibus);

    List<Onibus> findByStatusOnibusTrue();
}