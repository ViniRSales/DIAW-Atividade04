import { useEffect, useRef, useState } from 'react';
import { STAT_LABELS } from '../utils/pokemonHelpers';
import TypeBadge from './TypeBadge';

// Valores iniciais de um Pokémon em branco (cadastro).
const EMPTY = {
  id: '',
  name: '',
  stats: {
    hp: '',
    attack: '',
    defense: '',
    specialAttack: '',
    specialDefense: '',
    speed: '',
  },
  typeNames: [],
};

// Converte um Pokémon (formato dos componentes) para o estado do formulário.
function toFormState(pokemon) {
  if (!pokemon) return structuredClone(EMPTY);
  return {
    id: String(pokemon.id),
    name: pokemon.name,
    stats: {
      hp: String(pokemon.stats.hp ?? ''),
      attack: String(pokemon.stats.attack ?? ''),
      defense: String(pokemon.stats.defense ?? ''),
      specialAttack: String(pokemon.stats.specialAttack ?? ''),
      specialDefense: String(pokemon.stats.specialDefense ?? ''),
      speed: String(pokemon.stats.speed ?? ''),
    },
    typeNames: pokemon.types.map((type) => type.name),
  };
}

const PANEL_INPUT =
  'w-full rounded-[10px] border border-line bg-surface px-3 py-2 text-[0.95rem] font-semibold text-fg focus-visible:outline-2 focus-visible:outline-accent-2';

// Formulário (modal) de cadastro e edição de Pokémon.
//
// Props:
// - pokemon: null (cadastro) ou um Pokémon (edição).
// - availableTypes: catálogo de tipos [{ id, name }] para a seleção.
// - onSubmit(data): recebe o Pokémon no formato dos componentes; pode lançar
//   um ApiError (com fieldErrors) para exibirmos os erros de validação.
// - onClose(): fecha o modal.
function PokemonForm({ pokemon, availableTypes, onSubmit, onClose }) {
  const isEdit = Boolean(pokemon);
  const [form, setForm] = useState(() => toFormState(pokemon));
  const [errors, setErrors] = useState({});
  const [generalError, setGeneralError] = useState(null);
  const [saving, setSaving] = useState(false);
  const dialogRef = useRef(null);

  // ESC fecha o modal.
  useEffect(() => {
    function handleKey(e) {
      if (e.key === 'Escape') onClose();
    }
    document.addEventListener('keydown', handleKey);
    return () => document.removeEventListener('keydown', handleKey);
  }, [onClose]);

  function setStat(key, value) {
    setForm((prev) => ({ ...prev, stats: { ...prev.stats, [key]: value } }));
  }

  // Alterna um tipo na seleção (máximo de 2).
  function toggleType(name) {
    setForm((prev) => {
      const selected = prev.typeNames;
      if (selected.includes(name)) {
        return { ...prev, typeNames: selected.filter((t) => t !== name) };
      }
      if (selected.length >= 2) return prev; // ignora a partir do 3º tipo
      return { ...prev, typeNames: [...selected, name] };
    });
  }

  // Validação local, para dar retorno imediato antes de chamar a API.
  function validate() {
    const next = {};
    const id = Number(form.id);
    if (!form.id.trim() || !Number.isInteger(id) || id <= 0) {
      next.id = 'Informe um número (ID) inteiro e positivo.';
    }
    if (!form.name.trim()) next.name = 'O nome é obrigatório.';
    else if (form.name.trim().length > 30)
      next.name = 'O nome deve ter no máximo 30 caracteres.';

    STAT_LABELS.forEach((stat) => {
      const value = Number(form.stats[stat.key]);
      if (
        form.stats[stat.key] === '' ||
        !Number.isInteger(value) ||
        value < 1 ||
        value > 255
      ) {
        next[stat.key] = 'Entre 1 e 255.';
      }
    });

    // Tipos: de 0 a 2, como no backend. Zero é permitido porque o Mew não tem
    // tipo no Script_Pokedex.sql; o limite de 2 já é garantido em toggleType.
    return next;
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setGeneralError(null);

    const localErrors = validate();
    if (Object.keys(localErrors).length > 0) {
      setErrors(localErrors);
      return;
    }
    setErrors({});

    const data = {
      id: Number(form.id),
      name: form.name.trim(),
      stats: {
        hp: Number(form.stats.hp),
        attack: Number(form.stats.attack),
        defense: Number(form.stats.defense),
        specialAttack: Number(form.stats.specialAttack),
        specialDefense: Number(form.stats.specialDefense),
        speed: Number(form.stats.speed),
      },
      types: form.typeNames,
    };

    setSaving(true);
    try {
      await onSubmit(data);
    } catch (err) {
      // Erros de validação do backend caem nos campos; o resto vira mensagem.
      if (err.fieldErrors) {
        setErrors(err.fieldErrors);
      }
      setGeneralError(err.message || 'Não foi possível salvar o Pokémon.');
    } finally {
      setSaving(false);
    }
  }

  // Fecha ao clicar fora do painel.
  function handleBackdrop(e) {
    if (e.target === dialogRef.current) onClose();
  }

  return (
    <div
      ref={dialogRef}
      onMouseDown={handleBackdrop}
      className="fixed inset-0 z-50 grid place-items-center overflow-y-auto bg-black/50 p-4 backdrop-blur-[2px]"
      role="dialog"
      aria-modal="true"
      aria-label={isEdit ? 'Editar Pokémon' : 'Novo Pokémon'}
    >
      <form
        onSubmit={handleSubmit}
        className="animate-pop-in my-auto w-full max-w-[560px] rounded-3xl border border-line bg-surface p-6 shadow-card"
      >
        <div className="mb-5 flex items-center justify-between">
          <h2 className="text-[1.5rem] font-black">
            {isEdit ? 'Editar Pokémon' : 'Novo Pokémon'}
          </h2>
          <button
            type="button"
            onClick={onClose}
            className="grid size-9 place-items-center rounded-full border border-line bg-surface-2 text-xl leading-none hover:scale-110"
            aria-label="Fechar"
          >
            ×
          </button>
        </div>

        {generalError && (
          <p className="mb-4 rounded-[10px] border border-[#e0564855] bg-[#e0564815] px-3 py-2 text-[0.88rem] font-semibold text-[#e05648]">
            {generalError}
          </p>
        )}

        <div className="grid grid-cols-2 gap-4 max-[460px]:grid-cols-1">
          <label className="flex flex-col gap-1.5">
            <span className="text-[0.8rem] font-bold text-muted">
              Número (ID)
            </span>
            <input
              className={PANEL_INPUT}
              type="number"
              min="1"
              value={form.id}
              disabled={isEdit} // o ID é a chave; não muda na edição
              onChange={(e) => setForm((p) => ({ ...p, id: e.target.value }))}
            />
            {errors.id && <FieldError text={errors.id} />}
          </label>

          <label className="flex flex-col gap-1.5">
            <span className="text-[0.8rem] font-bold text-muted">Nome</span>
            <input
              className={PANEL_INPUT}
              type="text"
              maxLength={30}
              value={form.name}
              onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))}
            />
            {errors.name && <FieldError text={errors.name} />}
          </label>
        </div>

        <h3 className="mt-5 mb-2.5 text-[0.9rem] font-bold tracking-[0.6px] text-muted uppercase">
          Atributos base
        </h3>
        <div className="grid grid-cols-3 gap-3 max-[460px]:grid-cols-2">
          {STAT_LABELS.map((stat) => (
            <label key={stat.key} className="flex flex-col gap-1.5">
              <span className="text-[0.78rem] font-bold text-muted">
                {stat.label}
              </span>
              <input
                className={PANEL_INPUT}
                type="number"
                min="1"
                max="255"
                value={form.stats[stat.key]}
                onChange={(e) => setStat(stat.key, e.target.value)}
              />
              {errors[stat.key] && <FieldError text={errors[stat.key]} />}
            </label>
          ))}
        </div>

        <h3 className="mt-5 mb-2.5 text-[0.9rem] font-bold tracking-[0.6px] text-muted uppercase">
          Tipos{' '}
          <span className="font-semibold normal-case">
            (até 2) — {form.typeNames.length} selecionado(s)
          </span>
        </h3>
        <div className="flex flex-wrap gap-2">
          {availableTypes.map((type) => {
            const active = form.typeNames.includes(type.name);
            const disabled = !active && form.typeNames.length >= 2;
            return (
              <button
                key={type.id}
                type="button"
                onClick={() => toggleType(type.name)}
                disabled={disabled}
                className={`rounded-full transition duration-150 ${
                  active
                    ? 'ring-2 ring-accent-2 ring-offset-2 ring-offset-surface'
                    : 'opacity-85 hover:opacity-100'
                } ${disabled ? 'cursor-not-allowed opacity-35' : ''}`}
                title={type.name}
              >
                <TypeBadge type={type.name} size="md" />
              </button>
            );
          })}
        </div>
        {errors.types && <FieldError text={errors.types} />}

        <div className="mt-6 flex justify-end gap-3">
          <button
            type="button"
            onClick={onClose}
            className="rounded-full border border-line bg-surface px-5 py-2.5 text-[0.9rem] font-bold transition hover:-translate-y-0.5"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={saving}
            className="rounded-full border-transparent bg-linear-135 from-accent to-accent-2 px-5 py-2.5 text-[0.9rem] font-bold text-white transition hover:-translate-y-0.5 disabled:opacity-60"
          >
            {saving ? 'Salvando…' : isEdit ? 'Salvar alterações' : 'Cadastrar'}
          </button>
        </div>
      </form>
    </div>
  );
}

// Mensagem de erro por campo.
function FieldError({ text }) {
  return (
    <span className="text-[0.76rem] font-semibold text-[#e05648]">{text}</span>
  );
}

export default PokemonForm;
