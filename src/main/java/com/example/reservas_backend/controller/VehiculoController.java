package com.example.reservas_backend.controller;

import com.example.reservas_backend.entity.Vehiculo;
import com.example.reservas_backend.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;




    @RestController
    @RequestMapping("/api/vehiculos")
    @CrossOrigin(origins = "*") // Permite peticiones desde la app Android
    public class VehiculoController {

        @Autowired
        private VehiculoRepository vehiculoRepository;

        // 1. Obtener todos los vehículos
        @GetMapping
        public List<Vehiculo> obtenerTodos() {
            return vehiculoRepository.findAll();
        }

        // 2. Obtener solo vehículos disponibles
        @GetMapping("/disponibles")
        public List<Vehiculo> obtenerDisponibles() {
            return vehiculoRepository.findByEstado("DISPONIBLE");
        }

        // 3. Crear un nuevo vehículo
        @PostMapping
        public Vehiculo crearVehiculo(@RequestBody Vehiculo vehiculo) {
            if (vehiculo.getEstado() == null || vehiculo.getEstado().isEmpty()) {
                vehiculo.setEstado("DISPONIBLE");
            }
            return vehiculoRepository.save(vehiculo);
        }

        // 4. Modificar un vehículo existente por ID
        @PutMapping("/{id}")
        public ResponseEntity<Vehiculo> modificarVehiculo(@PathVariable Integer id, @RequestBody Vehiculo vehiculoActualizado) {
            return vehiculoRepository.findById(id).map(vehiculo -> {
                vehiculo.setMarca(vehiculoActualizado.getMarca());
                vehiculo.setModelo(vehiculoActualizado.getModelo());
                vehiculo.setPatentePlaca(vehiculoActualizado.getPatentePlaca());
                if (vehiculoActualizado.getEstado() != null && !vehiculoActualizado.getEstado().isEmpty()) {
                    vehiculo.setEstado(vehiculoActualizado.getEstado());
                }
                Vehiculo guardado = vehiculoRepository.save(vehiculo);
                return ResponseEntity.ok(guardado);
            }).orElse(ResponseEntity.notFound().build());
        }

        // 5. Eliminar un vehículo por ID
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarVehiculo(@PathVariable Integer id) {
            if (!vehiculoRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            vehiculoRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
    }
