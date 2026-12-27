import { html } from '../html.js';
import { get, post } from '../api.js';
import { num, when, shortDate, FOOD, LISTING_STATUS } from '../format.js';
import { badge, banner, impactPanel, onAction, confirmAction, toast } from '../components.js';

const isWaiting = (u) => u.active && u.verified === false;

function mountUsers(root, reload) {
  onAction(root, {
    verify: async ({ id, name }) => { await post(`/admin/users/${id}/verified`, { value: true }); toast(`${name} is verified.`); await reload(); },
    unverify: async ({ id, name }) => {
      if (!await confirmAction(`Withdraw verification of ${name}?`, 'Their open listings and requests will be closed.', 'Withdraw verification')) return;
      await post(`/admin/users/${id}/verified`, { value: false }); toast('Verification withdrawn.'); await reload();
    },
    suspend: async ({ id, name }) => {
      if (!await confirmAction(`Suspend ${name}?`, 'They will be signed out, and their open listings and requests will be closed.', 'Suspend account')) return;
      await post(`/admin/users/${id}/active`, { value: false }); toast(`${name} is suspended.`); await reload();
    },
    restore: async ({ id, name }) => { await post(`/admin/users/${id}/active`, { value: true }); toast(`${name} is active again.`); await reload(); },
    remove: async ({ id }) => {
      if (!await confirmAction('Remove this listing?', 'Open requests will be cancelled, and the donor and recipients will be told.', 'Remove listing')) return;
      await post(`/admin/donations/${id}/cancel`); toast('Listing removed.'); await reload();
    },
  });
}

export async function adminHome({ user, reload }) {
  const [summary, users] = await Promise.all([get('/admin/summary'), get('/admin/users')]);
  const waiting = users.filter(isWaiting);
  const figures = [['Donors', summary.donors], ['Recipients', summary.recipients], ['Open listings', summary.openListings], ['Awaiting review', summary.awaitingReview]];
  return {
    title: 'Overview',
    live: true,
    html: html`${banner(user, 'Overview', waiting.length ? `${num(waiting.length)} ${waiting.length === 1 ? 'organisation is' : 'organisations are'} waiting to be verified.` : 'Everything has been reviewed.')}
      <dl class="figures">${figures.map(([k, v]) => html`<div><dt>${k}</dt><dd data-count="${v}">${num(v)}</dd></div>`)}</dl>
      <section><h2>Organisations to verify</h2>${waiting.length ? html`<ul class="rows">${waiting.map((u) => html`<li class="card row">
        <div><h3>${u.name} <span class="soft">${u.accountLabel}</span></h3><p>${u.registrationLabel}: <strong>${u.registrationNumber}</strong></p>
          <p class="muted">${u.address}, ${u.area}, ${u.city}. ${u.phone}, ${u.email}</p></div>
        <div class="actions"><button class="btn" data-act="verify" data-id="${u.id}" data-name="${u.name}">Verify</button><button class="btn btn-plain" data-act="suspend" data-id="${u.id}" data-name="${u.name}">Suspend</button></div></li>`)}</ul>`
        : html`<p class="muted">Everyone has been reviewed.</p>`}</section>
      ${impactPanel(summary.impact, 'Platform impact', 'shared')}`,
    mount(root) { mountUsers(root, reload); },
  };
}

export async function adminUsers({ reload }) {
  const users = await get('/admin/users');
  const state = (u) => (!u.active ? ['Suspended', 'off'] : isWaiting(u) ? ['Awaiting review', 'wait'] : ['Active', 'good']);
  return {
    title: 'Users',
    html: html`<h1 tabindex="-1">Users</h1><div class="scroll"><table><thead><tr><th>Name</th><th>Type</th><th>Contact</th><th>Area</th><th>Joined</th><th>Status</th><th><span class="sr">Actions</span></th></tr></thead>
      <tbody>${users.map((u) => html`<tr><td><strong>${u.name}</strong></td><td>${u.accountLabel}</td><td>${u.email}<br><span class="muted">${u.phone}</span></td><td>${u.area}</td><td class="nowrap">${shortDate(u.createdAt)}</td><td>${badge(state(u))}</td>
        <td class="cell-actions">${u.role !== 'ADMIN' && html`
          ${isWaiting(u) && html`<button class="btn btn-small" data-act="verify" data-id="${u.id}" data-name="${u.name}">Verify</button>`}
          ${u.active && u.verified && html`<button class="btn btn-plain btn-small" data-act="unverify" data-id="${u.id}" data-name="${u.name}">Unverify</button>`}
          <button class="btn btn-plain btn-small" data-act="${u.active ? 'suspend' : 'restore'}" data-id="${u.id}" data-name="${u.name}">${u.active ? 'Suspend' : 'Restore'}</button>`}</td></tr>`)}</tbody></table></div>`,
    mount(root) { mountUsers(root, reload); },
  };
}

export async function adminListings({ reload }) {
  const listings = await get('/admin/donations');
  return {
    title: 'Listings',
    html: html`<h1 tabindex="-1">Listings</h1><div class="scroll"><table><thead><tr><th>Food</th><th>Donor</th><th>Type</th><th>Pick up by</th><th class="n">Collected</th><th>Status</th><th><span class="sr">Actions</span></th></tr></thead>
      <tbody>${listings.map((d) => html`<tr><td><a href="#/listing/${d.id}">${d.title}</a></td><td>${d.donorName}</td><td>${FOOD[d.foodType]}</td><td>${when(d.pickupBy)}</td><td class="n">${num(d.collectedServings)} of ${num(d.totalServings)}</td><td>${badge(LISTING_STATUS[d.status])}</td>
        <td class="cell-actions">${['AVAILABLE', 'FULLY_RESERVED'].includes(d.status) && html`<button class="btn btn-plain btn-small" data-act="remove" data-id="${d.id}">Remove</button>`}</td></tr>`)}</tbody></table></div>`,
    mount(root) { mountUsers(root, reload); },
  };
}
