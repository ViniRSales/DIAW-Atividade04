package br.pucminas.pokedex.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class SqlScriptParserTest {

    @Test
    void leInsertComVariasLinhasEIgnoraOutrosComandos() {
        String sql = """
                CREATE TABLE T (`id` int, `nome` varchar(10));
                INSERT INTO T
                    (`id`, `nome`)
                VALUES
                    (1, 'Pikachu'),
                    (2, 'Mr. Mime')
                ;
                SELECT * FROM T;
                """;

        Map<String, List<Map<String, Object>>> tables = SqlScriptParser.parseInserts(sql);

        assertEquals(1, tables.size());
        List<Map<String, Object>> rows = tables.get("T");
        assertEquals(2, rows.size());
        assertEquals(1, rows.get(0).get("id"));
        assertEquals("Pikachu", rows.get(0).get("nome"));
        assertEquals("Mr. Mime", rows.get(1).get("nome"));
    }

    @Test
    void tratamAspasEscapadasEPontoEVirgulaDentroDeString() {
        String sql = "INSERT INTO T (`id`, `nome`) VALUES (83, 'Farfetch''d'), (99, 'a;b');";

        List<Map<String, Object>> rows = SqlScriptParser.parseInserts(sql).get("T");

        assertEquals("Farfetch'd", rows.get(0).get("nome"));
        assertEquals("a;b", rows.get(1).get("nome"));
    }

    @Test
    void nomesDeTabelaEColunaNaoDiferenciamMaiusculas() {
        String sql = "insert into Pokemon (`ID_Pokemon`, `HP`) values (25, NULL);";

        Map<String, Object> row = SqlScriptParser.parseInserts(sql).get("pokemon").get(0);

        assertEquals(25, row.get("id_pokemon"));
        assertTrue(row.containsKey("hp"));
        assertNull(row.get("HP"));
    }

    @Test
    void falhaQuandoQuantidadeDeValoresNaoBateComColunas() {
        String sql = "INSERT INTO T (`a`, `b`) VALUES (1, 2, 3);";

        assertThrows(IllegalArgumentException.class, () -> SqlScriptParser.parseInserts(sql));
    }

    @Test
    void falhaComStringNaoFechada() {
        String sql = "INSERT INTO T (`a`) VALUES ('sem fim);";

        assertThrows(IllegalArgumentException.class, () -> SqlScriptParser.parseInserts(sql));
    }
}
