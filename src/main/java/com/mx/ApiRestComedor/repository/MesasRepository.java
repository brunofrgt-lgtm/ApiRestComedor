package com.mx.ApiRestComedor.repository;

import com.mx.ApiRestComedor.entity.Mesas;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MesasRepository extends JpaRepository<Mesas, Integer> {
    boolean existsByNumMesa(Integer numMesa);
}
