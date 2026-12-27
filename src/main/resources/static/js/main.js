import { html } from './html.js';
import { get, post } from './api.js';
import { timeLeft } from './format.js';
import { icon, toast, countUp } from './components.js';
import { ROLE_ART } from './art.js';
import { landing } from './views/landing.js';
import { simulation } from './views/simulation.js';
import { login, register, DEMO, DEMO_PASSWORD } from './views/auth.js';
import { donorHome, giveFood } from './views/donor.js';
import { browse, recipientRequests } from './views/recipient.js';
import { listing } from './views/listing.js';
import { adminHome, adminUsers, adminListings } from './views/admin.js';
import { notifications, profile } from './views/account.js';

const state = { user: null, unread: 0, demo: false, live: false, turn: 0 };
const main = document.getElementById('main');

// Each role has its own pages. A page not listed for a role sends the user home.
const SHARED = { '/listing': listing, '/notifications': notifications, '/profile': profile, '/about': landing, '/simulation': simulation };
const ROUTES = {
  GUEST: { '/': landing, '/login': login, '/register': register, '/simulation': simulation },
  DONOR: { ...SHARED, '/': donorHome, '/give': giveFood },
  RECIPIENT: { ...SHARED, '/': browse, '/requests': recipientRequests },
  ADMIN: { ...SHARED, '/': adminHome, '/admin/users': adminUsers, '/admin/listings': adminListings },
};
const NAV = {
  DONOR: [['/', 'Donations', 'list'], ['/give', 'List food', 'plus']],
  RECIPIENT: [['/', 'Find food', 'search'], ['/requests', 'Requests', 'bag']],
  ADMIN: [['/', 'Overview', 'chart'], ['/admin/users', 'Users', 'people'], ['/admin/listings', 'Listings', 'list']],
};

function parse() {
  const [path, query] = (location.hash.slice(1) || '/').split('?');
  const match = path.match(/^\/listing\/(\d+)$/);
  return { path: match ? '/listing' : path, id: match?.[1], query: new URLSearchParams(query) };
}

/** One click between sample accounts, so a demonstration needs only one window. */
const switcher = (user) => html`<details class="switch"><summary>Switch account</summary><div>${DEMO.map(([email, name, , art]) =>
  html`<button type="button" data-switch="${email}" ${email === user.email && html`disabled`}>${ROLE_ART[art]}${name}</button>`)}<a href="#/simulation">▶ Simulation</a></div></details>`;

function drawHeader(path) {
  // Keep an open switcher open when the header is only refreshed.
  if (document.querySelector('.switch[open]') && path === drawHeader.path) return;
  drawHeader.path = path;
  const { user, unread } = state;
  const item = (to, label, name, extra) => html`<a href="#${to}" ${path === to && html`aria-current="page"`}>${icon(name)}<span>${label}</span>${extra}</a>`;
  document.getElementById('header').innerHTML = html`<div class="wrap topbar">
    <a class="brand" href="#/" aria-label="Oota home"><span lang="kn" aria-hidden="true">ಊಟ</span>Oota</a>
    ${user ? html`<nav aria-label="Main">${NAV[user.role].map((n) => item(...n))}
        ${item('/notifications', 'Alerts', 'bell', unread > 0 && html`<b class="count">${unread > 99 ? '99+' : unread}<span class="sr"> unread</span></b>`)}
        ${item('/profile', 'Profile', 'user')}</nav>${state.demo && user.email.endsWith('@oota.demo') && switcher(user)}`
      : html`<div class="guest"><a href="#/login">Sign in</a><a class="btn btn-sun btn-small" href="#/register">Create account</a></div>`}
  </div>`;
}

document.getElementById('footer').innerHTML = html`<div class="wrap"><p><strong>Oota</strong>, a food donation management system for SDG 2: Zero Hunger.</p>
  <p>Impact figures are estimates: 0.42 kg per serving (WRAP) and 2.5 kg CO₂e per kg of food (FAO). <a href="#/about">How it works</a></p></div>`;

/** Draws the page for the current address. `keep` redraws in place without moving focus or scroll. */
async function show({ keep = false } = {}) {
  const turn = ++state.turn;
  const { path, id, query } = parse();
  const routes = ROUTES[state.user?.role ?? 'GUEST'];
  const view = routes[path];
  if (!view) {
    // Remember where a signed-out visitor was going.
    if (!state.user && path !== '/about') state.next = location.hash;
    location.replace(state.user || path === '/about' ? '#/' : '#/login');
    return;
  }
  if (!keep) drawHeader(path);
  const context = {
    ...state, id, query, signIn, signOut,
    go: (hash) => { location.hash = hash; },
    reload: () => show({ keep: true }),
    updateUser: (user) => { state.user = user; },
    setUnread: (n) => { state.unread = n; drawHeader(path); },
  };
  let page;
  try {
    page = await view(context);
  } catch (error) {
    if (turn !== state.turn || error.status === 401) return;
    if (keep) { toast(error.message, 'bad'); return; }
    page = { title: 'Problem', html: html`<h1 tabindex="-1">This page didn’t load</h1><p>${error.message}</p><p class="actions"><a class="btn" href="#/">Go to the home page</a></p>` };
  }
  if (turn !== state.turn) return; // The user has already moved on.
  // A fresh element drops the old page's event listeners with it.
  const root = document.createElement('div');
  root.className = page.bleed ? 'page' : 'page wrap';
  root.innerHTML = page.html;
  main.replaceChildren(root);
  page.mount?.(root);
  state.live = Boolean(page.live);
  document.title = `${page.title} | Oota`;
  root.classList.toggle('enter', !keep);
  if (!keep) {
    countUp(root);
    window.scrollTo(0, 0);
    if (state.drawn) root.querySelector('h1')?.focus({ preventScroll: true });
    state.drawn = true;
  }
}

function applySession(session) {
  state.user = session.user;
  state.unread = session.unread;
  state.demo = session.demo;
}

function signIn(session) {
  applySession(session);
  const next = state.next ?? '#/';
  state.next = null;
  if (location.hash === next) show();
  else location.hash = next;
}

async function signOut() {
  await post('/auth/logout');
  applySession(await get('/auth/session'));
  location.hash = '#/login';
}

/** Checks for news twice a minute. Lists refresh by themselves unless the user is busy typing. */
async function poll() {
  document.querySelectorAll('[data-until]').forEach((n) => { n.textContent = timeLeft(n.dataset.until); });
  if (!state.user || document.hidden) return;
  try {
    const session = await get('/auth/session');
    if (!session.user) { window.dispatchEvent(new Event('signed-out')); return; }
    const news = session.unread > state.unread;
    const verified = session.user.canTransact !== state.user.canTransact;
    applySession(session);
    drawHeader(parse().path);
    if (news) {
      const { items } = await get('/notifications');
      if (items[0]) toast(items[0].message);
    }
    const typing = document.activeElement?.matches('input, select, textarea') || document.querySelector('dialog')
      || [...main.querySelectorAll('input:not([type=search]):not([type=hidden]), textarea')].some((i) => i.type === 'radio' ? i.checked !== i.defaultChecked : i.value !== i.defaultValue);
    if ((news || verified) && state.live && !typing) await show({ keep: true });
  } catch { /* The next check will try again. */ }
}

document.getElementById('header').addEventListener('click', async (event) => {
  const button = event.target.closest('[data-switch]');
  if (!button) return;
  try {
    const session = await post('/auth/login', { email: button.dataset.switch, password: DEMO_PASSWORD });
    document.querySelector('.switch')?.removeAttribute('open');
    state.next = null;
    signIn(session);
    toast(`Now signed in as ${session.user.name}.`);
  } catch (error) {
    toast(error.message, 'bad');
  }
});
document.addEventListener('click', (event) => {
  if (!event.target.closest('.switch')) document.querySelector('.switch[open]')?.removeAttribute('open');
});
window.addEventListener('hashchange', () => show());
window.addEventListener('signed-out', () => {
  if (!state.user) return;
  state.user = null;
  state.unread = 0;
  toast('You’ve been signed out. Please sign in again.', 'bad');
  state.next = location.hash;
  if (location.hash === '#/login') show();
  else location.hash = '#/login';
});
document.getElementById('skip').addEventListener('click', () => main.querySelector('h1')?.focus());

try {
  applySession(await get('/auth/session'));
} catch (error) {
  toast(error.message, 'bad');
}
await show();
setInterval(poll, 30000);
