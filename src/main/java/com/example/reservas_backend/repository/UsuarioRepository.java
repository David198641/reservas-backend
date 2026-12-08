package com.example.reservas_backend.repository;

import com.example.reservas_backend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Esta función buscará en PostgreSQL de forma automática filtrando por el email
    Optional<Usuario> findByEmail(String email);
    // 👇 AGREGA ESTA LÍNEA
    boolean existsByEmail(String email);
}
