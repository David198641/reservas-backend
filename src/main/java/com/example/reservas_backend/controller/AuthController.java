package com.example.reservas_backend.controller;

import com.example.reservas_backend.dto.LoginRequest;
import com.example.reservas_backend.entity.Usuario;
import com.example.reservas_backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Permite la comunicación desde Android
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Encriptador de contraseñas BCrypt
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    public ResponseEntity<?> iniciarSesion(@RequestBody LoginRequest loginRequest) {
        // 1. Buscar al usuario en PostgreSQL por su correo electrónico
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(loginRequest.getEmail());

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            String hashGuardado = usuario.getPasswordHash();
            boolean passwordValida = false;

            // 2. Comprobar contraseña (Soporta BCrypt y texto plano)
            if (hashGuardado != null && hashGuardado.startsWith("$2")) {
                // Si la BD ya tiene el hash de BCrypt
                passwordValida = passwordEncoder.matches(loginRequest.getPassword(), hashGuardado);
            } else {
                // Si la BD aún tiene texto plano (usuarios antiguos)
                if (hashGuardado != null && hashGuardado.equals(loginRequest.getPassword())) {
                    passwordValida = true;
                    // 🔄 AUTO-ENCRIPTAR: La convertimos a BCrypt en la BD para las próximas veces
                    usuario.setPasswordHash(passwordEncoder.encode(loginRequest.getPassword()));
                    usuarioRepository.save(usuario);
                }
            }

            if (passwordValida) {
                // 3. Crear la respuesta JSON idéntica a lo que espera Android Studio
                Map<String, Object> response = new HashMap<>();
                response.put("id", usuario.getId());
                response.put("nombre", usuario.getNombre());
                response.put("email", usuario.getEmail());
                response.put("nombreRol", usuario.getRol() != null ? usuario.getRol().getNombre() : "");
                response.put("rolId", usuario.getRol() != null ? usuario.getRol().getId() : 1);

                return ResponseEntity.ok(response);
            }
        }

        // Si el correo no existe o la contraseña no coincide
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Correo o contraseña incorrectos");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }
}
