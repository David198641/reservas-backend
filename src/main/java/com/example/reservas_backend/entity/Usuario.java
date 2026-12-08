package com.example.reservas_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "usuarios")
@Data

public class Usuario {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @Column(nullable = false, length = 100)
        private String nombre;

        @Column(nullable = false, unique = true, length = 100)
        private String email;

        @JsonIgnore // 🔒 NUNCA enviar el hash en los JSON de respuesta
        @Column(name = "password_hash", nullable = false, length = 255)
        private String passwordHash;

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // 🔒 Solo se recibe al crear, nunca se devuelve
        @Transient
        private String password;

        @ManyToOne
        @JoinColumn(name = "rol_id", nullable = false)
        private Rol rol;

        @Transient
        private Integer rolId; // Usado para conectar con el JSON de Android

        // --- GETTERS Y SETTERS ---

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPasswordHash() { return passwordHash; }
        public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public Rol getRol() { return rol; }
        public void setRol(Rol rol) { this.rol = rol; }

        public Integer getRolId() {
            if (rolId != null) return rolId;
            return (rol != null) ? rol.getId() : null;
        }
        public void setRolId(Integer rolId) { this.rolId = rolId; }


}
