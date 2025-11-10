package com.udipsai.ms_autentificacion.persistence.repository;

import com.udipsai.ms_autentificacion.persistence.entity.UsuarioRolEntity;
import com.udipsai.ms_autentificacion.persistence.entity.UsuarioRolId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRolRepository extends JpaRepository<UsuarioRolEntity, UsuarioRolId> {

}
