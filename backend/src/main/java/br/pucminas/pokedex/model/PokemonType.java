package br.pucminas.pokedex.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento da coleção {@code types}, vindo da tabela {@code Types} do script.
 *
 * <p>Serve como catálogo de tipos válidos (usado no filtro e no formulário do
 * frontend). Chama-se {@code PokemonType} para não confundir com
 * {@link java.lang.reflect.Type}.
 */
@Document(collection = "types")
public class PokemonType {

    @Id
    private Integer id;

    private String name;

    public PokemonType() {
    }

    public PokemonType(Integer id, String name) {
        this.id = id;
        this.name = name;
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
}
