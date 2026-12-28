/**
 * Place une liste ou un calendrier sous son champ, ou au-dessus s'il manque de place.
 * La position est calculée par rapport à l'écran : rien n'est coupé par une fenêtre.
 */
export function popupPosition(field: HTMLElement, height: number, width?: number): Record<string, string> {
  const box = field.getBoundingClientRect();
  const below = window.innerHeight - box.bottom - 14;
  const above = box.top - 14;
  const upward = below < height && above > below;
  const w = width ?? box.width;
  return {
    left: `${Math.max(12, Math.min(box.left, window.innerWidth - w - 12))}px`,
    [width ? 'width' : 'min-width']: `${w}px`,
    'max-height': `${Math.min(height, upward ? above : below)}px`,
    ...(upward ? { bottom: `${window.innerHeight - box.top + 6}px` } : { top: `${box.bottom + 6}px` })
  };
}
