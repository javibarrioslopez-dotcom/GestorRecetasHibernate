package org.example;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nombre;

    @OneToMany(mappedBy = "categoria")
    private List<Receta> recetas;

    public Categoria() {
    }

    public String getNombre() {
        return nombre;
    }
}