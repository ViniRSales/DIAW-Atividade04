package br.pucminas.pokedex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API REST da Pokédex.
 *
 * <p>Arquitetura: React + Vite → Spring Boot (esta API) → MongoDB.
 */
@SpringBootApplication
public class PokedexApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PokedexApiApplication.class, args);
    }
}
