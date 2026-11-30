package br.pucminas.pokedex.seed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Leitor simples de scripts SQL que extrai os dados dos comandos {@code INSERT}.
 *
 * <p>Suporta o formato usado no {@code Script_Pokedex.sql}:
 *
 * <pre>
 * INSERT INTO Tabela (`col1`, `col2`) VALUES (1, 'texto'), (2, 'Farfetch''d');
 * </pre>
 *
 * <p>Outros comandos ({@code CREATE TABLE}, {@code SELECT}...) são ignorados.
 * Strings usam aspas simples, com {@code ''} representando uma aspa literal.
 * Números viram {@link Integer} (ou {@link Long}, se não couberem) e
 * {@code NULL} vira {@code null}.
 */
public final class SqlScriptParser {

    private static final Pattern INSERT_HEADER = Pattern.compile(
            "^\\s*INSERT\\s+INTO\\s+`?(\\w+)`?\\s*\\(([^)]*)\\)\\s*VALUES\\s*",
            Pattern.CASE_INSENSITIVE);

    private SqlScriptParser() {
    }

    /**
     * Lê todos os {@code INSERT} do script.
     *
     * @return mapa nome da tabela → linhas; cada linha é um mapa coluna → valor.
     *         Nomes de tabela e de coluna são comparados sem diferenciar
     *         maiúsculas de minúsculas.
     */
    public static Map<String, List<Map<String, Object>>> parseInserts(String script) {
        Map<String, List<Map<String, Object>>> tables = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (String statement : splitStatements(script)) {
            Matcher header = INSERT_HEADER.matcher(statement);
            if (!header.find()) {
                continue;
            }
            String table = header.group(1);
            List<String> columns = Arrays.stream(header.group(2).split(","))
                    .map(column -> column.replace("`", "").trim())
                    .toList();

            List<Map<String, Object>> rows = tables.computeIfAbsent(table, t -> new ArrayList<>());
            for (List<Object> values : parseTuples(statement.substring(header.end()))) {
                if (values.size() != columns.size()) {
                    throw new IllegalArgumentException(String.format(
                            "INSERT em %s: esperados %d valores, encontrados %d em %s",
                            table, columns.size(), values.size(), values));
                }
                Map<String, Object> row = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
                for (int i = 0; i < columns.size(); i++) {
                    row.put(columns.get(i), values.get(i));
                }
                rows.add(row);
            }
        }
        return tables;
    }

    /** Divide o script em comandos pelo {@code ;}, ignorando os que estão dentro de strings. */
    static List<String> splitStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);

            if (inString) {
                current.append(c);
                if (c == '\'') {
                    if (i + 1 < script.length() && script.charAt(i + 1) == '\'') {
                        current.append('\''); // '' = aspa escapada, continua na string
                        i++;
                    } else {
                        inString = false;
                    }
                }
            } else if (c == '\'') {
                inString = true;
                current.append(c);
            } else if (c == '-' && i + 1 < script.length() && script.charAt(i + 1) == '-') {
                // Comentário de linha: pula até o fim da linha.
                while (i < script.length() && script.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == ';') {
                addIfNotBlank(statements, current);
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (inString) {
            throw new IllegalArgumentException("Script SQL com string não fechada");
        }
        addIfNotBlank(statements, current);
        return statements;
    }

    private static void addIfNotBlank(List<String> statements, StringBuilder statement) {
        String text = statement.toString().trim();
        if (!text.isEmpty()) {
            statements.add(text);
        }
    }

    /** Lê a parte após {@code VALUES}: {@code (v1, v2), (v3, v4)}. */
    static List<List<Object>> parseTuples(String text) {
        List<List<Object>> tuples = new ArrayList<>();
        Cursor cursor = new Cursor(text);

        cursor.skipWhitespace();
        while (!cursor.atEnd()) {
            cursor.expect('(');
            List<Object> values = new ArrayList<>();
            while (true) {
                cursor.skipWhitespace();
                values.add(cursor.peek() == '\'' ? cursor.readString() : cursor.readBareValue());
                cursor.skipWhitespace();
                char separator = cursor.next();
                if (separator == ')') {
                    break;
                }
                if (separator != ',') {
                    throw cursor.error("esperado ',' ou ')'");
                }
            }
            tuples.add(values);

            cursor.skipWhitespace();
            if (!cursor.atEnd()) {
                cursor.expect(',');
                cursor.skipWhitespace();
            }
        }
        return tuples;
    }

    /** Converte um valor sem aspas: número, NULL ou texto cru. */
    private static Object toValue(String raw) {
        if (raw.equalsIgnoreCase("NULL")) {
            return null;
        }
        try {
            long number = Long.parseLong(raw);
            return (number >= Integer.MIN_VALUE && number <= Integer.MAX_VALUE) ? (Object) (int) number : number;
        } catch (NumberFormatException notInteger) {
            return raw;
        }
    }

    /** Posição de leitura dentro do trecho de valores. */
    private static final class Cursor {
        private final String text;
        private int pos;

        Cursor(String text) {
            this.text = text;
        }

        boolean atEnd() {
            return pos >= text.length();
        }

        char peek() {
            if (atEnd()) {
                throw error("fim inesperado");
            }
            return text.charAt(pos);
        }

        char next() {
            char c = peek();
            pos++;
            return c;
        }

        void expect(char expected) {
            if (next() != expected) {
                pos--;
                throw error("esperado '" + expected + "'");
            }
        }

        void skipWhitespace() {
            while (!atEnd() && Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }

        String readString() {
            expect('\'');
            StringBuilder value = new StringBuilder();
            while (true) {
                char c = next();
                if (c == '\'') {
                    if (!atEnd() && text.charAt(pos) == '\'') {
                        value.append('\'');
                        pos++;
                    } else {
                        return value.toString();
                    }
                } else {
                    value.append(c);
                }
            }
        }

        Object readBareValue() {
            int start = pos;
            while (!atEnd() && text.charAt(pos) != ',' && text.charAt(pos) != ')') {
                pos++;
            }
            String raw = text.substring(start, pos).trim();
            if (raw.isEmpty()) {
                throw error("valor vazio");
            }
            return toValue(raw);
        }

        IllegalArgumentException error(String message) {
            int end = Math.min(text.length(), pos + 30);
            return new IllegalArgumentException(
                    "Erro ao ler valores do INSERT (" + message + ") perto de: " + text.substring(pos, end));
        }
    }
}
