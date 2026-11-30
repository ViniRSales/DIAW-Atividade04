package br.pucminas.pokedex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.service.PokemonTypeService;

/** {@code GET /api/types}: catálogo de tipos (para o filtro e o formulário). */
@RestController
@RequestMapping("/api/types")
public class PokemonTypeController {

    private final PokemonTypeService typeService;

    public PokemonTypeController(PokemonTypeService typeService) {
        this.typeService = typeService;
    }

    @GetMapping
    public List<PokemonType> list() {
        return typeService.findAll();
    }
}
