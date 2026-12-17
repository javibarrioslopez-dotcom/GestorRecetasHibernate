package org.example;

import jakarta.persistence.*;

@Entity
@Table(name = "recetas")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nombre;

    @Column(name = "tiempo_preparacion")
    private int tiempoPreparacion;

    private String dificultad;

    private int raciones;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public Receta() {
    }

    public Receta(String nombre, int tiempoPreparacion, String dificultad, int raciones, Categoria categoria) {
        this.nombre = nombre;
        this.tiempoPreparacion = tiempoPreparacion;
        this.dificultad = dificultad;
        this.raciones = raciones;
        this.categoria = categoria;
    }

    public void setTiempoPreparacion(int tiempoPreparacion) {
        this.tiempoPreparacion = tiempoPreparacion;
    }

    public void setRaciones(int raciones) {
        this.raciones = raciones;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    @Override
    public String toString() {
        return id + ", " + nombre + ", " + tiempoPreparacion + ", " + dificultad + ", " + raciones;
    }
}