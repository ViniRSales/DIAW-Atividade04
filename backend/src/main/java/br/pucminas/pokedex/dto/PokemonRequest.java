package br.pucminas.pokedex.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Corpo das requisições {@code POST /api/pokemons} e {@code PUT /api/pokemons/{id}}.
 *
 * <p>Separado do documento {@link br.pucminas.pokedex.model.Pokemon} para que as
 * regras de entrada (validação) não fiquem misturadas ao modelo do banco.
 *
 * <ul>
 * <li>{@code id}: obrigatório no POST (é o número da Pokédex). No PUT o ID vem
 * da URL; se também vier no corpo, precisa ser igual.</li>
 * <li>Atributos: de 1 a 255, faixa dos atributos base dos jogos.</li>
 * <li>{@code types}: de 0 a 2 nomes de tipos existentes na coleção
 * {@code types} (o Mew não tem tipo no script original).</li>
 * </ul>
 */
public record PokemonRequest(

        @Positive(message = "O ID deve ser um número positivo")
        Integer id,

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 30, message = "O nome deve ter no máximo {max} caracteres")
        String name,

        @NotNull(message = STAT_REQUIRED)
        @Min(value = 1, message = STAT_RANGE) @Max(value = 255, message = STAT_RANGE)
        Integer hp,

        @NotNull(message = STAT_REQUIRED)
        @Min(value = 1, message = STAT_RANGE) @Max(value = 255, message = STAT_RANGE)
        Integer attack,

        @NotNull(message = STAT_REQUIRED)
        @Min(value = 1, message = STAT_RANGE) @Max(value = 255, message = STAT_RANGE)
        Integer defense,

        @NotNull(message = STAT_REQUIRED)
        @Min(value = 1, message = STAT_RANGE) @Max(value = 255, message = STAT_RANGE)
        Integer specialAttack,

        @NotNull(message = STAT_REQUIRED)
        @Min(value = 1, message = STAT_RANGE) @Max(value = 255, message = STAT_RANGE)
        Integer specialDefense,

        @NotNull(message = STAT_REQUIRED)
        @Min(value = 1, message = STAT_RANGE) @Max(value = 255, message = STAT_RANGE)
        Integer speed,

        @NotNull(message = "A lista de tipos é obrigatória (use [] para nenhum)")
        @Size(max = 2, message = "Um Pokémon tem no máximo {max} tipos")
        List<@NotBlank(message = "O nome do tipo não pode ser vazio") String> types) {

    static final String STAT_REQUIRED = "O atributo é obrigatório";
    static final String STAT_RANGE = "O atributo deve estar entre 1 e 255";
}
