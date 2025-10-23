package org.torneo_futbol.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.torneo_futbol.model.Jugador;

@Repository
public interface IJugadorRepository extends JpaRepository<Jugador, Integer> {
}
