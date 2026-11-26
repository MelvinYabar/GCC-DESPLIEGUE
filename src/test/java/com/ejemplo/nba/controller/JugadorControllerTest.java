package com.ejemplo.nba.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:nba-test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class JugadorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void debeMostrarLaBienvenidaEnLaRutaPrincipal() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacion").value("NBA Jugadores API"))
                .andExpect(jsonPath("$.estado").value("La aplicacion esta funcionando correctamente"));
    }

    @Test
    void debeListarUnaBaseVacia() throws Exception {
        mockMvc.perform(get("/api/jugadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void debeCompletarElCrudDeUnJugador() throws Exception {
        Map<String, Object> jugador = Map.of(
                "nombre", "LeBron James",
                "equipo", "Los Angeles Lakers",
                "posicion", "Alero",
                "puntosPorPartido", 27.1,
                "numeroTriples", 45
        );

        String respuesta = mockMvc.perform(post("/api/jugadores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jugador)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("LeBron James"))
                .andExpect(jsonPath("$.numeroTriples").value(45))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(respuesta).get("id").asLong();
        mockMvc.perform(get("/api/jugadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        var cambios = new java.util.HashMap<>(jugador);
        cambios.put("numeroTriples", 46);
        mockMvc.perform(put("/api/jugadores/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cambios)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroTriples").value(46));

        mockMvc.perform(get("/api/jugadores"))
                .andExpect(jsonPath("$[0].numeroTriples").value(46));
        mockMvc.perform(delete("/api/jugadores/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/jugadores"))
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(delete("/api/jugadores/{id}", id))
                .andExpect(status().isNotFound());
    }
}
