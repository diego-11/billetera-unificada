package com.billetera.agregador.repository;

import com.billetera.agregador.entity.Titular;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TitularRepository extends JpaRepository<Titular, Long> {

    Optional<Titular> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);
}
