package br.pucminas.pokedex.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.seed.PokedexSqlImporter.PokedexData;

/** Importa o Script_Pokedex.sql real (o mesmo empacotado no classpath). */
class PokedexSqlImporterTest {

    private static PokedexData data;

    @BeforeAll
    static void importaScriptReal() throws IOException {
        try (InputStream in = PokedexSqlImporterTest.class.getResourceAsStream("/data/Script_Pokedex.sql")) {
            assertNotNull(in, "Script_Pokedex.sql deveria estar no classpath em data/");
            data = PokedexSqlImporter.importFrom(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void importaTodasAsTabelas() {
        assertEquals(18, data.types().size());
        assertEquals(151, data.pokemons().size());
        assertEquals(12, data.trainers().size());
    }

    @Test
    void montaDocumentoDoPikachuComoNoEnunciado() {
        Pokemon pikachu = pokemon(25);

        assertEquals("Pikachu", pikachu.getName());
        assertEquals(35, pikachu.getHp());
        assertEquals(55, pikachu.getAttack());
        assertEquals(30, pikachu.getDefense());
        assertEquals(50, pikachu.getSpecialAttack());
        assertEquals(40, pikachu.getSpecialDefense());
        assertEquals(90, pikachu.getSpeed());
        assertEquals(List.of("Electric"), pikachu.getTypes());
    }

    @Test
    void mantemOrdemDosTiposDoScript() {
        assertEquals(List.of("Grass", "Poison"), pokemon(1).getTypes());
        assertEquals(List.of("Bug", "Flying"), pokemon(12).getTypes());
    }

    @Test
    void tratamCasosEspeciaisDoScript() {
        assertEquals("Farfetch'd", pokemon(83).getName());
        assertEquals("Mr. Mime", pokemon(122).getName());
        // Mew não tem linha em Rel_Pokemon_Type.
        assertTrue(pokemon(151).getTypes().isEmpty());
    }

    @Test
    void relacionaTreinadoresAosPokemonMantendoRepeticoes() {
        Trainer ash = trainer(1);
        assertEquals("Ash", ash.getName());
        assertEquals(9, ash.getBadges());
        assertEquals(List.of(25, 3, 6, 9, 131, 143), ash.getPokemonIds());

        assertEquals(List.of(48, 48, 48, 49), trainer(6).getPokemonIds()); // Koga
        assertEquals(List.of(130, 148, 149, 142, 149), trainer(12).getPokemonIds()); // Lance
        assertEquals(0, trainer(11).getBadges()); // Team Rocket
    }

    private static Pokemon pokemon(int id) {
        return data.pokemons().stream()
                .collect(Collectors.toMap(Pokemon::getId, Function.identity()))
                .get(id);
    }

    private static Trainer trainer(int id) {
        return data.trainers().stream()
                .collect(Collectors.toMap(Trainer::getId, Function.identity()))
                .get(id);
    }
}
