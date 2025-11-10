package com.udipsai.ms_citas.persistence.postgresql.repository;


import com.udipsai.ms_citas.persistence.postgresql.entity.VistaCitasCompleta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface VistaCitasCompletaRepository extends JpaRepository<VistaCitasCompleta, Integer> {
    Page<VistaCitasCompleta> findByFichaPaciente(Integer fichaPaciente, Pageable pageable);
}