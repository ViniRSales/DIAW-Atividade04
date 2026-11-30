package br.pucminas.pokedex.exception;

/** Operação em conflito com os dados atuais (ex.: ID já cadastrado). Vira HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
