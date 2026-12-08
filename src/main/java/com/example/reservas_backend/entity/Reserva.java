package com.example.reservas_backend.entity;


import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
@Data
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "usuario_id", nullable = false)
    private Integer usuarioId;

    @Transient
    private String nombreUsuario;

    @Column(name = "vehiculo_id", nullable = false)
    private Integer vehiculoId;

    // AGREGAR ESTA LÍNEA PARA OBTENER LOS DATOS Y LA MATRÍCULA DEL VEHÍCULO
    @ManyToOne
    @JoinColumn(name = "vehiculo_id", insertable = false, updatable = false)
    private Vehiculo vehiculo;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDateTime fechaFin;

    @Column(name = "estado_reserva", length = 20)
    private String estadoReserva;

    @Column(name = "creado_en")
    private LocalDateTime creadoEn;

    @PrePersist
    protected void onCreate() {
        this.creadoEn = LocalDateTime.now();
        if (this.estadoReserva == null || this.estadoReserva.isEmpty()) {
            this.estadoReserva = "ACTIVA";
        }
    }
}