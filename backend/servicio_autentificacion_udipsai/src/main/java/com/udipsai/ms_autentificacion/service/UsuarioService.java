package com.udipsai.ms_autentificacion.service;

import com.udipsai.ms_autentificacion.persistence.entity.UsuarioEntity;
import com.udipsai.ms_autentificacion.persistence.entity.UsuarioRolEntity;
import com.udipsai.ms_autentificacion.persistence.entity.RolEntity;
import com.udipsai.ms_autentificacion.persistence.repository.UsuarioRepository;
import com.udipsai.ms_autentificacion.service.dto.RegisterDto;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolService usuarioRolService;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(UsuarioService.class);

    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository, UsuarioRolService usuarioRolService,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioRolService = usuarioRolService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioEntity saveUsuario(RegisterDto usuarioRegister) {
        logger.info("saveUsuario()");
        logger.info("Guardando usuario con cédula: " + usuarioRegister.getCedula());
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setCedula(usuarioRegister.getCedula());
        usuario.setEmail(usuarioRegister.getEmail());
        usuario.setEstado("A");
        usuario.setContrasenia(passwordEncoder.encode(usuarioRegister.getContrasenia()));

        UsuarioEntity savedUsuario = usuarioRepository.save(usuario);

        if (savedUsuario.getCedula() != null) {
            UsuarioRolEntity usuarioRol = new UsuarioRolEntity();
            usuarioRol.setIdUsuario(savedUsuario.getIdUsuario());

            RolEntity rolEntity = mapRoleToRolEntity(usuarioRegister.getRol());
            usuarioRol.setRol(rolEntity);

            usuarioRol.setFechaAsignacion(LocalDateTime.now());

            usuarioRolService.createUsuarioRol(usuarioRol);
        }

        logger.info("Usuario guardado con datos:");
        logger.info("Cedula: " + savedUsuario.getCedula());
        logger.info("Email: " + savedUsuario.getEmail());
        logger.info("Estado: " + savedUsuario.getEstado());

        return savedUsuario;
    }

    public Optional<UsuarioEntity> findByCedula(String cedula) {
        return usuarioRepository.findByCedula(cedula);
    }

    public List<UsuarioEntity> findAllUsuarios() {
        return (List<UsuarioEntity>) usuarioRepository.findAll();
    }

    public List<String> getUsuarioRoles(String cedula) {
        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findByCedula(cedula);
        if (usuarioOptional.isPresent()) {
            UsuarioEntity usuario = usuarioOptional.get();
            return usuario.getUsuarioRoles().stream()
                    .map(usuarioRol -> usuarioRol.getRol().getNombre())
                    .collect(Collectors.toList());
        } else {
            return null;
        }
    }

    @Transactional
    public void deleteUsuarioByCedula(String cedula) {
        usuarioRepository.deleteByCedula(cedula);
    }

    @Transactional
    public void updateUsuario(UsuarioEntity updatedUsuario) {
        if (!usuarioRepository.existsByCedula(updatedUsuario.getCedula())) {
            throw new EntityNotFoundException("No se encontró un usuario con la cédula proporcionada.");
        }
        usuarioRepository.save(updatedUsuario);
    }

    private RolEntity mapRoleToRolEntity(RegisterDto.Role role) {
        // Aquí se debe mapear el enum Role a la entidad RolEntity
        // Esto puede variar según la implementación de RolEntity en la base de datos
        RolEntity rolEntity = new RolEntity();
        if (role != null) {
            switch (role) {
                case ADMIN:
                    rolEntity.setIdRol(2L); // Asumiendo que el ID 2 es para el rol "ADMIN"
                    rolEntity.setNombre("ADMIN");
                    break;
                case USER:
                default:
                    rolEntity.setIdRol(1L); // Asumiendo que el ID 1 es para el rol "USER"
                    rolEntity.setNombre("USER");
                    break;
            }
        } else {
            rolEntity.setIdRol(1L); // Asumiendo que el ID 1 es para el rol "USER"
            rolEntity.setNombre("USER");
        }

        return rolEntity;
    }
}
