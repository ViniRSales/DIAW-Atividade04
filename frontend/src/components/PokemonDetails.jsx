import { useEffect, useState } from 'react';
import {
  formatPokedexNumber,
  getPokemonImage,
  getPokemonSprite,
  getStatTotal,
  getTrainerImage,
  getTypeColor,
  STAT_LABELS,
} from '../utils/pokemonHelpers';
import EvolutionTree from './EvolutionTree';
import StatBar from './StatBar';
import TypeBadge from './TypeBadge';

// Chip de um treinador que possui o Pokémon: imagem (sprite) + nome + insígnias.
// Recai para um ícone de pessoa caso a imagem não carregue.
function TrainerChip({ trainer }) {
  const [imgError, setImgError] = useState(false);
  const src = getTrainerImage(trainer.id);

  return (
    <li className="flex items-center gap-2 rounded-xl border border-line bg-surface-2 px-3 py-2 text-[0.9rem] font-semibold">
      <span className="grid size-7 shrink-0 place-items-center overflow-hidden rounded-full bg-linear-135 from-accent to-accent-2 text-white">
        {src && !imgError ? (
          <img
            className="size-full object-contain [image-rendering:pixelated]"
            src={src}
            alt={trainer.name}
            loading="lazy"
            onError={() => setImgError(true)}
          />
        ) : (
          <svg
            className="size-4"
            viewBox="0 0 24 24"
            fill="none"
            aria-hidden="true"
          >
            <circle
              cx="12"
              cy="8"
              r="3.5"
              stroke="currentColor"
              strokeWidth="2"
            />
            <path
              d="M5 20c0-3.3 3.1-6 7-6s7 2.7 7 6"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
            />
          </svg>
        )}
      </span>
      {trainer.name}
      <span className="text-[0.78rem] text-muted">{trainer.badges} 🏅</span>
    </li>
  );
}

const SECTION_TITLE =
  'mb-3.5 text-[0.9rem] font-bold tracking-[0.6px] text-muted uppercase';

const PANEL =
  'rounded-3xl border border-line bg-surface p-6 shadow-card animate-pop-in';

// Página de detalhes de um Pokémon (aberta como uma aba, com botão voltar).
// Três colunas: foto | número, nome, tipos e atributos | árvore evolutiva.
function PokemonDetails({
  pokemon,
  pokemonById,
  onBack,
  onSelectPokemon,
  onPrev,
  onNext,
  prevPokemon,
  nextPokemon,
  trainers = [],
  isFavorite,
  onToggleFavorite,
  onEdit,
  onDelete,
}) {
  const [imgError, setImgError] = useState(false);

  // Ao trocar de Pokémon (ex.: pela árvore evolutiva) volta ao topo e tenta
  // novamente a arte oficial.
  useEffect(() => {
    setImgError(false);
    window.scrollTo({ top: 0 });
  }, [pokemon.id]);

  // ESC volta para a lista; setas ← / → navegam entre os Pokémon.
  useEffect(() => {
    function handleKey(e) {
      if (e.key === 'Escape') onBack();
      else if (e.key === 'ArrowLeft' && onPrev) onPrev();
      else if (e.key === 'ArrowRight' && onNext) onNext();
    }
    document.addEventListener('keydown', handleKey);
    return () => document.removeEventListener('keydown', handleKey);
  }, [onBack, onPrev, onNext]);

  const primaryType = pokemon.types[0]?.name || 'Typeless';
  const accent = getTypeColor(primaryType);
  const total = getStatTotal(pokemon.stats);

  const imageSrc = imgError
    ? getPokemonSprite(pokemon.id)
    : getPokemonImage(pokemon.id);

  return (
    <section style={{ '--accent-type': accent }}>
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <button
          className="inline-flex items-center gap-2 rounded-full border border-line bg-surface px-4 py-2 text-[0.9rem] font-bold transition duration-150 hover:-translate-x-0.5 hover:shadow-card"
          onClick={onBack}
        >
          <span aria-hidden="true">←</span> Voltar
        </button>

        {(onEdit || onDelete) && (
          <div className="flex items-center gap-2">
            {onEdit && (
              <button
                className="inline-flex items-center gap-2 rounded-full border border-line bg-surface px-4 py-2 text-[0.9rem] font-bold transition duration-150 hover:-translate-y-0.5 hover:shadow-card"
                onClick={() => onEdit(pokemon)}
              >
                ✏️ Editar
              </button>
            )}
            {onDelete && (
              <button
                className="inline-flex items-center gap-2 rounded-full border border-[#e0564855] bg-[#e0564815] px-4 py-2 text-[0.9rem] font-bold text-[#e05648] transition duration-150 hover:-translate-y-0.5 hover:shadow-card"
                onClick={() => onDelete(pokemon)}
              >
                🗑️ Excluir
              </button>
            )}
          </div>
        )}
      </div>

      <div className="grid gap-5 lg:grid-cols-3">
        {/* Coluna 1: foto */}
        <div
          className={`${PANEL} relative flex flex-col items-center justify-center gap-4`}
          style={{
            background: `linear-gradient(160deg, ${accent} 0%, ${accent}aa 100%)`,
            borderColor: 'transparent',
          }}
        >
          <button
            className={`absolute top-4 right-4 grid size-10 place-items-center rounded-full bg-white/25 text-xl transition duration-150 hover:scale-110 hover:bg-white/40 ${
              isFavorite ? 'text-[#ffe066]' : 'text-white'
            }`}
            onClick={() => onToggleFavorite(pokemon.id)}
            aria-label="Favoritar"
            title={
              isFavorite ? 'Remover dos favoritos' : 'Adicionar aos favoritos'
            }
          >
            {isFavorite ? '★' : '☆'}
          </button>

          {onPrev && (
            <button
              className="absolute top-1/2 left-3 grid size-10 -translate-y-1/2 place-items-center rounded-full bg-white/25 text-2xl leading-none text-white transition duration-150 hover:scale-110 hover:bg-white/40"
              onClick={onPrev}
              aria-label="Pokémon anterior"
              title={
                prevPokemon
                  ? `${formatPokedexNumber(prevPokemon.id)} ${prevPokemon.name}`
                  : 'Anterior'
              }
            >
              ‹
            </button>
          )}
          {onNext && (
            <button
              className="absolute top-1/2 right-3 grid size-10 -translate-y-1/2 place-items-center rounded-full bg-white/25 text-2xl leading-none text-white transition duration-150 hover:scale-110 hover:bg-white/40"
              onClick={onNext}
              aria-label="Próximo Pokémon"
              title={
                nextPokemon
                  ? `${formatPokedexNumber(nextPokemon.id)} ${nextPokemon.name}`
                  : 'Próximo'
              }
            >
              ›
            </button>
          )}

          <img
            className="aspect-square w-full max-w-[300px] animate-float object-contain drop-shadow-[0_10px_14px_rgba(0,0,0,0.35)]"
            src={imageSrc}
            alt={pokemon.name}
            onError={() => !imgError && setImgError(true)}
          />
        </div>

        {/* Coluna 2: número, nome, tipos, atributos */}
        <div className={PANEL}>
          <p className="text-[0.95rem] font-extrabold text-muted tabular-nums">
            {formatPokedexNumber(pokemon.id)}
          </p>
          <h2 className="text-[2rem] leading-tight font-black">
            {pokemon.name}
          </h2>

          <div className="mt-2.5 mb-6 flex flex-wrap gap-2">
            {pokemon.types.length > 0 ? (
              pokemon.types.map((type) => (
                <TypeBadge key={type.id} type={type.name} size="lg" />
              ))
            ) : (
              <TypeBadge type="Typeless" size="lg" />
            )}
          </div>

          <h3 className={SECTION_TITLE}>Atributos base</h3>
          <div className="flex flex-col gap-2.5">
            {STAT_LABELS.map((stat) => (
              <StatBar
                key={stat.key}
                label={stat.short}
                value={pokemon.stats[stat.key]}
                color={accent}
              />
            ))}
            <div className="mt-1.5 flex items-center justify-between border-t border-dashed border-line pt-3 text-[0.95rem]">
              <span>Total</span>
              <strong className="text-[1.2rem] text-(--accent-type)">
                {total}
              </strong>
            </div>
          </div>

          <h3 className={`${SECTION_TITLE} mt-6`}>
            Treinadores com este Pokémon
          </h3>
          {trainers.length > 0 ? (
            <ul className="flex flex-wrap gap-2">
              {trainers.map((trainer) => (
                <TrainerChip key={trainer.id} trainer={trainer} />
              ))}
            </ul>
          ) : (
            <p className="text-[0.9rem] text-muted">
              Nenhum treinador possui este Pokémon nos dados.
            </p>
          )}
        </div>

        {/* Coluna 3: árvore evolutiva */}
        <div className={PANEL}>
          <h3 className={SECTION_TITLE}>Evoluções</h3>
          <EvolutionTree
            pokemonId={pokemon.id}
            pokemonById={pokemonById}
            onSelect={onSelectPokemon}
          />
        </div>
      </div>
    </section>
  );
}

export default PokemonDetails;
