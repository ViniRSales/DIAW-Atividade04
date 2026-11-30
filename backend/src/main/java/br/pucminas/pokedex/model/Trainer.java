package br.pucminas.pokedex.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento da coleção {@code trainers}.
 *
 * <p>Junta as tabelas {@code Trainers} e {@code Rel_Trainer_Pokemon}. A relação
 * com os Pokémon é guardada por referência ({@code pokemonIds}), e não embutida,
 * porque o mesmo Pokémon pertence a vários treinadores e pode ser editado pela
 * API: embutir copiaria os dados e eles ficariam desatualizados.
 *
 * <p>A lista mantém repetições do script (ex.: Koga tem três Venonat).
 */
@Document(collection = "trainers")
public class Trainer {

    @Id
    private Integer id;

    private String name;

    /** Quantidade de insígnias (coluna {@code Badges}). */
    private Integer badges;

    private List<Integer> pokemonIds = new ArrayList<>();

    public Trainer() {
    }

    public Trainer(Integer id, String name, Integer badges, List<Integer> pokemonIds) {
        this.id = id;
        this.name = name;
        this.badges = badges;
        this.pokemonIds = pokemonIds;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getBadges() {
        return badges;
    }

    public void setBadges(Integer badges) {
        this.badges = badges;
    }

    public List<Integer> getPokemonIds() {
        return pokemonIds;
    }

    public void setPokemonIds(List<Integer> pokemonIds) {
        this.pokemonIds = pokemonIds;
    }
}
