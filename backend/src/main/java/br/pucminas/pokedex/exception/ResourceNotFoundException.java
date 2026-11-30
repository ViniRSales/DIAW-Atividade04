package br.pucminas.pokedex.exception;

/** Recurso inexistente (ex.: Pokémon com o ID informado). Vira HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
