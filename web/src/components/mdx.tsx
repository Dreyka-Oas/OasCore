import defaults from 'fumadocs-ui/mdx';
import type { ComponentProps } from 'react';
import type { Lang } from '@/lib/site';
import { Compare } from './compare';
import { Film } from './film';
import { History } from './history';
import { Infobox, Row } from './infobox';
import { Buttons } from './links';
import { Picture } from './picture';
import { ReleaseFact, VersionsTable } from './releases';
import { Way, Ways } from './ways';

export function getMDXComponents(lang: Lang) {
  return {
    ...defaults,
    Infobox, Row, Ways, Way, History, Picture,
    Buttons: () => <Buttons lang={lang} />,
    VersionsTable: () => <VersionsTable lang={lang} />,
    ReleaseFact: ({ show }: Pick<ComponentProps<typeof ReleaseFact>, 'show'>) => <ReleaseFact lang={lang} show={show} />,
    Compare: (props: Omit<ComponentProps<typeof Compare>, 'lang'>) => <Compare lang={lang} {...props} />,
    Film: (props: Omit<ComponentProps<typeof Film>, 'lang'>) => <Film lang={lang} {...props} />,
  };
}
