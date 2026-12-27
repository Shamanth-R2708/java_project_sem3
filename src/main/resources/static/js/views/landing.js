import { html } from '../html.js';
import { get } from '../api.js';
import { num, kg, servings } from '../format.js';
import { listingCard } from '../components.js';
import { STEP_ART, street } from '../art.js';

function bigTiffin(stats) {
  const tiers = [
    [stats.availableNow, 'servings open now'],
    [stats.impact.servings, 'servings shared so far'],
    [stats.donors + stats.recipients, 'donors and recipients'],
  ];
  return html`<svg class="big-tiffin" viewBox="0 0 360 430" role="img" aria-label="${tiers.map((t) => t.join(' ')).join(', ')}">
    <defs><linearGradient id="steel"><stop offset="0" stop-color="#aeb9bd"/><stop offset=".16" stop-color="#f6f9f9"/><stop offset=".5" stop-color="#d5dddf"/><stop offset=".85" stop-color="#eef2f2"/><stop offset="1" stop-color="#93a0a5"/></linearGradient></defs>
    <path d="M42 400V92a60 60 0 0 1 60-60h156a60 60 0 0 1 60 60v308" fill="none" stroke="#f4b41a" stroke-width="13"/>
    <rect x="132" y="18" width="96" height="28" rx="14" fill="#f4b41a"/>
    <path d="M62 112c0-24 40-34 118-34s118 10 118 34z" fill="url(#steel)"/><rect x="168" y="64" width="24" height="16" rx="5" fill="#93a0a5"/>
    ${tiers.map(([value, label], i) => html`<g transform="translate(0 ${116 + i * 95})"><g class="drop" style="animation-delay:${(2 - i) * 0.16}s">
      <rect x="56" width="248" height="90" rx="12" fill="url(#steel)"/><rect x="50" width="260" height="11" rx="5.5" fill="#93a0a5" opacity=".55"/>
      <text x="180" y="51" class="tier-value" data-count="${value}">${num(value)}</text><text x="180" y="74" class="tier-label">${label}</text></g></g>`)}
    <rect x="28" y="400" width="304" height="14" rx="7" fill="#f4b41a"/></svg>`;
}

export async function landing({ user }) {
  const [stats, listings] = await Promise.all([get('/public/stats'), get('/public/donations')]);
  const link = user ? '#/' : '#/login';
  return {
    title: 'Share surplus food',
    bleed: true,
    html: html`
    <section class="hero"><div class="wrap hero-in">
      <div>
        <h1 tabindex="-1">Cooked too much? Someone nearby can eat it today.</h1>
        <p class="lead">Oota (<span lang="kn">ಊಟ</span>, Kannada for “a meal”) connects restaurants, hotels and homes that have surplus food with NGOs and families who need it.</p>
        <p class="actions"><a class="btn btn-sun" href="#/register?as=give">Give food</a><a class="btn btn-ghost" href="#/register?as=receive">Get food</a></p>
        <p><a class="watch" href="#/simulation">▶ Watch how it works in three minutes</a></p>
      </div>
      ${bigTiffin(stats)}
    </div>${street}</section>

    <section class="wrap section">
      <h2>From kitchen to plate in four steps</h2>
      <ol class="steps">
        <li>${STEP_ART[0]}<h3>List it</h3><p>Say what the food is, how many it feeds and when it was made. Oota works out how long it stays safe.</p></li>
        <li>${STEP_ART[1]}<h3>Request it</h3><p>NGOs and families in the city are told at once, and ask for the servings they need.</p></li>
        <li>${STEP_ART[2]}<h3>Accept it</h3><p>The donor accepts. The servings are held, and the recipient gets the address and a pickup code.</p></li>
        <li>${STEP_ART[3]}<h3>Hand it over</h3><p>The recipient reads out the code at the door. The donor enters it, and the meal is counted.</p></li>
      </ol>
    </section>

    <section class="wrap section">
      <h2>Open right now</h2>
      ${listings.length ? html`<ul class="cards">${listings.map((d) => listingCard(d, link))}</ul>
        <p class="muted">${user ? '' : 'Sign in to request food. Exact addresses are shared only after a donor accepts.'}</p>`
        : html`<p class="muted">Nothing is listed at the moment. New listings appear here as soon as they're posted.</p>`}
    </section>

    <section class="sdg"><div class="wrap sdg-in">
      <p class="sdg-tile"><strong>2</strong><span>Zero Hunger</span></p>
      <div><h2>Built for Sustainable Development Goal 2</h2>
        <p>Goal 2 aims to end hunger and give everyone access to safe, nutritious and sufficient food. Hotels and kitchens often throw away good food while people a few streets away go without. Oota closes that gap quickly enough for the food to still be safe.</p>
        <p>So far, ${servings(stats.impact.servings)} shared: about ${kg(stats.impact.foodKg)} of food.${stats.demo ? ' These figures include sample data.' : ''}</p></div>
    </div></section>`,
  };
}
