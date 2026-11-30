package br.pucminas.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.pokedex.model.PokemonType;

/** Acesso à coleção {@code types}. */
public interface PokemonTypeRepository extends MongoRepository<PokemonType, Integer> {
}
