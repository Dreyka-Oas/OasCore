import { existsSync, readdirSync, readFileSync } from 'node:fs';
import { join } from 'node:path';

// OasCore travels inside other mods and has no store page: its versions come from the files of this repository.
const repo = join(process.cwd(), '..');
const read = (...path: string[]) => readFileSync(join(repo, ...path), 'utf8');
const property = (text: string, name: string) => new RegExp(`^${name}=(.*)$`, 'm').exec(text)?.[1].trim() ?? '';

export const loaders = ['fabric', 'neoforge', 'forge'] as const;
export type Loader = (typeof loaders)[number];
export const loaderNames: Record<Loader, string> = { fabric: 'Fabric', neoforge: 'NeoForge', forge: 'Forge' };

export const version = property(read('gradle.properties'), 'mod_version');

export type Game = { name: string; loaders: Loader[]; java: string };

const made = (game: string, loader: Loader) => existsSync(join(repo, 'versions', loader, game, 'gradle.properties'));

/** Minecraft versions with at least one jar, oldest first. */
export const games: Game[] = [...new Set(loaders.flatMap((loader) => readdirSync(join(repo, 'versions', loader))))]
  .sort((a, b) => a.localeCompare(b, 'en', { numeric: true }))
  .map((name) => {
    const found = loaders.filter((loader) => made(name, loader));
    return { name, loaders: found, java: property(read('versions', found[0], name, 'gradle.properties'), 'java_version') };
  });

/** CHANGELOG.md, one entry per version, newest first. */
export const history = read('CHANGELOG.md').split(/^## /m).slice(1).map((entry) => {
  const [title, ...lines] = entry.split('\n');
  return { version: title.trim(), text: lines.join('\n').trim() };
});
