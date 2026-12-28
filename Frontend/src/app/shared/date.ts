/** Date au format AAAA-MM-JJ dans le fuseau de l'utilisateur. Ce format se compare comme du texte. */
export function toIsoDate(d: Date): string {
  const two = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${two(d.getMonth() + 1)}-${two(d.getDate())}`;
}

export function today(): string { return toIsoDate(new Date()); }

/** Aujourd'hui moins n années : sert à contrôler l'âge. */
export function yearsAgo(years: number): string {
  const d = new Date();
  d.setFullYear(d.getFullYear() - years);
  return toIsoDate(d);
}
