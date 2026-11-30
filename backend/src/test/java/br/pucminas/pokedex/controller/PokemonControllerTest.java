package br.pucminas.pokedex.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.pucminas.pokedex.dto.PokemonRequest;
import br.pucminas.pokedex.exception.ConflictException;
import br.pucminas.pokedex.exception.ResourceNotFoundException;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.service.PokemonService;

/** Testa a camada web (rotas, status HTTP, validação e erros) com o service simulado. */
@WebMvcTest(PokemonController.class)
class PokemonControllerTest {

    private static final String PIKACHU_JSON = """
            { "id": 25, "name": "Pikachu", "hp": 35, "attack": 55, "defense": 40,
              "specialAttack": 50, "specialDefense": 50, "speed": 90, "types": ["Electric"] }
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PokemonService pokemonService;

    private static Pokemon pikachu() {
        return new Pokemon(25, "Pikachu", 35, 55, 40, 50, 50, 90, List.of("Electric"));
    }

    @Test
    void listaRepassandoFiltros() throws Exception {
        when(pokemonService.findAll("pika", "electric")).thenReturn(List.of(pikachu()));

        mvc.perform(get("/api/pokemons").param("name", "pika").param("type", "electric"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(25))
                .andExpect(jsonPath("$[0].name").value("Pikachu"))
                .andExpect(jsonPath("$[0].specialAttack").value(50))
                .andExpect(jsonPath("$[0].types[0]").value("Electric"));
    }

    @Test
    void buscaPorId() throws Exception {
        when(pokemonService.findById(25)).thenReturn(pikachu());

        mvc.perform(get("/api/pokemons/25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pikachu"));
    }

    @Test
    void buscaPorIdInexistenteRetorna404ComProblemDetail() throws Exception {
        when(pokemonService.findById(999)).thenThrow(new ResourceNotFoundException("Pokémon 999 não encontrado"));

        mvc.perform(get("/api/pokemons/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("Pokémon 999 não encontrado"));
    }

    @Test
    void idNaoNumericoRetorna400() throws Exception {
        mvc.perform(get("/api/pokemons/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valor inválido para o parâmetro 'id': abc"));
    }

    @Test
    void cadastraRetornando201ComLocation() throws Exception {
        when(pokemonService.create(any(PokemonRequest.class))).thenReturn(pikachu());

        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(PIKACHU_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/pokemons/25"))
                .andExpect(jsonPath("$.id").value(25));
    }

    @Test
    void cadastroInvalidoRetorna400ComErroPorCampo() throws Exception {
        String invalid = """
                { "id": -1, "name": " ", "hp": 300, "attack": 0, "defense": 40,
                  "specialAttack": 50, "specialDefense": 50,
                  "types": ["Fire", "Water", "Grass"] }
                """;

        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.id").value("O ID deve ser um número positivo"))
                .andExpect(jsonPath("$.errors.name").value("O nome é obrigatório"))
                .andExpect(jsonPath("$.errors.hp").value("O atributo deve estar entre 1 e 255"))
                .andExpect(jsonPath("$.errors.attack").value("O atributo deve estar entre 1 e 255"))
                .andExpect(jsonPath("$.errors.speed").value("O atributo é obrigatório"))
                .andExpect(jsonPath("$.errors.types").value("Um Pokémon tem no máximo 2 tipos"));

        verify(pokemonService, never()).create(any());
    }

    @Test
    void jsonMalFormadoRetorna400() throws Exception {
        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content("{ \"hp\": \"abc\" "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void cadastroDeIdExistenteRetorna409() throws Exception {
        when(pokemonService.create(any())).thenThrow(new ConflictException("Já existe um Pokémon com o ID 25"));

        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(PIKACHU_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um Pokémon com o ID 25"));
    }

    @Test
    void atualiza() throws Exception {
        when(pokemonService.update(eq(25), any(PokemonRequest.class))).thenReturn(pikachu());

        mvc.perform(put("/api/pokemons/25").contentType(MediaType.APPLICATION_JSON).content(PIKACHU_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(25));
    }

    @Test
    void removeRetornando204() throws Exception {
        mvc.perform(delete("/api/pokemons/25")).andExpect(status().isNoContent());

        verify(pokemonService).delete(25);
    }

    @Test
    void removerInexistenteRetorna404() throws Exception {
        doThrow(new ResourceNotFoundException("Pokémon 999 não encontrado")).when(pokemonService).delete(999);

        mvc.perform(delete("/api/pokemons/999")).andExpect(status().isNotFound());
    }

    @Test
    void corsLiberaOFrontendViteLocal() throws Exception {
        mvc.perform(options("/api/pokemons/25")
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "DELETE"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void corsBloqueiaOrigemDesconhecida() throws Exception {
        mvc.perform(options("/api/pokemons")
                .header("Origin", "https://site-qualquer.com")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
