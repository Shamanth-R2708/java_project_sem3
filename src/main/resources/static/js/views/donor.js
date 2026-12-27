import { html } from '../html.js';
import { get, post } from '../api.js';
import { servings, num, when, localInput, LISTING_STATUS, REQUEST_STATUS } from '../format.js';
import { FOOD_ART } from '../art.js';
import { badge, banner, countdown, dietMark, tiffin, empty, impactPanel, field, contactFields, formError, onSubmit, onAction,
  confirmAction, toast, verificationNotice } from '../components.js';

/** A request as the donor sees it, with the action that fits its state. */
export function requestRow(r, showListing = true) {
  return html`<li class="card row">
    <div><h3>${r.otherName} <span class="soft">${r.otherType}, feeds ${num(r.peopleServed)}</span></h3>
      <p><strong>${servings(r.servings)}</strong>${showListing ? html` of <a href="#/listing/${r.donationId}">${r.donationTitle}</a>` : ''}</p>
      ${r.message && html`<p class="quote">${r.message}</p>`}
      ${r.status === 'ACCEPTED' && html`<p class="muted">Call <a href="tel:${r.otherPhone}">${r.otherPhone}</a>. Collect by ${when(r.pickupBy)}.</p>`}
      ${r.rating && html`<p class="muted">Rated ${r.rating} out of 5${r.feedback ? html`: “${r.feedback}”` : ''}</p>`}</div>
    ${r.status === 'PENDING' ? html`<div class="actions"><button class="btn" data-act="accept" data-id="${r.id}">Accept</button><button class="btn btn-plain" data-act="decline" data-id="${r.id}">Decline</button></div>`
      : r.status === 'ACCEPTED' ? html`<form class="code-form" data-id="${r.id}"><label for="code-${r.id}">Pickup code</label>
          <div class="code-in"><input id="code-${r.id}" name="code" inputmode="numeric" maxlength="6" pattern="[0-9]{6}" title="6 digits" required autocomplete="off"><button class="btn" type="submit">Hand over</button></div>
          <p class="form-error" role="alert" hidden></p></form>`
      : badge(REQUEST_STATUS[r.status])}
  </li>`;
}

export function mountRequests(root, reload) {
  onAction(root, {
    accept: async ({ id }) => { await post(`/donor/requests/${id}/accept`); toast('Accepted. The recipient now has the address and a pickup code.'); await reload(); },
    decline: async ({ id }) => { await post(`/donor/requests/${id}/decline`); toast('Request declined.'); await reload(); },
    withdraw: async ({ id }) => {
      if (!await confirmAction('Withdraw this listing?', 'Open requests will be cancelled and the people waiting will be told.', 'Withdraw listing')) return;
      await post(`/donor/donations/${id}/cancel`);
      toast('Listing withdrawn.');
      await reload();
    },
  });
  root.querySelectorAll('.code-form').forEach((form) => onSubmit(form, async ({ code }) => {
    await post(`/donor/requests/${form.dataset.id}/collect`, { code });
    toast('Handed over. Good food just reached someone. Thank you!', 'cheer');
    await reload();
  }));
}

const listingRow = (d) => html`<li class="card row listing-row"><div class="listing-art art-${d.foodType}">${FOOD_ART[d.foodType]}</div>${tiffin(d.availableServings, d.totalServings)}
  <div><h3><a href="#/listing/${d.id}">${d.title}</a></h3>
    <p class="listing-meta">${dietMark(d.diet)}<span>${num(d.availableServings)} of ${servings(d.totalServings)} left</span>${countdown(d)}</p></div>
  ${badge(LISTING_STATUS[d.status])}</li>`;

export async function donorHome({ user, reload }) {
  const [listings, requests, impact] = await Promise.all([get('/donor/donations'), get('/donor/requests'), get('/donor/impact')]);
  const waiting = requests.filter((r) => r.status === 'PENDING');
  const pickups = requests.filter((r) => r.status === 'ACCEPTED');
  const open = listings.filter((d) => d.status === 'AVAILABLE' || d.status === 'FULLY_RESERVED');
  const past = listings.filter((d) => !open.includes(d));
  const add = user.canTransact ? html`<a class="btn" href="#/give">List food</a>` : '';
  const count = (n, one, many) => `${num(n)} ${n === 1 ? one : many}`;
  const summary = !user.canTransact ? user.name
    : waiting.length ? `${user.name}, ${count(waiting.length, 'request is', 'requests are')} waiting for your answer.`
      : pickups.length ? `${user.name}, ${count(pickups.length, 'pickup', 'pickups')} to come.`
        : open.length ? `${user.name}, you have ${count(open.length, 'open listing', 'open listings')}.` : `${user.name}, got food to spare today?`;
  return {
    title: 'Your donations',
    live: true,
    html: html`${banner(user, 'Your donations', summary, add)}
      ${verificationNotice(user)}
      ${waiting.length > 0 && html`<section><h2>Waiting for your answer</h2><ul class="rows">${waiting.map((r) => requestRow(r))}</ul></section>`}
      ${pickups.length > 0 && html`<section><h2>Ready for pickup</h2><p class="muted">Ask the recipient for their 6-digit code when they arrive.</p><ul class="rows">${pickups.map((r) => requestRow(r))}</ul></section>`}
      <section><h2>Open listings</h2>${open.length ? html`<ul class="rows">${open.map(listingRow)}</ul>`
        : empty('Nothing listed right now', 'When you have food to spare, list it here and recipients in your city are told at once.', add)}</section>
      ${impactPanel(impact, 'Your impact', 'shared')}
      ${past.length > 0 && html`<section><h2>Past listings</h2><div class="scroll"><table><thead><tr><th>Food</th><th>Listed for</th><th class="n">Collected</th><th>Status</th></tr></thead>
        <tbody>${past.map((d) => html`<tr><td><a href="#/listing/${d.id}">${d.title}</a></td><td>${when(d.pickupBy)}</td><td class="n">${num(d.collectedServings)} of ${num(d.totalServings)}</td><td>${badge(LISTING_STATUS[d.status])}</td></tr>`)}</tbody></table></div></section>`}`,
    mount(root) { mountRequests(root, reload); },
  };
}

const HOUR = 36e5;

export function giveFood({ user, go }) {
  if (!user.canTransact) return { title: 'List food', html: html`<h1 tabindex="-1">List food</h1>${verificationNotice(user)}` };
  const option = (value, name, text, checked) => html`<label class="type"><input type="radio" name="foodType" value="${value}" ${checked && html`checked`}><span>${FOOD_ART[value]}<span><strong>${name}</strong>${text}</span></span></label>`;
  return {
    title: 'List food',
    html: html`<div class="medium"><h1 tabindex="-1">List food</h1>
      <form class="card form" id="give">
        <fieldset class="types"><legend>What kind of food is it?</legend>
          ${option('COOKED', 'Cooked meal', 'Safe for 4 hours, or 24 if refrigerated', true)}
          ${option('PRODUCE', 'Fruit and vegetables', 'Safe for 3 days')}
          ${option('PACKAGED', 'Packaged food', 'Safe until its best-before date')}</fieldset>
        ${field('title', 'What is it?', { wide: true, hint: 'For example: Vegetable pulao and raita', attrs: html`required maxlength="100"` })}
        ${field('servings', 'Servings', { type: 'number', hint: `One serving feeds one person. Your limit is ${num(user.maxServings)}.`, attrs: html`required min="1" max="${user.maxServings}" inputmode="numeric"` })}
        ${field('diet', 'Diet', { value: 'VEG', options: [['VEG', 'Veg'], ['VEGAN', 'Vegan'], ['EGG', 'Contains egg'], ['NON_VEG', 'Non-veg']] })}
        ${field('storage', 'How is it stored?', { options: [['ROOM_TEMPERATURE', 'At room temperature'], ['REFRIGERATED', 'Refrigerated since cooking']] })}
        ${field('preparedAt', 'Cooked at', { type: 'datetime-local', attrs: html`required` })}
        ${field('bestBefore', 'Best before', { type: 'date', attrs: html`required` })}
        ${field('pickupBy', 'Pick up by', { type: 'datetime-local', attrs: html`required` })}
        ${field('allergens', 'Allergens', { hint: 'Optional. For example: milk, nuts, wheat', attrs: html`maxlength="200"` })}
        ${field('description', 'Notes for the recipient', { type: 'textarea', wide: true, hint: 'Optional. Packing, vessels, where to park.', attrs: html`maxlength="500"` })}
        ${contactFields(user)}
        ${formError}
        <div class="actions"><button class="btn" type="submit">List this food</button><a class="btn btn-plain" href="#/">Cancel</a></div>
      </form></div>`,
    mount(root) {
      const form = root.querySelector('#give');
      const input = form.elements;
      const box = (name) => input[name].closest('.field');
      const toggle = (name, visible) => { box(name).hidden = !visible; input[name].disabled = !visible; };
      let pickupTouched = false;
      input.preparedAt.value = localInput(new Date());

      // Shows the limit as you type. The server applies the same limits and has the final say.
      const update = () => {
        const type = input.foodType.value;
        toggle('storage', type === 'COOKED');
        toggle('preparedAt', type !== 'PACKAGED');
        toggle('bestBefore', type === 'PACKAGED');
        box('preparedAt').querySelector('label').textContent = type === 'COOKED' ? 'Cooked at' : 'Harvested or bought at';
        const now = Date.now();
        input.preparedAt.max = localInput(new Date(now));
        const hours = type === 'PRODUCE' ? 72 : input.storage.value === 'REFRIGERATED' ? 24 : 4;
        const source = type === 'PACKAGED' ? (input.bestBefore.value && `${input.bestBefore.value}T23:59`) : input.preparedAt.value;
        const limit = source ? new Date(source).getTime() + (type === 'PACKAGED' ? 0 : hours * HOUR) : null;
        const hint = box('pickupBy').querySelector('.hint');
        if (!limit) hint.textContent = 'Enter the best-before date first.';
        else if (limit < now + HOUR / 2) hint.textContent = 'This food is past, or too close to, its safe limit, so it can’t be listed.';
        else hint.textContent = `Safe until ${when(limit)}.`;
        if (!pickupTouched) {
          const usual = { COOKED: 3, PRODUCE: 24, PACKAGED: 168 }[type] * HOUR;
          input.pickupBy.value = localInput(new Date(Math.min(now + usual, limit ?? Infinity)));
        }
      };
      input.pickupBy.addEventListener('input', () => { pickupTouched = true; });
      form.addEventListener('input', update);
      update();

      onSubmit(form, async (v) => {
        const iso = (value) => (value ? new Date(value).toISOString() : null);
        const created = await post('/donor/donations', {
          ...v, servings: Number(v.servings), preparedAt: iso(v.preparedAt), pickupBy: iso(v.pickupBy),
          bestBefore: iso(v.bestBefore && `${v.bestBefore}T23:59`),
        });
        toast('Listed. Recipients in your city have been told.');
        go(`#/listing/${created.id}`);
      });
    },
  };
}
