package com.udipsai.ms_autentificacion.persistence.repository;

import com.udipsai.ms_autentificacion.persistence.entity.UsuarioEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends CrudRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByCedula(String cedula);
    void deleteByCedula(String cedula);
    boolean existsByCedula(String cedula);
}
