package com.ejemplo.nba.controller;

import com.ejemplo.nba.model.Jugador;
import com.ejemplo.nba.repository.JugadorRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/jugadores")
public class JugadorController {

    private final JugadorRepository repositorio;

    public JugadorController(JugadorRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Jugador> listarJugadores() {
        return repositorio.findAll(Sort.by("id"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Jugador registrarJugador(@Valid @RequestBody Jugador nuevoJugador) {
        nuevoJugador.setId(null);
        return repositorio.save(nuevoJugador);
    }

    @PutMapping("/{id}")
    @Transactional
    public Jugador actualizarJugador(@PathVariable long id, @Valid @RequestBody Jugador datos) {
        Jugador jugador = buscarJugador(id);
        jugador.setNombre(datos.getNombre());
        jugador.setEquipo(datos.getEquipo());
        jugador.setPosicion(datos.getPosicion());
        jugador.setPuntosPorPartido(datos.getPuntosPorPartido());
        jugador.setNumeroTriples(datos.getNumeroTriples());
        return repositorio.save(jugador);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminarJugador(@PathVariable long id) {
        repositorio.delete(buscarJugador(id));
    }

    private Jugador buscarJugador(long id) {
        return repositorio.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jugador no encontrado"));
    }
}
