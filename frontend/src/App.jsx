import { useEffect, useLayoutEffect, useRef, useState } from 'react';
import Header from './components/Header';
import SearchBar from './components/SearchBar';
import TypeFilter from './components/TypeFilter';
import PokemonList from './components/PokemonList';
import PokemonDetails from './components/PokemonDetails';
import PokemonForm from './components/PokemonForm';
import TrainerList from './components/TrainerList';
import Controls from './components/Controls';
import { formatPokedexNumber, getStatTotal } from './utils/pokemonHelpers';
import {
  fetchPokedex,
  createPokemon,
  updatePokemon,
  deletePokemon,
} from './services/pokemonApi';

function App() {
  // Dados vindos da API (Spring Boot + MongoDB). Começam vazios e são
  // carregados no primeiro render.
  const [allPokemon, setAllPokemon] = useState([]);
  const [allTrainers, setAllTrainers] = useState([]);
  const [allTypes, setAllTypes] = useState([]);

  // Estado da carga: 'loading' | 'ready' | 'error'.
  const [status, setStatus] = useState('loading');
  const [loadError, setLoadError] = useState(null);

  // Índice nome do tipo -> id, usado pelo adaptador do serviço nas operações
  // de CRUD (para montar os tipos no formato dos componentes).
  const [typesByName, setTypesByName] = useState({});

  // Carrega Pokémon, tipos e treinadores da API.
  async function loadData() {
    setStatus('loading');
    setLoadError(null);
    try {
      const { pokemon, trainers, types } = await fetchPokedex();
      setAllPokemon(pokemon);
      setAllTrainers(trainers);
      setAllTypes(types);
      const byName = {};
      types.forEach((type) => {
        byName[type.name] = type.id;
      });
      setTypesByName(byName);
      setStatus('ready');
    } catch (err) {
      setLoadError(err.message || 'Falha ao carregar os dados.');
      setStatus('error');
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  // Índice id -> Pokémon, usado para resolver os Pokémon dos treinadores e a
  // árvore evolutiva.
  const pokemonById = {};
  allPokemon.forEach((pokemon) => {
    pokemonById[pokemon.id] = pokemon;
  });

  // Tipos disponíveis para o filtro: apenas os que realmente aparecem nos
  // Pokémon, ordenados alfabeticamente (ignora "Typeless").
  const usedTypeNames = new Set();
  allPokemon.forEach((pokemon) =>
    pokemon.types.forEach((type) => usedTypeNames.add(type.name)),
  );
  const availableTypes = allTypes
    .filter((type) => usedTypeNames.has(type.name))
    .sort((a, b) => a.name.localeCompare(b.name));

  // Catálogo completo de tipos (sem "Typeless"), usado no formulário.
  const formTypes = allTypes
    .filter((type) => type.name !== 'Typeless')
    .sort((a, b) => a.name.localeCompare(b.name));

  // Seção ativa: 'pokedex' ou 'trainers'.
  const [view, setView] = useState('pokedex');

  // Tema claro/escuro.
  const [theme, setTheme] = useState('light');

  // Favoritos (lista de IDs).
  const [favorites, setFavorites] = useState([]);

  // Texto digitado no campo de pesquisa.
  const [search, setSearch] = useState('');

  // Tipo selecionado no filtro ('all' = todos).
  const [selectedType, setSelectedType] = useState('all');

  // ID do Pokémon selecionado para os detalhes (null = fechado). Guardamos o
  // ID, e não o objeto, para que ele continue sincronizado após editar.
  const [selectedId, setSelectedId] = useState(null);
  const selectedPokemon =
    selectedId != null ? (pokemonById[selectedId] ?? null) : null;

  // Formulário (modal): null = fechado; { pokemon: null } = cadastro;
  // { pokemon } = edição.
  const [form, setForm] = useState(null);

  // Ordenação: critério, direção e flag "apenas favoritos".
  const [sortBy, setSortBy] = useState('id');
  const [sortDir, setSortDir] = useState('asc');
  const [onlyFavorites, setOnlyFavorites] = useState(false);

  // Lista derivada: aplica pesquisa (nome/ID), filtro por tipo e favoritos.
  const term = search.trim().toLowerCase();
  const filteredPokemon = allPokemon.filter((pokemon) => {
    // Filtro "apenas favoritos"
    if (onlyFavorites && !favorites.includes(pokemon.id)) return false;

    // Filtro por tipo
    const matchesType =
      selectedType === 'all' ||
      pokemon.types.some((type) => type.name === selectedType);
    if (!matchesType) return false;

    // Pesquisa por nome ou ID
    if (!term) return true;
    const matchesName = pokemon.name.toLowerCase().includes(term);
    const matchesId =
      String(pokemon.id) === term ||
      String(pokemon.id).padStart(3, '0') === term.replace('#', '');
    return matchesName || matchesId;
  });

  // Ordena a lista filtrada conforme critério e direção escolhidos.
  const sortedPokemon = [...filteredPokemon].sort((a, b) => {
    let comparison;
    if (sortBy === 'name') {
      comparison = a.name.localeCompare(b.name);
    } else if (sortBy === 'id') {
      comparison = a.id - b.id;
    } else if (sortBy === 'total') {
      comparison = getStatTotal(a.stats) - getStatTotal(b.stats);
    } else {
      comparison = a.stats[sortBy] - b.stats[sortBy];
    }
    return sortDir === 'asc' ? comparison : -comparison;
  });

  // Abre um Pokémon aleatório (respeitando os filtros atuais, se houver).
  function handleRandom() {
    const pool = sortedPokemon.length > 0 ? sortedPokemon : allPokemon;
    if (pool.length === 0) return;
    const randomPokemon = pool[Math.floor(Math.random() * pool.length)];
    handleSelectPokemon(randomPokemon);
  }

  // Aplica o tema ao elemento raiz do documento.
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
  }, [theme]);

  function toggleTheme() {
    setTheme((prev) => (prev === 'light' ? 'dark' : 'light'));
  }

  function toggleFavorite(id) {
    setFavorites((prev) =>
      prev.includes(id) ? prev.filter((favId) => favId !== id) : [...prev, id],
    );
  }

  // Posição de rolagem da lista, guardada ao abrir um Pokémon para ser
  // restaurada quando o usuário voltar.
  const savedScroll = useRef(null);

  function handleSelectPokemon(pokemon) {
    // Só guarda quando se vem da lista/treinadores; navegar entre evoluções
    // (já dentro dos detalhes) não sobrescreve a posição original.
    if (selectedId == null) savedScroll.current = window.scrollY;
    setSelectedId(pokemon.id);
  }

  // Botão Voltar: fecha os detalhes e restaura a rolagem.
  function handleBack() {
    setSelectedId(null);
  }

  // Vizinhos do Pokémon aberto, conforme a ordem/filtro atuais da lista.
  const currentIndex = selectedPokemon
    ? sortedPokemon.findIndex((p) => p.id === selectedPokemon.id)
    : -1;
  const prevPokemon = currentIndex > 0 ? sortedPokemon[currentIndex - 1] : null;
  const nextPokemon =
    currentIndex >= 0 && currentIndex < sortedPokemon.length - 1
      ? sortedPokemon[currentIndex + 1]
      : null;

  // Navega para outro Pokémon sem alterar a posição de rolagem guardada.
  function handleNavigatePokemon(pokemon) {
    if (pokemon) setSelectedId(pokemon.id);
  }

  // Trocar de seção pelo cabeçalho fecha a aba de detalhes, sem restaurar
  // a rolagem (é outra tela).
  function handleChangeView(nextView) {
    savedScroll.current = null;
    setSelectedId(null);
    setView(nextView);
  }

  // Após voltar para a lista, devolve a página à posição anterior.
  useLayoutEffect(() => {
    if (selectedId == null && savedScroll.current !== null) {
      window.scrollTo({ top: savedScroll.current });
      savedScroll.current = null;
    }
  }, [selectedId]);

  // Treinadores que possuem o Pokémon atualmente selecionado.
  const trainersOfSelected = selectedPokemon
    ? allTrainers.filter((trainer) =>
        trainer.pokemonIds.includes(selectedPokemon.id),
      )
    : [];

  // ---- CRUD ----

  // Abre o formulário em modo cadastro.
  function handleNewPokemon() {
    setForm({ pokemon: null });
  }

  // Abre o formulário em modo edição.
  function handleEditPokemon(pokemon) {
    setForm({ pokemon });
  }

  // Salva (cadastro ou edição). Lança o erro para o formulário exibir a
  // validação do backend. Em caso de sucesso, recarrega a lista e fecha.
  async function handleSubmitForm(data) {
    if (form?.pokemon) {
      await updatePokemon(form.pokemon.id, data, typesByName);
    } else {
      await createPokemon(data, typesByName);
    }
    await loadData();
    setSelectedId(data.id); // abre/atualiza nos detalhes
    setForm(null);
  }

  // Exclui com confirmação e recarrega a lista.
  async function handleDeletePokemon(pokemon) {
    const ok = window.confirm(
      `Excluir ${pokemon.name} (${formatPokedexNumber(pokemon.id)})? Esta ação não pode ser desfeita.`,
    );
    if (!ok) return;
    try {
      await deletePokemon(pokemon.id);
      setSelectedId(null);
      await loadData();
    } catch (err) {
      window.alert(err.message || 'Não foi possível excluir o Pokémon.');
    }
  }

  // ---- Telas de carregamento e erro ----
  if (status !== 'ready') {
    return (
      <div className="flex min-h-screen flex-col">
        <Header
          activeView="pokedex"
          onChangeView={() => {}}
          detailsLabel={null}
          theme={theme}
          onToggleTheme={toggleTheme}
        />
        <main className="mx-auto flex w-full max-w-[1200px] flex-1 items-center justify-center px-5 py-20">
          {status === 'loading' ? (
            <div className="text-center text-muted">
              <img
                src="/pokeball.svg"
                alt=""
                className="mx-auto mb-4 size-[72px] animate-spin-in opacity-70"
              />
              <p className="text-[1.1rem] font-bold text-fg">
                Carregando a Pokédex…
              </p>
              <p className="text-[0.9rem]">Buscando os dados na API.</p>
            </div>
          ) : (
            <div className="max-w-[460px] text-center">
              <img
                src="/pokeball.svg"
                alt=""
                className="mx-auto mb-4 size-[72px] animate-wobble opacity-40"
              />
              <h2 className="mb-2 text-[1.3rem] font-bold text-fg">
                Não foi possível carregar os dados
              </h2>
              <p className="mb-5 text-[0.95rem] text-muted">{loadError}</p>
              <button
                className="rounded-full border-transparent bg-linear-135 from-accent to-accent-2 px-5 py-2.5 text-[0.9rem] font-bold text-white transition hover:-translate-y-0.5"
                onClick={loadData}
              >
                Tentar novamente
              </button>
            </div>
          )}
        </main>
      </div>
    );
  }

  return (
    <div className="flex min-h-screen flex-col">
      <Header
        activeView={selectedPokemon ? 'details' : view}
        onChangeView={handleChangeView}
        detailsLabel={
          selectedPokemon
            ? `${formatPokedexNumber(selectedPokemon.id)} ${selectedPokemon.name}`
            : null
        }
        theme={theme}
        onToggleTheme={toggleTheme}
      />

      <main className="mx-auto w-full max-w-[1200px] flex-1 px-5 pt-6 pb-12">
        {selectedPokemon ? (
          <PokemonDetails
            pokemon={selectedPokemon}
            pokemonById={pokemonById}
            trainers={trainersOfSelected}
            onBack={handleBack}
            onSelectPokemon={handleSelectPokemon}
            onPrev={
              prevPokemon ? () => handleNavigatePokemon(prevPokemon) : null
            }
            onNext={
              nextPokemon ? () => handleNavigatePokemon(nextPokemon) : null
            }
            prevPokemon={prevPokemon}
            nextPokemon={nextPokemon}
            isFavorite={favorites.includes(selectedPokemon.id)}
            onToggleFavorite={toggleFavorite}
            onEdit={handleEditPokemon}
            onDelete={handleDeletePokemon}
          />
        ) : view === 'pokedex' ? (
          <>
            <div className="mb-6 flex flex-col gap-3.5">
              <SearchBar
                value={search}
                onChange={setSearch}
                resultCount={filteredPokemon.length}
              />
              <TypeFilter
                types={availableTypes}
                selectedType={selectedType}
                onSelectType={setSelectedType}
              />
              <Controls
                sortBy={sortBy}
                onSortBy={setSortBy}
                sortDir={sortDir}
                onToggleDir={() =>
                  setSortDir((prev) => (prev === 'asc' ? 'desc' : 'asc'))
                }
                onlyFavorites={onlyFavorites}
                onToggleFavorites={() => setOnlyFavorites((prev) => !prev)}
                favoritesCount={favorites.length}
                onRandom={handleRandom}
                onNewPokemon={handleNewPokemon}
              />
            </div>

            <PokemonList
              pokemonList={sortedPokemon}
              onSelect={handleSelectPokemon}
              favorites={favorites}
              onToggleFavorite={toggleFavorite}
            />
          </>
        ) : (
          <TrainerList
            trainers={allTrainers}
            pokemonById={pokemonById}
            onSelectPokemon={handleSelectPokemon}
          />
        )}
      </main>

      {form && (
        <PokemonForm
          pokemon={form.pokemon}
          availableTypes={formTypes}
          onSubmit={handleSubmitForm}
          onClose={() => setForm(null)}
        />
      )}

      <footer className="border-t border-line p-5 text-center text-[0.82rem] text-muted">
        <p>
          Dados: API{' '}
          <code className="rounded-md bg-surface-2 px-1.5 py-0.5 text-[0.78rem]">
            Spring Boot + MongoDB
          </code>{' '}
          · Imagens:{' '}
          <a href="https://pokeapi.co/" target="_blank" rel="noreferrer">
            PokéAPI
          </a>
        </p>
      </footer>
    </div>
  );
}

export default App;
