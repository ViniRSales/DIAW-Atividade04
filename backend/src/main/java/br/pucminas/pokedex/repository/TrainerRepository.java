package br.pucminas.pokedex.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import br.pucminas.pokedex.model.Trainer;

/** Acesso à coleção {@code trainers}. */
public interface TrainerRepository extends MongoRepository<Trainer, Integer> {

    /** Treinadores que têm o Pokémon informado ({@code pokemonIds} contém o ID). */
    @Query("{ 'pokemonIds': ?0 }")
    List<Trainer> findByPokemonId(Integer pokemonId);
}
