package com.picku.repository;

import com.picku.domain.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PerfilRepository extends JpaRepository<Perfil, Short> {

    Optional<Perfil> findByCodigo(String codigo);
}
