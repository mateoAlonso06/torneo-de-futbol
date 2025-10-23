package org.torneo_futbol.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Equipo {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    @OneToMany(mappedBy = "equipo", fetch =  FetchType.LAZY)
    private Set<Jugador> jugadores = new HashSet<>();

    @ManyToMany(mappedBy = "equipos", fetch = FetchType.LAZY)
    private Set<Torneo> torneos = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entidad_comercial_id")
    private EntidadComercial entidadComercial;

    @OneToOne(mappedBy = "equipo")
    private DirectorTecnico directorTecnico;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Equipo equipo = (Equipo) o;
        return Objects.equals(id, equipo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
