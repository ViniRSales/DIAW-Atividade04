package br.pucminas.pokedex.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.pucminas.pokedex.exception.ResourceNotFoundException;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.TrainerRepository;

/** Regras dos treinadores e da relação treinador ↔ Pokémon. */
@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;

    public TrainerService(TrainerRepository trainerRepository) {
        this.trainerRepository = trainerRepository;
    }

    public List<Trainer> findAll() {
        return trainerRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Trainer findById(int id) {
        return trainerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Treinador " + id + " não encontrado"));
    }

    /**
     * Remove o Pokémon (todas as ocorrências) da lista de cada treinador.
     * Chamado ao excluir um Pokémon, para não deixar referências quebradas.
     */
    public void removePokemonFromAllTrainers(int pokemonId) {
        List<Trainer> owners = trainerRepository.findByPokemonId(pokemonId);
        owners.forEach(trainer -> trainer.getPokemonIds().removeIf(id -> id == pokemonId));
        trainerRepository.saveAll(owners);
    }
}
