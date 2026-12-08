package com.example.reservas_backend.repository;


import com.example.reservas_backend.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

    @Repository
    public interface ReservaRepository extends JpaRepository<Reserva, Integer> {


        // 1. Busca si existe alguna reserva ACTIVA que se solape al guardar
        @Query("SELECT r FROM Reserva r WHERE r.vehiculoId = :vehiculoId " +
                "AND r.estadoReserva = 'ACTIVA' " +
                "AND r.fechaInicio < :fechaFin " +
                "AND r.fechaFin > :fechaInicio")
        List<Reserva> encontrarSolapamientos(
                @Param("vehiculoId") Integer vehiculoId,
                @Param("fechaInicio") LocalDateTime fechaInicio,
                @Param("fechaFin") LocalDateTime fechaFin
        );

        // 2. Trae las reservas activas de un día concreto para filtrar los desplegables
        List<Reserva> findByVehiculoIdAndEstadoReservaAndFechaInicioBetween(
                Integer vehiculoId,
                String estadoReserva,
                LocalDateTime inicioDia,
                LocalDateTime finDia
        );

        // 3. Trae todo el historial de un vehículo
        List<Reserva> findByVehiculoIdOrderByFechaInicioDesc(Integer vehiculoId);


        List<Reserva> findByUsuarioId(Integer usuarioId);
    }
