package com.example.reservas_backend.controller;

import com.example.reservas_backend.entity.Reserva;
import com.example.reservas_backend.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private ReservaRepository reservaRepository;

    // 1. Crear una nueva reserva comprobando solapamientos
    @PostMapping("/crear")
    public ResponseEntity<?> crearReserva(@RequestBody Reserva nuevaReserva) {
        if (nuevaReserva.getFechaFin().isBefore(nuevaReserva.getFechaInicio()) ||
                nuevaReserva.getFechaFin().isEqual(nuevaReserva.getFechaInicio())) {
            return ResponseEntity.badRequest().body("La hora de fin debe ser posterior a la de inicio.");
        }

        List<Reserva> solapamientos = reservaRepository.encontrarSolapamientos(
                nuevaReserva.getVehiculoId(),
                nuevaReserva.getFechaInicio(),
                nuevaReserva.getFechaFin()
        );

        if (!solapamientos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El vehículo ya está reservado en ese horario. Elige otras horas o fecha.");
        }

        Reserva guardada = reservaRepository.save(nuevaReserva);
        return ResponseEntity.ok(guardada);
    }

    // 2. Obtener reservas activas de un vehículo en un día concreto (para el desplegable)
    @GetMapping("/vehiculo/{vehiculoId}/fecha/{fecha}")
    public List<Reserva> obtenerReservasPorFecha(
            @PathVariable Integer vehiculoId,
            @PathVariable String fecha) {
        LocalDate dia = LocalDate.parse(fecha);
        LocalDateTime inicioDia = dia.atStartOfDay();
        LocalDateTime finDia = dia.atTime(23, 59, 59);
        return reservaRepository.findByVehiculoIdAndEstadoReservaAndFechaInicioBetween(
                vehiculoId, "ACTIVA", inicioDia, finDia
        );
    }

    @Autowired
    private com.example.reservas_backend.repository.UsuarioRepository usuarioRepository;

    // 3. Obtener todo el historial de un vehículo con el nombre del usuario
    @GetMapping("/vehiculo/{vehiculoId}")
    public List<Reserva> obtenerHistorialVehiculo(@PathVariable Integer vehiculoId) {
        List<Reserva> historial = reservaRepository.findByVehiculoIdOrderByFechaInicioDesc(vehiculoId);

        for (Reserva r : historial) {
            usuarioRepository.findById(r.getUsuarioId()).ifPresent(usuario -> {
                r.setNombreUsuario(usuario.getNombre());
            });
        }
        return historial;
    }
    @GetMapping("/usuario/{usuarioId}")
    public List<Reserva> obtenerReservasPorUsuario(@PathVariable Integer usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId);
    }
    // 1. Eliminar una reserva por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarReserva(@PathVariable Integer id) {
        reservaRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // 2. Modificar una reserva existente por ID
    @PutMapping("/{id}")
    public ResponseEntity<Reserva> modificarReserva(@PathVariable Integer id, @RequestBody Reserva reservaActualizada) {
        return reservaRepository.findById(id).map(reserva -> {
            reserva.setFechaInicio(reservaActualizada.getFechaInicio());
            reserva.setFechaFin(reservaActualizada.getFechaFin());
            if (reservaActualizada.getVehiculoId() != null) {
                reserva.setVehiculoId(reservaActualizada.getVehiculoId());
            }
            Reserva guardada = reservaRepository.save(reserva);
            return ResponseEntity.ok(guardada);
        }).orElse(ResponseEntity.notFound().build());
    }

}
