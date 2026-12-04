package com.billetera.agregador.repository;

import com.billetera.agregador.entity.Presupuesto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    List<Presupuesto> findByTitularIdAndMesOrderByCategoriaAsc(Long titularId, String mes);

    List<Presupuesto> findByTitularIdOrderByMesDescCategoriaAsc(Long titularId);

    boolean existsByTitularIdAndCategoriaAndMes(Long titularId, String categoria, String mes);

    boolean existsByTitularIdAndCategoriaAndMesAndIdNot(Long titularId, String categoria, String mes, Long id);

    void deleteByTitularId(Long titularId);
}
