package org.torneo_futbol.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.model.Torneo;

@Repository
public interface ITorneoRepository extends JpaRepository<Torneo, Integer> {
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM Torneo t JOIN t.equipos e WHERE t.id = :torneoId AND e.id = :equipoId")
    boolean existsEquipoInTorneo(@Param("torneoId") Integer torneoId, @Param("equipoId") Integer equipoId);

    @Query("SELECT t.equipos FROM Torneo t WHERE t.id = :torneoId" )
    Page<Equipo> findEquiposByTorneoId(@Param("torneoId") Integer id, Pageable pageable);
}
