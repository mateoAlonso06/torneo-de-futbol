package org.torneo_futbol.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.torneo_futbol.model.EntidadComercial;

import java.util.List;

public interface IEntidadComercialRepository extends JpaRepository<EntidadComercial, Integer> {
    @Query("SELECT e.id FROM EntidadComercial e")
    Page<Integer> findAllIds(Pageable pageable);

    // 2. Traer las entidades comerciales y sus equipos por los IDs obtenidos
    @Query("SELECT DISTINCT e FROM EntidadComercial e LEFT JOIN FETCH e.equipos WHERE e.id IN :ids")
    List<EntidadComercial> findAllWithEquiposByIds(@Param("ids") List<Integer> ids);

}
