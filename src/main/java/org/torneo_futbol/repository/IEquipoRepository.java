package org.torneo_futbol.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.model.Jugador;

import java.util.Optional;

@Repository
public interface IEquipoRepository extends JpaRepository<Equipo, Integer> {
    @Query("SELECT e.jugadores FROM Equipo e WHERE e.id = :equipoId")
    Page<Jugador> findJugadoresByEquipo(@Param("equipoId") Integer equipoId, Pageable pageable);

    @Query("SELECT e FROM Equipo e " +
            "LEFT JOIN FETCH e.jugadores " +
            "LEFT JOIN FETCH e.directorTecnico " +
            "LEFT JOIN FETCH e.entidadComercial " +
            "LEFT JOIN FETCH e.torneos " +
            "WHERE e.id = :id")
    Optional<Equipo> findByIdWithAllRelations(@Param("id") Integer id);

    @Query("SELECT e FROM Equipo e " +
            "LEFT JOIN FETCH e.jugadores " +
            "LEFT JOIN FETCH e.directorTecnico " +
            "LEFT JOIN FETCH e.entidadComercial " +
            "LEFT JOIN FETCH e.torneos " +
            "WHERE e.nombre = :nombre")
    Optional<Equipo> findByNombre(@Param("nombre") String nombre);
}
