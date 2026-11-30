package br.pucminas.pokedex.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import br.pucminas.pokedex.dto.PokemonRequest;
import br.pucminas.pokedex.exception.ConflictException;
import br.pucminas.pokedex.exception.InvalidDataException;
import br.pucminas.pokedex.exception.ResourceNotFoundException;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.repository.PokemonRepository;

/**
 * Regras de negócio dos Pokémon: busca, cadastro, edição e exclusão.
 *
 * <p>A validação de formato (campos obrigatórios, faixas) é feita no DTO com
 * Bean Validation; aqui ficam as regras que dependem do banco (ID único, tipos
 * existentes) e a consistência com os treinadores.
 */
@Service
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeService typeService;
    private final TrainerService trainerService;

    public PokemonService(PokemonRepository pokemonRepository, PokemonTypeService typeService,
            TrainerService trainerService) {
        this.pokemonRepository = pokemonRepository;
        this.typeService = typeService;
        this.trainerService = trainerService;
    }

    /** Lista os Pokémon, opcionalmente filtrando por trecho do nome e/ou tipo. */
    public List<Pokemon> findAll(String name, String type) {
        return pokemonRepository.search(name, type);
    }

    public Pokemon findById(int id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pokémon " + id + " não encontrado"));
    }

    public Pokemon create(PokemonRequest request) {
        if (request.id() == null) {
            throw new InvalidDataException("O ID (número da Pokédex) é obrigatório para cadastrar");
        }
        if (pokemonRepository.existsById(request.id())) {
            throw new ConflictException("Já existe um Pokémon com o ID " + request.id());
        }
        return pokemonRepository.save(toDocument(request.id(), request));
    }

    public Pokemon update(int id, PokemonRequest request) {
        if (request.id() != null && request.id() != id) {
            throw new InvalidDataException(
                    "O ID do corpo (" + request.id() + ") difere do ID da URL (" + id + "); o ID não pode ser alterado");
        }
        if (!pokemonRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pokémon " + id + " não encontrado");
        }
        return pokemonRepository.save(toDocument(id, request));
    }

    /** Exclui o Pokémon e o retira das listas dos treinadores. */
    public void delete(int id) {
        if (!pokemonRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pokémon " + id + " não encontrado");
        }
        pokemonRepository.deleteById(id);
        trainerService.removePokemonFromAllTrainers(id);
    }

    private Pokemon toDocument(int id, PokemonRequest request) {
        return new Pokemon(
                id,
                request.name().trim(),
                request.hp(),
                request.attack(),
                request.defense(),
                request.specialAttack(),
                request.specialDefense(),
                request.speed(),
                normalizeTypes(request.types()));
    }

    /** Confere se os tipos existem, sem repetição, e usa o nome oficial ("fire" → "Fire"). */
    private List<String> normalizeTypes(List<String> requested) {
        Map<String, String> officialNames = typeService.officialNamesIgnoringCase();
        List<String> types = new ArrayList<>();
        for (String name : requested) {
            String official = officialNames.get(name.trim());
            if (official == null) {
                throw new InvalidDataException("Tipo inexistente: " + name);
            }
            if (types.contains(official)) {
                throw new InvalidDataException("Tipo repetido: " + official);
            }
            types.add(official);
        }
        return types;
    }
}
