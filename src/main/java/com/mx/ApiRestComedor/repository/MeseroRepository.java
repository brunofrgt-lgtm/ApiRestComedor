package com.mx.ApiRestComedor.repository;

import com.mx.ApiRestComedor.entity.Mesero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MeseroRepository extends JpaRepository<Mesero, Integer> {

    // Valida nombre completo (APM puede ser null)
    @Query("""
           select count(m) > 0 from Mesero m
           where upper(m.nombre) = upper(?1)
             and upper(m.app) = upper(?2)
             and upper(coalesce(m.apm,'#NULL#')) = upper(coalesce(?3,'#NULL#'))
           """)
    boolean existsNombreCompleto(String nombre, String app, String apm);
}
