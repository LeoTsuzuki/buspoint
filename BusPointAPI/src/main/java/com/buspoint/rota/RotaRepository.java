package com.buspoint.rota;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RotaRepository extends JpaRepository<Rota, Long> {

    List<Rota> findByStatusRotaTrue();

}