package br.pucminas.pokedex.seed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;

/**
 * Converte as tabelas do {@code Script_Pokedex.sql} no modelo de documentos do
 * MongoDB.
 *
 * <pre>
 * Pokemon + Rel_Pokemon_Type + Types  →  pokemons  (tipos embutidos pelo nome)
 * Types                               →  types
 * Trainers + Rel_Trainer_Pokemon      →  trainers  (pokemonIds por referência)
 * </pre>
 */
public final class PokedexSqlImporter {

    /** Resultado da importação, pronto para ser salvo nas coleções. */
    public record PokedexData(List<PokemonType> types, List<Pokemon> pokemons, List<Trainer> trainers) {
    }

    private PokedexSqlImporter() {
    }

    public static PokedexData importFrom(String sqlScript) {
        Map<String, List<Map<String, Object>>> tables = SqlScriptParser.parseInserts(sqlScript);

        // Types: ID_Type → nome
        List<PokemonType> types = new ArrayList<>();
        Map<Integer, String> typeNameById = new HashMap<>();
        for (Map<String, Object> row : table(tables, "Types")) {
            PokemonType type = new PokemonType(intValue(row, "ID_Type"), stringValue(row, "Type"));
            types.add(type);
            typeNameById.put(type.getId(), type.getName());
        }

        // Rel_Pokemon_Type: ID_Pokemon → nomes dos tipos (na ordem do script)
        Map<Integer, List<String>> typeNamesByPokemon = new HashMap<>();
        for (Map<String, Object> row : table(tables, "Rel_Pokemon_Type")) {
            int pokemonId = intValue(row, "ID_Pokemon");
            int typeId = intValue(row, "ID_Type");
            String typeName = typeNameById.get(typeId);
            if (typeName == null) {
                throw new IllegalArgumentException(
                        "Rel_Pokemon_Type referencia tipo inexistente: " + typeId + " (Pokémon " + pokemonId + ")");
            }
            typeNamesByPokemon.computeIfAbsent(pokemonId, id -> new ArrayList<>()).add(typeName);
        }

        // Pokemon (+ tipos). Pokémon sem tipo no script (ex.: Mew) fica com lista vazia.
        List<Pokemon> pokemons = new ArrayList<>();
        for (Map<String, Object> row : table(tables, "Pokemon")) {
            int id = intValue(row, "ID_Pokemon");
            pokemons.add(new Pokemon(
                    id,
                    stringValue(row, "Pokemon"),
                    intValue(row, "HP"),
                    intValue(row, "Attack"),
                    intValue(row, "Defense"),
                    intValue(row, "Special_Attack"),
                    intValue(row, "Special_Defense"),
                    intValue(row, "Speed"),
                    typeNamesByPokemon.getOrDefault(id, new ArrayList<>())));
        }

        // Rel_Trainer_Pokemon: ID_Trainer → IDs dos Pokémon (mantém repetições)
        Map<Integer, List<Integer>> pokemonIdsByTrainer = new LinkedHashMap<>();
        for (Map<String, Object> row : table(tables, "Rel_Trainer_Pokemon")) {
            pokemonIdsByTrainer
                    .computeIfAbsent(intValue(row, "ID_Trainer"), id -> new ArrayList<>())
                    .add(intValue(row, "ID_Pokemon"));
        }

        // Trainers (+ Pokémon)
        List<Trainer> trainers = new ArrayList<>();
        for (Map<String, Object> row : table(tables, "Trainers")) {
            int id = intValue(row, "ID_Trainer");
            trainers.add(new Trainer(
                    id,
                    stringValue(row, "Trainer"),
                    intValue(row, "Badges"),
                    pokemonIdsByTrainer.getOrDefault(id, new ArrayList<>())));
        }

        return new PokedexData(types, pokemons, trainers);
    }

    private static List<Map<String, Object>> table(Map<String, List<Map<String, Object>>> tables, String name) {
        List<Map<String, Object>> rows = tables.get(name);
        if (rows == null) {
            throw new IllegalArgumentException("Script SQL sem INSERT na tabela " + name);
        }
        return rows;
    }

    private static int intValue(Map<String, Object> row, String column) {
        if (row.get(column) instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Coluna " + column + " ausente ou não numérica em " + row);
    }

    private static String stringValue(Map<String, Object> row, String column) {
        if (row.get(column) instanceof String text) {
            return text;
        }
        throw new IllegalArgumentException("Coluna " + column + " ausente ou não textual em " + row);
    }
}
