package com.example.reservas_backend.controller;

import com.example.reservas_backend.entity.Rol;
import com.example.reservas_backend.entity.Usuario;
import com.example.reservas_backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // 👈 Para encriptación
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*") // Permite la comunicación desde Android
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Encriptador de contraseñas
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 1. Obtener todos los usuarios
    @GetMapping
    public List<Usuario> obtenerTodos() {
        List<Usuario> lista = usuarioRepository.findAll();
        for (Usuario u : lista) {
            if (u.getRol() != null) {
                u.setRolId(u.getRol().getId());
            }
        }
        return lista;
    }

    // 2. Crear un nuevo usuario con contraseña encriptada
    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(@RequestBody Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            return ResponseEntity.status(409).build(); // 409 Conflict si el email ya existe
        }

        // Obtener la contraseña enviada desde Android (o '123456' por defecto)
        String passPlano = (usuario.getPassword() != null && !usuario.getPassword().isEmpty())
                ? usuario.getPassword() : "123456";

        // 🔒 ENCRIPTAR CON BCRYPT ANTES DE GUARDAR EN LA BASE DE DATOS
        usuario.setPasswordHash(passwordEncoder.encode(passPlano));

        // Asignamos el Rol según el rolId que envió Android
        if (usuario.getRolId() != null) {
            Rol r = new Rol();
            r.setId(usuario.getRolId());
            usuario.setRol(r);
        }

        Usuario guardado = usuarioRepository.save(usuario);
        if (guardado.getRol() != null) {
            guardado.setRolId(guardado.getRol().getId());
        }
        return ResponseEntity.ok(guardado);
    }

    // 3. Modificar un usuario existente
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> modificarUsuario(@PathVariable Integer id, @RequestBody Usuario usuarioActualizado) {
        return usuarioRepository.findById(id).map(usuario -> {
            usuario.setNombre(usuarioActualizado.getNombre());
            usuario.setEmail(usuarioActualizado.getEmail());

            // Si se envió una nueva contraseña en la edición, la encriptamos y actualizamos
            if (usuarioActualizado.getPassword() != null && !usuarioActualizado.getPassword().isEmpty()) {
                usuario.setPasswordHash(passwordEncoder.encode(usuarioActualizado.getPassword()));
            }

            // Actualizar Rol si cambió
            if (usuarioActualizado.getRolId() != null) {
                Rol r = new Rol();
                r.setId(usuarioActualizado.getRolId());
                usuario.setRol(r);
            }

            Usuario guardado = usuarioRepository.save(usuario);
            if (guardado.getRol() != null) {
                guardado.setRolId(guardado.getRol().getId());
            }
            return ResponseEntity.ok(guardado);
        }).orElse(ResponseEntity.notFound().build());
    }

    // 4. Eliminar un usuario por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Integer id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        usuarioRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

}
