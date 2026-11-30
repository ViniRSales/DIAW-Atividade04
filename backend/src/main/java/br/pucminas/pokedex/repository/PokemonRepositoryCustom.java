package br.pucminas.pokedex.repository;

import java.util.List;

import br.pucminas.pokedex.model.Pokemon;

/** Consultas do {@link PokemonRepository} que não dá para expressar só pelo nome do método. */
public interface PokemonRepositoryCustom {

    /**
     * Busca Pokémon com filtros opcionais, ordenados pelo número da Pokédex.
     *
     * @param name trecho do nome, sem diferenciar maiúsculas (null/vazio = qualquer)
     * @param type nome exato de um dos tipos, sem diferenciar maiúsculas (null/vazio = qualquer)
     */
    List<Pokemon> search(String name, String type);
}
