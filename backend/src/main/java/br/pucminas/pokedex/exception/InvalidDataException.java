package br.pucminas.pokedex.exception;

/**
 * Dados que passam na validação dos campos, mas violam uma regra de negócio
 * (ex.: tipo inexistente, ID ausente no cadastro). Vira HTTP 400.
 */
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }
}
