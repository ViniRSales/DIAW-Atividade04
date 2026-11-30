// Cliente da API REST do backend (Spring Boot).
//
// A URL base vem de VITE_API_URL. Em desenvolvimento ela fica vazia e as
// chamadas usam o caminho relativo "/api", que o proxy do Vite encaminha para
// http://localhost:8080 (veja vite.config.js). Em produção, defina VITE_API_URL
// com a URL pública do backend.
const BASE_URL = import.meta.env.VITE_API_URL ?? '';

// ---- Adaptador ----
//
// O backend devolve o documento "plano" do MongoDB:
//   { id, name, hp, attack, defense, specialAttack, specialDefense, speed,
//     types: ["Grass", "Poison"] }
//
// Os componentes da Atividade 03 esperam o formato antigo do JSON:
//   { id, name, stats: { hp, ... }, types: [{ id, name }] }
//
// Este adaptador converte um para o outro, para não ser preciso mexer nos
// componentes. Os tipos viram objetos { id, name } usando o catálogo vindo de
// GET /api/types; quando o tipo não está no catálogo, usamos o próprio nome
// como id (chave estável para o React).
function toComponentShape(doc, typesByName = {}) {
  return {
    id: doc.id,
    name: doc.name,
    stats: {
      hp: doc.hp,
      attack: doc.attack,
      defense: doc.defense,
      specialAttack: doc.specialAttack,
      specialDefense: doc.specialDefense,
      speed: doc.speed,
    },
    types: (doc.types ?? []).map((name) => ({
      id: typesByName[name] ?? name,
      name,
    })),
  };
}

// Converte o formulário (formato antigo) para o corpo esperado pela API.
function toApiShape(pokemon) {
  return {
    id: pokemon.id,
    name: pokemon.name,
    hp: pokemon.stats.hp,
    attack: pokemon.stats.attack,
    defense: pokemon.stats.defense,
    specialAttack: pokemon.stats.specialAttack,
    specialDefense: pokemon.stats.specialDefense,
    speed: pokemon.stats.speed,
    types: pokemon.types.map((type) =>
      typeof type === 'string' ? type : type.name,
    ),
  };
}

// Erro de API com a mensagem já pronta para exibição e o status HTTP.
export class ApiError extends Error {
  constructor(message, status, fieldErrors = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    // Mapa campo -> mensagem, quando a resposta de validação traz "errors".
    this.fieldErrors = fieldErrors;
  }
}

// Faz a requisição e trata erros de forma padronizada. O backend responde erros
// no formato Problem Details (RFC 9457): { title, detail, status, errors }.
async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      headers:
        options.body != null ? { 'Content-Type': 'application/json' } : {},
      ...options,
    });
  } catch {
    // Falha de rede: backend fora do ar, CORS, etc.
    throw new ApiError(
      'Não foi possível conectar à API. Verifique se o backend está em execução.',
      0,
    );
  }

  if (response.status === 204) return null;

  let data = null;
  const text = await response.text();
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }

  if (!response.ok) {
    const detail =
      data?.detail || data?.title || `Erro ${response.status} na requisição.`;
    throw new ApiError(detail, response.status, data?.errors ?? null);
  }

  return data;
}

// Busca os tipos (GET /api/types). Retorna [{ id, name }] e também um índice
// nome -> id, usado pelo adaptador dos Pokémon.
export async function fetchTypes() {
  const types = await request('/api/types');
  const byName = {};
  types.forEach((type) => {
    byName[type.name] = type.id;
  });
  return { types, byName };
}

// Lista todos os Pokémon (GET /api/pokemons), já no formato dos componentes.
export async function fetchPokemon(typesByName = {}) {
  const docs = await request('/api/pokemons');
  return docs.map((doc) => toComponentShape(doc, typesByName));
}

// Lista os treinadores (GET /api/trainers). O formato já é o mesmo do JSON.
export async function fetchTrainers() {
  return request('/api/trainers');
}

// Carrega tudo o que a tela inicial precisa, em paralelo.
export async function fetchPokedex() {
  const { types, byName } = await fetchTypes();
  const [pokemon, trainers] = await Promise.all([
    fetchPokemon(byName),
    fetchTrainers(),
  ]);
  return { types, pokemon, trainers };
}

// Cadastra um Pokémon (POST /api/pokemons). Recebe e devolve o formato dos
// componentes.
export async function createPokemon(pokemon, typesByName = {}) {
  const created = await request('/api/pokemons', {
    method: 'POST',
    body: JSON.stringify(toApiShape(pokemon)),
  });
  return toComponentShape(created, typesByName);
}

// Atualiza um Pokémon (PUT /api/pokemons/{id}).
export async function updatePokemon(id, pokemon, typesByName = {}) {
  const updated = await request(`/api/pokemons/${id}`, {
    method: 'PUT',
    body: JSON.stringify(toApiShape(pokemon)),
  });
  return toComponentShape(updated, typesByName);
}

// Remove um Pokémon (DELETE /api/pokemons/{id}).
export async function deletePokemon(id) {
  return request(`/api/pokemons/${id}`, { method: 'DELETE' });
}
