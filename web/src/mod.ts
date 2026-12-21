/** Everything the site needs to know about the mod, apart from its pages (content/) and its colours (app/theme.css). */
export const mod = {
  name: 'OasCore',
  github: 'OasCore',
  licence: 'MIT',
  /** Address of the site: Worker name of wrangler.jsonc, then the account's subdomain. */
  site: 'https://oascore.persodreykaoas.workers.dev',
  /** Cloudflare Web Analytics token, public by nature; site-template/publish.py writes it. */
  analytics: 'cb47451dcc874b9e91164a90fb28b39e',
  /** Google Search Console, HTML tag method: the content of its tag. Kept, or the site is no longer his there. */
  google: 'SYeOheDbFy4HtJvZWGavtLYdtWgPxfjJDl5CVWm0KHs',
  /** Colour of the phone's browser bar: the two page backgrounds of app/theme.css. */
  bar: { light: '#eceff4', dark: '#191e29' },
  /** Labels on the left and right of every before/after picture. */
  compare: { fr: ['Sans OasCore', 'Avec OasCore'], en: ['Without OasCore', 'With OasCore'] },
};
