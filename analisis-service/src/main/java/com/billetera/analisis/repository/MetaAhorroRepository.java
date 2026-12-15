package com.billetera.analisis.repository;

import com.billetera.analisis.entity.MetaAhorro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetaAhorroRepository extends JpaRepository<MetaAhorro, Long> {

    List<MetaAhorro> findByTitularIdOrderByFechaCreacionDesc(Long titularId);

    boolean existsByTitularIdAndNombreIgnoreCase(Long titularId, String nombre);

    boolean existsByTitularIdAndNombreIgnoreCaseAndIdNot(Long titularId, String nombre, Long id);
}
