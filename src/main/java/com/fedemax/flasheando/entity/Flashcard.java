package com.fedemax.flasheando.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "flashcards")
public class Flashcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String frente;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reverso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mazo_id", nullable = false)
    private Mazo mazo;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // Campos para lógica de repetición espaciada en un futuro
    private int nivelConocimiento = 0;
    private LocalDateTime proximoRepaso = LocalDateTime.now();

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFrente() { return frente; }
    public void setFrente(String frente) { this.frente = frente; }

    public String getReverso() { return reverso; }
    public void setReverso(String reverso) { this.reverso = reverso; }

    public Mazo getMazo() { return mazo; }
    public void setMazo(Mazo mazo) { this.mazo = mazo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public int getNivelConocimiento() { return nivelConocimiento; }
    public void setNivelConocimiento(int nivelConocimiento) { this.nivelConocimiento = nivelConocimiento; }

    public LocalDateTime getProximoRepaso() { return proximoRepaso; }
    public void setProximoRepaso(LocalDateTime proximoRepaso) { this.proximoRepaso = proximoRepaso; }
}
