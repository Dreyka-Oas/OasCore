import Markdown, { type Components } from 'react-markdown';
import { history } from '@/lib/releases';

// Each text goes under the version's own title.
const parts: Components = {
  h1: 'h3', h2: 'h3', h3: 'h4', h4: 'h5', h5: 'h6',
  img: () => null,
};

export function History() {
  return history.map(({ version, text }) => (
    <section key={version}>
      <h2 id={version}>{version}</h2>
      <div lang="en"><Markdown components={parts}>{text}</Markdown></div>
    </section>
  ));
}
