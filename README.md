# 🎮 Pokédex — Full Stack (React + Spring Boot + MongoDB)

Pokédex interativa desenvolvida para a disciplina de **Desenvolvimento e
Integração de Aplicações Web**.

Na **Atividade 03** a Pokédex era um frontend em **React + Vite** que lia os
dados de um arquivo `pokedex-data.json`. Na **Atividade 04** esse arquivo foi
substituído por uma **API REST** em **Spring Boot**, com os dados persistidos em
**MongoDB** e carregados a partir do `Script_Pokedex.sql`.

```text
Script_Pokedex.sql  →  MongoDB  →  Spring Boot REST API  →  React + Vite
```

A interface da Atividade 03 (listagem, pesquisa, filtro por tipo, detalhes,
atributos e treinadores) continua funcionando e ganhou **cadastro, edição e
exclusão** de Pokémon, com as alterações persistidas no banco pela API.

---

## 👥 Integrantes

- Lucas Gonçalves Sivolella
- Vinicius Ramos Sales

> Atividade desenvolvida em dupla utilizando a metodologia de **Pair Programming**.

---

## 🏗️ Arquitetura

```text
pokedex/
├── frontend/              # ⚛️ React + Vite (consome a API)
├── backend/               # ☕ Spring Boot + Spring Data MongoDB
├── scripts/               # 🛠️ run-backend.mjs (usado pelo npm run dev da raiz)
├── package.json           # ▶️ atalho: sobe backend e frontend juntos
├── Script_Pokedex.sql     # 🗄️ fonte dos dados (carga inicial)
└── README.md
```

- **Frontend** (`frontend/`): React + Vite. Busca os dados na API pelo serviço
  `src/services/pokemonApi.js`. Um **adaptador** converte o documento "plano"
  da API para o formato que os componentes já usavam, evitando reescrevê-los.
- **Backend** (`backend/`): Spring Boot em camadas
  **Model → Repository → Service → Controller**, com tratamento de erros
  centralizado (`@RestControllerAdvice`) e validação do corpo com `@Valid`.
- **Banco** (MongoDB): três coleções — `pokemons`, `types` e `trainers`.
- **Carga inicial**: na primeira execução, um `DataSeeder` lê o
  `Script_Pokedex.sql`, interpreta os `INSERT`, junta as tabelas de relação e
  popula as coleções **apenas se estiverem vazias**. O SQL é, de fato, a fonte
  dos dados.

---

## 🗄️ Modelagem dos dados (MongoDB)

O `Script_Pokedex.sql` é relacional (tabelas e tabelas de relação). No MongoDB
ele foi adaptado para documentos:

### Coleção `pokemons`

Junta `Pokemon`, `Rel_Pokemon_Type` e `Types`. Os atributos ficam no próprio
documento e os tipos são **embutidos pelo nome**, como no exemplo do enunciado:

```json
{
  "_id": 25,
  "name": "Pikachu",
  "hp": 35,
  "attack": 55,
  "defense": 40,
  "specialAttack": 50,
  "specialDefense": 50,
  "speed": 90,
  "types": ["Electric"]
}
```

O `_id` é o próprio número da Pokédex.

### Coleção `types`

Catálogo de tipos (tabela `Types`), usado no filtro e no formulário:

```json
{ "_id": 5, "name": "Electric" }
```

### Coleção `trainers`

Junta `Trainers` e `Rel_Trainer_Pokemon`. A relação com os Pokémon é guardada
**por referência** (`pokemonIds`), não embutida, porque o mesmo Pokémon pertence
a vários treinadores e pode ser editado pela API:

```json
{ "_id": 1, "name": "Ash", "badges": 9, "pokemonIds": [25, 3, 6, 9, 131, 143] }
```

> **Decisões de modelagem:** tipos **embutidos** nos Pokémon (leitura simples,
> poucos tipos, raramente mudam) e treinadores **por referência** aos Pokémon
> (evita duplicar e desatualizar dados quando um Pokémon é editado). Ao excluir
> um Pokémon, a API também o remove das listas dos treinadores.
>
> **Detalhe:** o Spring grava um campo técnico `_class` nos documentos. Ele
> aparece no MongoDB Compass, mas **não** é devolvido pela API.

---

## 🌐 API REST

Base: `http://localhost:8080/api`

| Método | Endpoint              | Descrição                                        |
| ------ | --------------------- | ------------------------------------------------ |
| GET    | `/pokemons`           | Lista todos os Pokémon                           |
| GET    | `/pokemons?name=pika` | Filtra por trecho do nome                        |
| GET    | `/pokemons?type=Fire` | Filtra por tipo (pode combinar com `name`)       |
| GET    | `/pokemons/{id}`      | Busca um Pokémon pelo ID                         |
| POST   | `/pokemons`           | Cadastra um Pokémon → `201` + cabeçalho Location |
| PUT    | `/pokemons/{id}`      | Atualiza um Pokémon → `200`                      |
| DELETE | `/pokemons/{id}`      | Remove um Pokémon → `204`                        |
| GET    | `/types`              | Lista os tipos (filtro e formulário)             |
| GET    | `/trainers`           | Lista os treinadores                             |
| GET    | `/trainers/{id}`      | Busca um treinador pelo ID                       |

**Regras e respostas de erro:**

- `POST` com ID já existente → **409 Conflict**.
- `PUT`/`DELETE` com ID inexistente → **404 Not Found**.
- Corpo inválido (`@Valid`) → **400 Bad Request** com um mapa `errors` por campo.
- Erros seguem o formato **Problem Details** (RFC 9457):
  `{ "title", "detail", "status", "instance", "errors": { ... } }`.

**Testando a API:** o arquivo [`backend/api-requests.http`](backend/api-requests.http)
traz requisições prontas (IntelliJ IDEA nativo ou VS Code com a extensão
_REST Client_). Também funciona com Postman, Insomnia ou Thunder Client.

---

## 🔐 Configuração do MongoDB

As credenciais **nunca** são versionadas. A conexão vem da variável de ambiente
`MONGODB_URI` (lida de variáveis do sistema ou de um arquivo `backend/.env`, que
está no `.gitignore`). Copie o exemplo e preencha:

```bash
cd backend
cp .env.example .env   # no Windows (PowerShell): Copy-Item .env.example .env
```

### Opção 1 — MongoDB Atlas (recomendado)

1. Crie uma conta e um **cluster gratuito (free tier)** em
   [mongodb.com/atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário e senha. Use uma senha só com letras
   e números: caracteres como `@ : / ? # %` quebram a connection string.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Database → Connect → Drivers**, copie o endereço do cluster (a parte
   depois do `@`) e preencha o `backend/.env`, **sem aspas**:

```properties
MONGODB_USERNAME=<usuario>
MONGODB_PASSWORD=<senha>
MONGODB_URI=mongodb+srv://${MONGODB_USERNAME}:${MONGODB_PASSWORD}@<cluster>.mongodb.net/
MONGODB_DATABASE=pokedex
```

O Spring substitui `${MONGODB_USERNAME}` e `${MONGODB_PASSWORD}` ao iniciar.
Também funciona colar a connection string completa em `MONGODB_URI`. Em
ferramentas como Compass ou `mongosh`, use sempre a URI completa, porque elas
não entendem `${...}`.

### Opção 2 — MongoDB local via Docker

```bash
docker run -d --name pokedex-mongo -p 27017:27017 mongo:8
```

```properties
MONGODB_URI=mongodb://localhost:27017
MONGODB_DATABASE=pokedex
```

> **Restaurar os dados originais:** apague a coleção (ou o banco) no MongoDB e
> reinicie a API. Como as coleções ficam vazias, o `DataSeeder` recarrega tudo a
> partir do `Script_Pokedex.sql`.

---

## 🚀 Como executar

Suba primeiro o **backend** e depois o **frontend**.

### 1. Backend (Spring Boot)

Pré-requisitos: **Java 17+** e um **MongoDB** acessível (Atlas ou Docker, veja
acima). O Maven Wrapper (`mvnw`) já acompanha o projeto.

```bash
cd backend
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. A **carga inicial é automática** na
primeira execução (banco vazio).

### 2. Frontend (React + Vite)

Pré-requisito: **Node.js 18+**.

```bash
cd frontend
npm install
npm run dev
```

Abra o endereço indicado no terminal (por padrão `http://localhost:5173/`).

**Como o frontend encontra a API:** em desenvolvimento, o Vite tem um **proxy**
de `/api` para `http://localhost:8080` (veja `vite.config.js`), então não é
preciso configurar nada. Para apontar para outro backend (ex.: em produção),
defina `VITE_API_URL` em `frontend/.env` (veja `frontend/.env.example`).

### Atalho: backend e frontend juntos

Em vez de abrir dois terminais, é possível subir os dois com um só comando, a
partir da **raiz do repositório** (os mesmos pré-requisitos acima):

```bash
npm install                    # só na primeira vez (instala o concurrently)
npm install --prefix frontend  # só na primeira vez (dependências do frontend)
npm run dev
```

O `package.json` da raiz usa o [`concurrently`](https://www.npmjs.com/package/concurrently)
para rodar os dois processos no mesmo terminal, com o log identificado por
`[back]` e `[front]`. O backend é iniciado pelo `scripts/run-backend.mjs`, que
escolhe `mvnw.cmd` (Windows) ou `./mvnw` (Mac/Linux). **Ctrl+C** encerra os
dois, e se um deles falhar o outro também é encerrado.

> O Vite fica pronto em cerca de 1 segundo e o Spring Boot leva alguns a mais.
> Se a página abrir antes da API, aparece a tela de erro: basta clicar em
> **Tentar novamente**.

### Outros comandos do frontend

```bash
npm run build     # build de produção (pasta dist/)
npm run preview   # serve o build de produção localmente
```

---

## ✨ Funcionalidades

### Pokédex (Atividade 03, agora via API)

- 🐾 Listagem com número, nome, tipos e atributos.
- 🔎 Pesquisa por **nome** ou **número/ID** (feita no React).
- 🧬 Filtro por tipo (botões alimentados por `GET /api/types`).
- 📄 Detalhes do Pokémon com atributos em barras, total e treinadores que o possuem.
- 🧑‍🚀 Seção de Treinadores (`GET /api/trainers`), com insígnias e Pokémon relacionados.
- ⭐ Favoritos, 📊 ordenação, 🎲 aleatório e 🌙 tema claro/escuro.
- ⏳ Estados de **carregando** e de **erro** (com botão de tentar novamente).

### Cadastro, edição e exclusão (Atividade 04)

- ➕ Botão **"Novo Pokémon"** abre um formulário (modal) com ID, nome, os 6
  atributos e seleção de **até 2 tipos** (zero é aceito, como o Mew, que não
  tem tipo no `Script_Pokedex.sql`).
- ✏️ Botão **"Editar"** nos detalhes reaproveita o mesmo formulário (o ID não muda).
- 🗑️ Botão **"Excluir"** nos detalhes, com **confirmação** antes de apagar.
- Após cada operação, a lista é recarregada a partir da API.
- As mensagens de validação do backend são exibidas por campo no formulário.

> As imagens vêm da PokéAPI pelo número do Pokémon (arte oficial e, se ela
> falhar, o sprite pixelado). Um Pokémon cadastrado com um número que não exista
> na PokéAPI fica sem imagem.

---

## 🧰 Tecnologias

**Frontend:** React 18, Vite 5, Tailwind CSS 4.
**Backend:** Java 17, Spring Boot 4, Spring Web, Spring Data MongoDB, Bean Validation.
**Banco:** MongoDB (Atlas ou local via Docker).

---

## 🖼️ Créditos de imagens

- **Pokémon** — [PokéAPI sprites](https://github.com/PokeAPI/sprites)
  (arte oficial e, como fallback, o sprite pixelado).
- **Ícones de tipo** — [terastal.net — Type Symbols](https://terastal.net/type-symbols)
  (coluna "New Symbol"). Os arquivos baixados ficam em
  `frontend/src/assets/type-symbols/original/`. A interface usa a versão
  editada de `frontend/src/assets/type-symbols/simbolo/`, só com o símbolo e
  sem o quadrado colorido de fundo, aplicada como máscara (`mask-image`) para
  assumir a cor do texto.
- **Treinadores** — [Pokémon Showdown — Trainer sprites](https://play.pokemonshowdown.com/sprites/trainers/).
