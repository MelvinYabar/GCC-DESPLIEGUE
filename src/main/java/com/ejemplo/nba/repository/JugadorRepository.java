package com.ejemplo.nba.repository;

import com.ejemplo.nba.model.Jugador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {
}
