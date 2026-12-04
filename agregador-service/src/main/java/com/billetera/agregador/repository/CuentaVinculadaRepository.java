package com.billetera.agregador.repository;

import com.billetera.agregador.entity.CuentaVinculada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CuentaVinculadaRepository extends JpaRepository<CuentaVinculada, Long> {

    /** Trae cuentas con su banco en una sola consulta (evita el problema N+1). */
    @Query("select c from CuentaVinculada c join fetch c.banco b join fetch c.titular t "
            + "where t.id = :titularId order by b.nombre, c.id")
    List<CuentaVinculada> findByTitularConBanco(@Param("titularId") Long titularId);

    @Query("select c from CuentaVinculada c join fetch c.banco join fetch c.titular order by c.id")
    List<CuentaVinculada> findAllConBanco();

    boolean existsByBancoIdAndNumeroCuenta(Long bancoId, String numeroCuenta);

    boolean existsByTitularId(Long titularId);

    boolean existsByBancoId(Long bancoId);
}
