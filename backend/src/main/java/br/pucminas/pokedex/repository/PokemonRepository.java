package br.pucminas.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.pokedex.model.Pokemon;

/**
 * Acesso à coleção {@code pokemons}. O ID é o número da Pokédex.
 *
 * <p>O CRUD vem do {@link MongoRepository}; a busca com filtros vem de
 * {@link PokemonRepositoryCustom}.
 */
public interface PokemonRepository extends MongoRepository<Pokemon, Integer>, PokemonRepositoryCustom {
}
