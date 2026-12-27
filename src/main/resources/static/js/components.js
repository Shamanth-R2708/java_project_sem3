import { html } from './html.js';
import { FOOD_ART, ROLE_ART } from './art.js';
import { num, servings, kg, shortDate, timeLeft, when, FOOD, DIET } from './format.js';

const ICONS = {
  bell: 'M6 9a6 6 0 0 1 12 0c0 6 2 7 2 7H4s2-1 2-7M10 20a2 2 0 0 0 4 0',
  clock: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18M12 7v5l3 2',
  pin: 'M12 21s7-6.2 7-11a7 7 0 0 0-14 0c0 4.8 7 11 7 11M12 12.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5',
  user: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8M4 21c0-4 3.5-6 8-6s8 2 8 6',
  search: 'M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14M16 16l5 5',
  list: 'M4 6h16M4 12h16M4 18h10',
  plus: 'M12 5v14M5 12h14',
  bag: 'M5 8h14l1 13H4zM9 8V6a3 3 0 0 1 6 0v2',
  people: 'M9 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7M2 20c0-3.5 3-5.5 7-5.5s7 2 7 5.5M16 4.5a3.5 3.5 0 0 1 0 6.5M18.5 14.8c2.2.8 3.5 2.6 3.5 5.2',
  chart: 'M4 20h16M7 16v-5M12 16V6M17 16v-8',
};

export const icon = (name) => html`<svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="${ICONS[name]}"/></svg>`;

/** The veg / non-veg marks printed on food packs in India. */
export function dietMark(diet) {
  const shape = {
    VEG: html`<circle cx="8" cy="8" r="3.6"/>`,
    VEGAN: html`<path d="M4 4.5l4 7.5 4-7.5" fill="none" stroke="currentColor" stroke-width="2"/>`,
    EGG: html`<ellipse cx="8" cy="8.2" rx="3" ry="3.9"/>`,
    NON_VEG: html`<path d="M8 4l4.2 7.6H3.8z"/>`,
  }[diet];
  return html`<span class="diet diet-${diet}"><svg viewBox="0 0 16 16" aria-hidden="true"><rect x="1" y="1" width="14" height="14" rx="1.5"/>${shape}</svg>${DIET[diet]}</span>`;
}

export const badge = ([label, tone]) => html`<span class="badge badge-${tone}">${label}</span>`;

/** A small tiffin carrier. Tiers empty as servings are taken. */
export function tiffin(left, total) {
  const TIERS = 4;
  const full = left === 0 ? 0 : Math.max(1, Math.round((left / total) * TIERS));
  const tiers = Array.from({ length: TIERS }, (_, i) =>
    html`<rect x="5" y="${11 + i * 10}" width="30" height="8.5" rx="2" class="${i >= TIERS - full ? 'full' : ''}"/>`);
  return html`<svg class="tiffin" viewBox="0 0 40 54" role="img" aria-label="${left} of ${total} servings left">
    <path d="M10 11V7a4 4 0 0 1 4-4h12a4 4 0 0 1 4 4v4"/>${tiers}</svg>`;
}

export const countdown = (d) => html`<span class="left left-${d.urgency}">${icon('clock')}<span data-until="${d.pickupBy}">${timeLeft(d.pickupBy)}</span></span>`;

export function listingCard(d, href) {
  return html`<li class="card listing"><div class="listing-art art-${d.foodType}">${FOOD_ART[d.foodType]}</div>
    <div class="listing-main">
      <p class="listing-top">${dietMark(d.diet)}<span>${FOOD[d.foodType]}</span></p>
      <h3><a href="${href}">${d.title}</a></h3>
      <p class="muted">${d.donorName}</p>
      <p class="listing-meta"><span>${icon('pin')}${d.area}, ${d.city}</span>${countdown(d)}</p>
    </div>
    <div class="listing-meter">${tiffin(d.availableServings, d.totalServings)}
      <strong>${num(d.availableServings)}</strong><span>${d.availableServings === 1 ? 'serving' : 'servings'}</span></div>
  </li>`;
}

export const empty = (title, text, action) => html`<div class="empty">${tiffin(0, 1)}<div><h3>${title}</h3><p>${text}</p>${action}</div></div>`;

export function impactPanel(impact, title, verb) {
  return html`<section class="impact" aria-label="${title}">
    <div class="impact-figures">
      <h2>${title}</h2>
      <p class="hero-number"><strong data-count="${impact.servings}">${num(impact.servings)}</strong> servings ${verb} in ${num(impact.pickups)} ${impact.pickups === 1 ? 'pickup' : 'pickups'}</p>
      <p class="muted">About ${kg(impact.foodKg)} of food kept out of the bin, which avoids roughly ${kg(impact.co2Kg)} of CO₂e.</p>
    </div>
    ${barChart(impact.daily)}
  </section>`;
}

/** One series, so no legend: the caption names it. Hover or focus a bar for its value. */
function barChart(daily) {
  const max = Math.max(...daily.map((d) => d.servings));
  const step = [5, 10, 20, 25, 50, 100, 200, 250, 500, 1000, 2500, 5000].find((s) => s * 2 >= max) ?? Math.ceil(max / 2);
  const top = step * 2;
  return html`<figure class="chart">
    <figcaption>Servings collected per day, last 14 days</figcaption>
    <div class="plot">
      ${[top, step, 0].map((v) => html`<div class="grid" style="bottom:${(v / top) * 100}%"><span>${num(v)}</span></div>`)}
      <div class="bars">${daily.map((d) => html`<div class="slot" tabindex="0" role="img" aria-label="${shortDate(d.date)}: ${servings(d.servings)}">
        <div class="bar" style="height:${(d.servings / top) * 100}%"></div>
        <div class="tip"><strong>${num(d.servings)}</strong> ${shortDate(d.date)}</div></div>`)}</div>
    </div>
    <div class="days">${daily.map((d, i) => html`<span>${i % 3 === 1 ? shortDate(d.date) : ''}</span>`)}</div>
    <details><summary>Show as table</summary><table><thead><tr><th>Day</th><th class="n">Servings</th></tr></thead>
      <tbody>${daily.map((d) => html`<tr><td>${shortDate(d.date)}</td><td class="n">${num(d.servings)}</td></tr>`)}</tbody></table></details>
  </figure>`;
}

/** The band at the top of each role's home page: who you are and what needs doing. */
export const banner = (user, title, text, action) => html`<header class="banner"><div><h1 tabindex="-1">${title}</h1><p>${text}</p>${action && html`<p class="actions">${action}</p>`}</div>
  <div class="banner-art">${ROLE_ART[user.accountType]}</div></header>`;

/** Counts numbers marked data-count up from zero. The real value is already in the page. */
export function countUp(root) {
  if (matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  root.querySelectorAll('[data-count]').forEach((node) => {
    const target = Number(node.dataset.count);
    const final = node.textContent;
    const start = performance.now();
    const tick = (now) => {
      const t = Math.min(1, (now - start) / 900);
      node.textContent = t < 1 ? num(Math.round(target * (1 - (1 - t) ** 3))) : final;
      if (t < 1 && node.isConnected) requestAnimationFrame(tick);
    };
    if (target > 0) requestAnimationFrame(tick);
  });
}

// ---- Forms ----

/** A labelled input with room for a hint and an error. Extra attributes come in as html`...`. */
export function field(name, label, { type = 'text', value = '', hint, attrs, options, wide } = {}) {
  const described = html`aria-describedby="${name}-note"`;
  let control;
  if (options) {
    control = html`<select id="${name}" name="${name}" ${described} ${attrs}>${options.map(([v, text]) =>
      html`<option value="${v}" ${v === value ? html`selected` : ''}>${text}</option>`)}</select>`;
  } else if (type === 'textarea') {
    control = html`<textarea id="${name}" name="${name}" rows="3" ${described} ${attrs}>${value}</textarea>`;
  } else {
    control = html`<input id="${name}" name="${name}" type="${type}" value="${value}" ${described} ${attrs}>`;
  }
  return html`<div class="field ${wide ? 'wide' : ''}"><label for="${name}">${label}</label>${control}
    <p class="note" id="${name}-note"><span class="hint">${hint}</span><span class="error"></span></p></div>`;
}

export const contactFields = (u = {}) => html`
  ${field('address', 'Street address', { value: u.address, wide: true, attrs: html`required maxlength="200" autocomplete="street-address"` })}
  ${field('area', 'Area', { value: u.area, attrs: html`required maxlength="80"` })}
  ${field('city', 'City', { value: u.city ?? 'Bengaluru', attrs: html`required maxlength="80" autocomplete="address-level2"` })}`;

export const formError = html`<p class="form-error" role="alert" hidden></p>`;

/** Runs `send` with the form's values. Shows server messages beside the fields they belong to. */
export function onSubmit(form, send) {
  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    const button = event.submitter ?? form.querySelector('[type=submit]');
    const summary = form.querySelector('.form-error');
    form.querySelectorAll('.field').forEach((f) => {
      f.querySelector('.error').textContent = '';
      f.querySelector('input, select, textarea').removeAttribute('aria-invalid');
    });
    summary.hidden = true;
    button.disabled = true;
    try {
      await send(Object.fromEntries(new FormData(form)));
    } catch (error) {
      let first;
      for (const [name, message] of Object.entries(error.fields ?? {})) {
        const input = form.elements[name];
        const slot = document.getElementById(`${name}-note`)?.querySelector('.error');
        if (!input || !slot) continue;
        slot.textContent = message;
        input.setAttribute?.('aria-invalid', 'true');
        first ??= input;
      }
      summary.textContent = error.message;
      summary.hidden = false;
      first?.focus?.();
    } finally {
      button.disabled = false;
    }
  });
}

/** Makes a button with data-act run once per click and report any failure. */
export function onAction(root, handlers) {
  root.addEventListener('click', async (event) => {
    const button = event.target.closest('[data-act]');
    if (!button || button.disabled) return;
    button.disabled = true;
    try {
      await handlers[button.dataset.act](button.dataset, button);
    } catch (error) {
      toast(error.message, 'bad');
    } finally {
      button.disabled = false;
    }
  });
}

export function toast(message, tone = 'good') {
  const node = document.createElement('p');
  node.className = `toast toast-${tone}`;
  node.textContent = message;
  document.getElementById('toasts').append(node);
  setTimeout(() => node.remove(), tone === 'bad' ? 8000 : 5000);
}

/** Asks before something that can't be undone. Resolves to true or false. */
export function confirmAction(title, text, action) {
  return new Promise((resolve) => {
    const dialog = document.createElement('dialog');
    dialog.setAttribute('aria-labelledby', 'dialog-title');
    dialog.innerHTML = html`<form method="dialog"><h2 id="dialog-title">${title}</h2><p>${text}</p>
      <div class="actions"><button class="btn btn-danger" value="yes">${action}</button><button class="btn btn-plain" value="no" autofocus>Go back</button></div></form>`;
    dialog.addEventListener('close', () => { dialog.remove(); resolve(dialog.returnValue === 'yes'); });
    document.body.append(dialog);
    dialog.showModal();
  });
}

export const verificationNotice = (user) => (user.verified === false
  ? html`<p class="notice"><strong>Your organisation is waiting for verification.</strong> An admin is checking your ${user.registrationLabel} (${user.registrationNumber}). ${user.role === 'DONOR' ? 'You can list food' : 'You can look around now and request food'} once that's done.</p>`
  : '');

export { when };
