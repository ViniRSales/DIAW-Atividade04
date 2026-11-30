package br.pucminas.pokedex.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.pucminas.pokedex.dto.PokemonRequest;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.service.PokemonService;
import jakarta.validation.Valid;

/**
 * Endpoints de Pokémon.
 *
 * <pre>
 * GET    /api/pokemons            lista (filtros opcionais: ?name=pika&amp;type=Electric)
 * GET    /api/pokemons/{id}       busca pelo ID
 * POST   /api/pokemons            cadastra       → 201 + Location
 * PUT    /api/pokemons/{id}       atualiza       → 200
 * DELETE /api/pokemons/{id}       remove         → 204
 * </pre>
 */
@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @GetMapping
    public List<Pokemon> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type) {
        return pokemonService.findAll(name, type);
    }

    @GetMapping("/{id}")
    public Pokemon findById(@PathVariable int id) {
        return pokemonService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Pokemon> create(@Valid @RequestBody PokemonRequest request) {
        Pokemon created = pokemonService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public Pokemon update(@PathVariable int id, @Valid @RequestBody PokemonRequest request) {
        return pokemonService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        pokemonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
