package com.udipsai.ms_citas.persistence.postgresql.repository;

import com.udipsai.ms_citas.persistence.postgresql.entity.UsuarioEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*
 * Repositorio de la entidad Usuario.
*/
@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByCedula(String cedula);

    Page<UsuarioEntity> findAll(Pageable pageable);

    Page<UsuarioEntity> findAllByNombres(String nombres, Pageable pageable);

    Page<UsuarioEntity> findAllByApellidos(String apellidos, Pageable pageable);

    Page<UsuarioEntity> findAllByEstado(String estado, Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByCedula(String cedula);
}
