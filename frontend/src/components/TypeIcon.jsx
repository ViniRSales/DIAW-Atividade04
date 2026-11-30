import { getTypeIcon } from '../utils/pokemonHelpers';

// Símbolo do tipo, pintado com a cor do texto ao redor (currentColor).
//
// Os PNGs de src/assets/type-symbols/simbolo/ têm só o símbolo, com fundo
// transparente. Eles são usados como máscara (mask-image): o formato vem da
// imagem e a cor vem do background-color, que segue a cor do texto.
function TypeIcon({ type, className = 'size-4' }) {
  const icon = getTypeIcon(type);
  if (!icon) return null;

  const mask = `url(${icon}) center / contain no-repeat`;
  return (
    <span
      aria-hidden="true"
      className={`inline-block shrink-0 bg-current ${className}`}
      style={{ mask, WebkitMask: mask }}
    />
  );
}

export default TypeIcon;
