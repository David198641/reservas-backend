package com.example.reservas_backend.repository;

import com.example.reservas_backend.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Integer> {
    // Busca automáticamente en PostgreSQL los vehículos por su estado
    List<Vehiculo> findByEstado(String estado);
}
