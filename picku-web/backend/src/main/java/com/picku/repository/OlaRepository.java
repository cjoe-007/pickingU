package com.picku.repository;

import com.picku.domain.Ola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OlaRepository extends JpaRepository<Ola, Long> {

    boolean existsByCodigo(String codigo);

    Optional<Ola> findByCodigo(String codigo);
}
