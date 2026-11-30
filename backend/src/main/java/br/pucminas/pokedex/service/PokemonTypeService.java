package br.pucminas.pokedex.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.repository.PokemonTypeRepository;

/** Regras de leitura dos tipos de Pokémon. */
@Service
public class PokemonTypeService {

    private final PokemonTypeRepository typeRepository;

    public PokemonTypeService(PokemonTypeRepository typeRepository) {
        this.typeRepository = typeRepository;
    }

    public List<PokemonType> findAll() {
        return typeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    /**
     * Mapa nome → nome oficial, sem diferenciar maiúsculas
     * (ex.: "fire" → "Fire"). Usado para validar e padronizar os tipos recebidos.
     */
    public Map<String, String> officialNamesIgnoringCase() {
        Map<String, String> names = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        typeRepository.findAll().forEach(type -> names.put(type.getName(), type.getName()));
        return names;
    }
}
