package br.pucminas.pokedex.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.util.StringUtils;

import br.pucminas.pokedex.model.Pokemon;

/**
 * Implementação de {@link PokemonRepositoryCustom} com {@link MongoTemplate}.
 * O Spring Data a encontra pelo sufixo {@code Impl} e a combina ao repositório.
 *
 * <p>Os filtros só entram na consulta quando informados, gerando por exemplo:
 *
 * <pre>
 * { "name": { $regex: "pika", $options: "i" }, "types": { $regex: "^electric$", $options: "i" } }
 * </pre>
 */
public class PokemonRepositoryCustomImpl implements PokemonRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    public PokemonRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<Pokemon> search(String name, String type) {
        Query query = new Query().with(Sort.by(Sort.Direction.ASC, "id"));

        if (StringUtils.hasText(name)) {
            query.addCriteria(Criteria.where("name").regex(literal(name.trim()), "i"));
        }
        if (StringUtils.hasText(type)) {
            // Em um campo de lista, o MongoDB aplica o filtro a cada elemento.
            query.addCriteria(Criteria.where("types").regex("^" + literal(type.trim()) + "$", "i"));
        }
        return mongoTemplate.find(query, Pokemon.class);
    }

    /** Escapa caracteres especiais para o texto ser buscado literalmente (ex.: "Mr. Mime"). */
    private static String literal(String text) {
        return text.replaceAll("[\\\\^$.|?*+()\\[\\]{}]", "\\\\$0");
    }
}
