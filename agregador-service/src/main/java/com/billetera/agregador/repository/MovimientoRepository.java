package com.billetera.agregador.repository;

import com.billetera.agregador.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    @Query("select m from Movimiento m join fetch m.cuenta c join fetch c.banco "
            + "where c.titular.id = :titularId order by m.fecha desc, m.id desc")
    List<Movimiento> findByTitular(@Param("titularId") Long titularId);

    @Query("select m.referenciaExterna from Movimiento m where m.cuenta.id = :cuentaId")
    List<String> referenciasDeCuenta(@Param("cuentaId") Long cuentaId);

    /** Suma de gastos (montos negativos) por categoría en un rango de fechas. */
    @Query("select m.categoria, sum(m.monto) from Movimiento m "
            + "where m.cuenta.titular.id = :titularId and m.monto < 0 and m.fecha between :desde and :hasta "
            + "group by m.categoria")
    List<Object[]> gastosPorCategoria(@Param("titularId") Long titularId,
                                      @Param("desde") LocalDate desde,
                                      @Param("hasta") LocalDate hasta);

    @Query("select coalesce(sum(m.monto), 0) from Movimiento m "
            + "where m.cuenta.titular.id = :titularId and m.monto > 0 and m.fecha between :desde and :hasta")
    java.math.BigDecimal ingresos(@Param("titularId") Long titularId,
                                  @Param("desde") LocalDate desde,
                                  @Param("hasta") LocalDate hasta);

    @Modifying
    @Query("delete from Movimiento m where m.cuenta.id = :cuentaId")
    void deleteByCuentaId(@Param("cuentaId") Long cuentaId);
}
