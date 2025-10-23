package org.torneo_futbol.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.torneo_futbol.model.DirectorTecnico;

public interface ICoachRepository extends JpaRepository<DirectorTecnico, Integer> {
    @Query("SELECT dt FROM DirectorTecnico dt LEFT JOIN FETCH dt.equipo")
    Page<DirectorTecnico> findAllWithEquipo(Pageable pageable);
}