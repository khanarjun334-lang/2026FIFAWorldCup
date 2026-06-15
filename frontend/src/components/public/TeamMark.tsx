export function TeamMark({ name }: { name: string }) {
  return <span className="team-mark" aria-label={name}>{name.slice(0, 3).toUpperCase()}</span>;
}
