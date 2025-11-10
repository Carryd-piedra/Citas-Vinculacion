package com.udipsai.ms_autentificacion.web.controller;

import com.udipsai.ms_autentificacion.persistence.entity.UsuarioEntity;
import com.udipsai.ms_autentificacion.service.UsuarioService;
import com.udipsai.ms_autentificacion.service.dto.RegisterDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    @Autowired
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioEntity> saveUsuario(@RequestBody RegisterDto usuarioRegister) {
        UsuarioEntity savedUsuario = usuarioService.saveUsuario(usuarioRegister);
        return new ResponseEntity<>(savedUsuario, HttpStatus.CREATED);
    }

    @GetMapping("/{cedula}")
    public ResponseEntity<UsuarioEntity> getUsuarioByCedula(@PathVariable String cedula) {
        Optional<UsuarioEntity> usuario = usuarioService.findByCedula(cedula);
        return usuario.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/all")
    public ResponseEntity<List<UsuarioEntity>> getAllUsuarios() {
        List<UsuarioEntity> usuarios = usuarioService.findAllUsuarios();
        return new ResponseEntity<>(usuarios, HttpStatus.OK);
    }

    @GetMapping("/roles/{cedula}")
    public ResponseEntity<List<String>> getUsuarioRolesByCedula(@PathVariable String cedula) {
        Optional<List<String>> roles = Optional.ofNullable(usuarioService.getUsuarioRoles(cedula));
        return roles.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{cedula}")
    public ResponseEntity<Void> deleteUsuarioByCedula(@PathVariable String cedula) {
        usuarioService.deleteUsuarioByCedula(cedula);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{cedula}")
    public ResponseEntity<Void> updateUsuario(@PathVariable String cedula, @RequestBody UsuarioEntity updatedUsuario) {
        if (!cedula.equals(updatedUsuario.getCedula())) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        try {
            usuarioService.updateUsuario(updatedUsuario);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Error e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
