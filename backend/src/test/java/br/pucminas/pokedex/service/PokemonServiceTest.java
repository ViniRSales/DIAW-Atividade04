package br.pucminas.pokedex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.pucminas.pokedex.dto.PokemonRequest;
import br.pucminas.pokedex.exception.ConflictException;
import br.pucminas.pokedex.exception.InvalidDataException;
import br.pucminas.pokedex.exception.ResourceNotFoundException;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.repository.PokemonRepository;

/** Testa as regras de negócio com o banco simulado (Mockito). */
@ExtendWith(MockitoExtension.class)
class PokemonServiceTest {

    @Mock
    private PokemonRepository pokemonRepository;

    @Mock
    private PokemonTypeService typeService;

    @Mock
    private TrainerService trainerService;

    @InjectMocks
    private PokemonService service;

    @BeforeEach
    void tiposCadastrados() {
        Map<String, String> names = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        List.of("Normal", "Fire", "Water", "Electric", "Psychic").forEach(name -> names.put(name, name));
        lenient().when(typeService.officialNamesIgnoringCase()).thenReturn(names);
        lenient().when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(call -> call.getArgument(0));
    }

    private static PokemonRequest request(Integer id, String name, List<String> types) {
        return new PokemonRequest(id, name, 35, 55, 40, 50, 50, 90, types);
    }

    @Test
    void cadastraPadronizandoNomeETipos() {
        when(pokemonRepository.existsById(200)).thenReturn(false);

        Pokemon created = service.create(request(200, "  Pikachu Novo ", List.of("electric", "PSYCHIC")));

        assertEquals(200, created.getId());
        assertEquals("Pikachu Novo", created.getName());
        assertEquals(List.of("Electric", "Psychic"), created.getTypes());
        assertEquals(90, created.getSpeed());
    }

    @Test
    void cadastroSemIdEhInvalido() {
        assertThrows(InvalidDataException.class, () -> service.create(request(null, "Sem ID", List.of())));
        verify(pokemonRepository, never()).save(any());
    }

    @Test
    void cadastroComIdExistenteGeraConflito() {
        when(pokemonRepository.existsById(25)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request(25, "Pikachu", List.of("Electric"))));
        verify(pokemonRepository, never()).save(any());
    }

    @Test
    void rejeitaTipoInexistenteOuRepetido() {
        when(pokemonRepository.existsById(200)).thenReturn(false);

        InvalidDataException unknown = assertThrows(InvalidDataException.class,
                () -> service.create(request(200, "X", List.of("Fogo"))));
        assertEquals("Tipo inexistente: Fogo", unknown.getMessage());

        InvalidDataException repeated = assertThrows(InvalidDataException.class,
                () -> service.create(request(200, "X", List.of("Fire", "fire"))));
        assertEquals("Tipo repetido: Fire", repeated.getMessage());
    }

    @Test
    void aceitaPokemonSemTipoComoOMew() {
        when(pokemonRepository.existsById(151)).thenReturn(false);

        assertEquals(List.of(), service.create(request(151, "Mew", List.of())).getTypes());
    }

    @Test
    void atualizaUsandoOIdDaUrl() {
        when(pokemonRepository.existsById(25)).thenReturn(true);

        Pokemon updated = service.update(25, request(null, "Pikachu", List.of("Electric")));

        assertEquals(25, updated.getId());
    }

    @Test
    void naoPermiteAlterarOId() {
        assertThrows(InvalidDataException.class,
                () -> service.update(25, request(26, "Raichu", List.of("Electric"))));
        verify(pokemonRepository, never()).save(any());
    }

    @Test
    void atualizarInexistenteRetornaNaoEncontrado() {
        when(pokemonRepository.existsById(999)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> service.update(999, request(null, "X", List.of())));
    }

    @Test
    void excluiERetiraDosTreinadores() {
        when(pokemonRepository.existsById(25)).thenReturn(true);

        service.delete(25);

        InOrder order = inOrder(pokemonRepository, trainerService);
        order.verify(pokemonRepository).deleteById(25);
        order.verify(trainerService).removePokemonFromAllTrainers(25);
    }

    @Test
    void excluirInexistenteRetornaNaoEncontrado() {
        when(pokemonRepository.existsById(999)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.delete(999));
        verify(pokemonRepository, never()).deleteById(any());
        verify(trainerService, never()).removePokemonFromAllTrainers(999);
    }
}
