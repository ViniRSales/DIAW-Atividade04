package br.pucminas.pokedex.seed;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.PokemonTypeRepository;
import br.pucminas.pokedex.repository.TrainerRepository;
import br.pucminas.pokedex.seed.PokedexSqlImporter.PokedexData;

/**
 * Popula o MongoDB a partir do {@code Script_Pokedex.sql} ao iniciar a aplicação.
 *
 * <p>Cada coleção só é populada se estiver <strong>vazia</strong>; assim, os
 * cadastros, edições e exclusões feitos pela API não são sobrescritos a cada
 * reinício. Para recarregar os dados originais, basta apagar a coleção (ou o
 * banco) e reiniciar.
 *
 * <p>Pode ser desligado com {@code pokedex.seed.enabled=false}.
 */
@Component
@ConditionalOnProperty(name = "pokedex.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;
    private final Resource sqlScript;

    public DataSeeder(PokemonRepository pokemonRepository, PokemonTypeRepository typeRepository,
            TrainerRepository trainerRepository, @Value("${pokedex.seed.script}") Resource sqlScript) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
        this.sqlScript = sqlScript;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        boolean typesEmpty = typeRepository.count() == 0;
        boolean pokemonsEmpty = pokemonRepository.count() == 0;
        boolean trainersEmpty = trainerRepository.count() == 0;

        if (!typesEmpty && !pokemonsEmpty && !trainersEmpty) {
            log.info("MongoDB já populado; carga do Script_Pokedex.sql ignorada.");
            return;
        }

        PokedexData data = PokedexSqlImporter.importFrom(readScript());

        if (typesEmpty) {
            typeRepository.saveAll(data.types());
            log.info("Coleção 'types' populada com {} documentos.", data.types().size());
        }
        if (pokemonsEmpty) {
            pokemonRepository.saveAll(data.pokemons());
            log.info("Coleção 'pokemons' populada com {} documentos.", data.pokemons().size());
        }
        if (trainersEmpty) {
            trainerRepository.saveAll(data.trainers());
            log.info("Coleção 'trainers' populada com {} documentos.", data.trainers().size());
        }
    }

    private String readScript() throws IOException {
        try (InputStream in = sqlScript.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
