import type { ReactNode } from 'react';

export function Picture({ clip, alt, children }: { clip: string; alt: string; children: ReactNode }) {
  return (
    <figure className="not-prose my-6 overflow-hidden rounded-sm border-2 bg-fd-card">
      <img src={`/assets/img/${clip}-with-pc.webp`} width={1280} height={720} alt={alt} loading="lazy" className="aspect-video w-full object-cover" />
      <figcaption className="px-3 py-2.5 text-sm text-fd-muted-foreground">{children}</figcaption>
    </figure>
  );
}
