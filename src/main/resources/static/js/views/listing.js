import { html } from '../html.js';
import { get, post } from '../api.js';
import { servings, num, when, FOOD, LISTING_STATUS } from '../format.js';
import { FOOD_ART } from '../art.js';
import { badge, countdown, dietMark, tiffin, field, formError, onSubmit, toast, verificationNotice } from '../components.js';
import { requestRow, mountRequests } from './donor.js';
import { requestCard, mountRecipientRequests } from './recipient.js';

function details(d) {
  const rows = [
    ['From', html`${d.donorName}, ${d.donorType.toLowerCase()}${d.donorRating ? html` <span class="soft">rated ${d.donorRating.toFixed(1)} of 5</span>` : ''}`],
    [{ COOKED: 'Cooked', PRODUCE: 'Harvested or bought' }[d.foodType], when(d.preparedAt)],
    ['Safe until', when(d.safeUntil)],
    ['Pick up by', when(d.pickupBy)],
    ['Where', d.pickupAddress ? `${d.pickupAddress}, ${d.area}, ${d.city}` : html`${d.area}, ${d.city} <span class="soft">exact address after the donor accepts</span>`],
    ['Allergens', d.allergens || 'None mentioned by the donor'],
    ['Handling', d.handlingAdvice],
  ];
  return html`<dl class="facts">${rows.filter(([k]) => k).map(([k, v]) => html`<div><dt>${k}</dt><dd>${v}</dd></div>`)}</dl>`;
}

function requestForm(d, user) {
  const max = Math.min(d.availableServings, user.maxServings);
  return html`<form class="card form" id="ask"><h2 class="wide">Request this food</h2>
    ${field('servings', 'Servings', { type: 'number', wide: true, value: Math.min(max, user.peopleServed), hint: `You can ask for up to ${num(max)}.`, attrs: html`required min="1" max="${max}" inputmode="numeric"` })}
    ${field('message', 'Message to the donor', { type: 'textarea', wide: true, hint: 'Optional. When you can come, for example.', attrs: html`maxlength="300"` })}
    ${formError}<div class="actions"><button class="btn" type="submit">Send request</button></div></form>`;
}

export async function listing({ user, id, reload }) {
  const donor = user.role === 'DONOR';
  const [d, all] = await Promise.all([get(`/donations/${id}`), user.role === 'ADMIN' ? [] : get(`/${user.role.toLowerCase()}/requests`)]);
  const requests = all.filter((r) => r.donationId === d.id);
  const active = requests.find((r) => r.status === 'PENDING' || r.status === 'ACCEPTED');
  const open = d.status === 'AVAILABLE' && new Date(d.pickupBy) > new Date();
  const closed = !['AVAILABLE', 'FULLY_RESERVED'].includes(d.status);
  const back = { DONOR: ['#/', 'Your donations'], RECIPIENT: ['#/', 'Find food'], ADMIN: ['#/admin/listings', 'Listings'] }[user.role];

  let side = '';
  if (user.role === 'RECIPIENT') {
    if (active) side = html`<ul class="rows">${requestCard(active, false)}</ul>`;
    else if (!user.canTransact) side = verificationNotice(user);
    else if (open) side = requestForm(d, user);
    else if (requests.length) side = html`<ul class="rows">${requestCard(requests[0], false)}</ul>`;
    else side = html`<p class="notice">${closed ? 'This listing is closed.' : 'All servings are reserved. If someone cancels, it will open again.'}</p>`;
  } else if (donor) {
    side = html`<section><h2>Requests</h2>${requests.length ? html`<ul class="rows">${requests.map((r) => requestRow(r, false))}</ul>`
      : html`<p class="muted">${closed ? 'Nobody requested this food.' : 'No requests yet. You’ll get a notification when someone asks.'}</p>`}</section>
      ${!closed && html`<p><button class="btn btn-plain" data-act="withdraw" data-id="${d.id}">Withdraw listing</button></p>`}`;
  }

  return {
    title: d.title,
    live: true,
    html: html`<p class="back"><a href="${back[0]}">← ${back[1]}</a></p>
      <div class="split"><article><div class="food-hero art-${d.foodType}">${FOOD_ART[d.foodType]}</div>
        <p class="listing-top">${dietMark(d.diet)}<span>${FOOD[d.foodType]}</span>${badge(LISTING_STATUS[d.status])}</p>
        <h1 tabindex="-1">${d.title}</h1>
        <div class="meter">${tiffin(d.availableServings, d.totalServings)}<p><strong>${num(d.availableServings)}</strong> of ${servings(d.totalServings)} left${closed ? '' : html`<br>${countdown(d)}`}</p></div>
        ${d.description && html`<p class="lead">${d.description}</p>`}
        ${details(d)}</article>
        <aside>${side}</aside></div>`,
    mount(root) {
      if (donor) mountRequests(root, reload);
      else mountRecipientRequests(root, reload);
      const ask = root.querySelector('#ask');
      if (ask) onSubmit(ask, async (v) => {
        await post(`/recipient/donations/${d.id}/requests`, { servings: Number(v.servings), message: v.message || null });
        toast('Request sent. You’ll be told when the donor answers.');
        await reload();
      });
    },
  };
}
