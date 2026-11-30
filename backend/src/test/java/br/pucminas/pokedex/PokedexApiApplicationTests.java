package br.pucminas.pokedex;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// A carga inicial fica desligada para o teste não depender de um MongoDB
// rodando nem alterar o banco de desenvolvimento.
@SpringBootTest(properties = "pokedex.seed.enabled=false")
class PokedexApiApplicationTests {

    @Test
    void contextLoads() {
        // Garante que o contexto do Spring sobe com a configuração atual.
    }
}
