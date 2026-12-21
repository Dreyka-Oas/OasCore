import { games, loaderNames, loaders, version } from '@/lib/releases';
import type { Lang } from '@/lib/site';

const text = {
  fr: { yes: 'oui', no: 'non', from: 'de', to: 'à' },
  en: { yes: 'yes', no: 'no', from: '', to: 'to' },
};

export function VersionsTable({ lang }: { lang: Lang }) {
  const t = text[lang];
  return (
    <table>
      <thead>
        <tr><th>Minecraft</th>{loaders.map((loader) => <th key={loader}>{loaderNames[loader]}</th>)}<th>Java</th></tr>
      </thead>
      <tbody>
        {[...games].reverse().map((game) => (
          <tr key={game.name}>
            <td>{game.name}</td>
            {loaders.map((loader) => game.loaders.includes(loader) ? <td key={loader}>{t.yes}</td> : <td key={loader} className="text-fd-muted-foreground">{t.no}</td>)}
            <td>{game.java}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

export function ReleaseFact({ lang, show }: { lang: Lang; show: 'version' | 'games' | 'loaders' }) {
  const t = text[lang];
  if (show === 'version') return version;
  if (show === 'loaders') return loaders.map((loader) => loaderNames[loader]).join(', ');
  return `${t.from} ${games[0].name} ${t.to} ${games.at(-1)!.name}`.trim();
}
