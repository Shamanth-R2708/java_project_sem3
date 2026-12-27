import { html } from '../html.js';
import { get, post } from '../api.js';
import { servings, when, REQUEST_STATUS } from '../format.js';
import { badge, banner, listingCard, empty, impactPanel, icon, onAction, onSubmit, confirmAction, toast, verificationNotice } from '../components.js';

// Filters survive opening a listing and coming back.
const filters = { search: '', type: '', diet: '', city: '', sort: 'best' };

export async function browse({ user }) {
  const load = () => get(`/recipient/donations?${new URLSearchParams(Object.entries(filters).filter(([, v]) => v))}`);
  const list = await load();
  const select = (name, label, options) => html`<label class="filter"><span>${label}</span><select name="${name}">${options.map(([v, t]) => html`<option value="${v}" ${filters[name] === v && html`selected`}>${t}</option>`)}</select></label>`;
  const results = (items) => (items.length
    ? html`<p class="muted" role="status">${items.length} ${items.length === 1 ? 'listing' : 'listings'}</p><ul class="cards">${items.map((d) => listingCard(d, `#/listing/${d.id}`))}</ul>`
    : empty('No food matches', 'Try fewer filters, or check back soon. You’ll be notified when food is listed in your city.', html`<button class="btn btn-plain" data-act="clear">Clear filters</button>`));
  return {
    title: 'Find food',
    live: true,
    html: html`${banner(user, 'Find food', list.length ? `${user.name}, there is food you can request right now.` : `${user.name}, new listings will appear here.`)}${verificationNotice(user)}
      <form class="filters" id="filters">
        <label class="filter grow"><span>Search</span><span class="search">${icon('search')}<input type="search" name="search" value="${filters.search}" placeholder="Food, donor or area"></span></label>
        ${select('type', 'Food type', [['', 'All'], ['COOKED', 'Cooked meals'], ['PRODUCE', 'Fruit and vegetables'], ['PACKAGED', 'Packaged food']])}
        ${select('diet', 'Diet', [['', 'Any'], ['VEG', 'Veg'], ['VEGAN', 'Vegan'], ['EGG', 'Contains egg'], ['NON_VEG', 'Non-veg']])}
        ${select('city', 'City', [['', 'All cities'], [user.city, user.city]])}
        ${select('sort', 'Sort by', [['best', 'Best match for you'], ['soonest', 'Ending soonest'], ['servings', 'Most servings']])}
      </form>
      <div id="results">${results(list)}</div>`,
    mount(root) {
      const form = root.querySelector('#filters');
      let timer;
      let latest = 0;
      const refresh = async () => {
        Object.assign(filters, Object.fromEntries(new FormData(form)));
        const mine = ++latest;
        try {
          const items = await load();
          if (mine === latest) root.querySelector('#results').innerHTML = results(items);
        } catch (error) { toast(error.message, 'bad'); }
      };
      form.addEventListener('submit', (e) => { e.preventDefault(); refresh(); });
      form.addEventListener('input', () => { clearTimeout(timer); timer = setTimeout(refresh, 250); });
      onAction(root, { clear: () => {
        form.elements.search.value = '';
        for (const name of ['type', 'diet', 'city']) form.elements[name].value = '';
        return refresh();
      } });
    },
  };
}

/** A request as the recipient sees it. An accepted one is a pickup ticket. */
export function requestCard(r, showTitle = true) {
  const title = showTitle ? html`<h3><a href="#/listing/${r.donationId}">${r.donationTitle}</a></h3>` : html`<h3>Your request</h3>`;
  const cancel = html`<button class="btn btn-plain" data-act="cancel" data-id="${r.id}">Cancel request</button>`;
  if (r.status === 'ACCEPTED') {
    return html`<li class="card ticket"><div>${title}<p>${servings(r.servings)} from ${r.otherName}</p>
      <p><strong>${r.pickupAddress}</strong><br>Collect by ${when(r.pickupBy)}. Call <a href="tel:${r.otherPhone}">${r.otherPhone}</a>.</p>${cancel}</div>
      <div class="ticket-code"><span>Pickup code</span><strong aria-label="${r.pickupCode.split('').join(' ')}">${r.pickupCode.slice(0, 3)} ${r.pickupCode.slice(3)}</strong><span>Read this out to the donor when you collect.</span></div></li>`;
  }
  return html`<li class="card row"><div>${title}<p class="muted">${servings(r.servings)} from ${r.otherName}, ${when(r.collectedAt ?? r.createdAt)}</p>
      ${r.status === 'COLLECTED' && (r.rating ? html`<p class="muted">You rated this ${r.rating} out of 5.</p>`
        : html`<form class="rate" data-id="${r.id}"><fieldset><legend>How was the food?</legend><div class="stars">${[5, 4, 3, 2, 1].map((n) =>
          html`<input type="radio" name="rating" id="r${r.id}-${n}" value="${n}" required><label for="r${r.id}-${n}"><span class="sr">${n} out of 5</span><span aria-hidden="true">★</span></label>`)}</div></fieldset>
          <label class="sr" for="fb-${r.id}">Comment (optional)</label><input id="fb-${r.id}" name="feedback" maxlength="300" placeholder="Comment (optional)"><button class="btn btn-plain" type="submit">Send</button>
          <p class="form-error" role="alert" hidden></p></form>`)}</div>
    <div class="row-end">${badge(REQUEST_STATUS[r.status])}${r.status === 'PENDING' && cancel}</div></li>`;
}

export function mountRecipientRequests(root, reload) {
  onAction(root, {
    cancel: async ({ id }) => {
      if (!await confirmAction('Cancel this request?', 'The servings will go back to the listing for someone else.', 'Cancel request')) return;
      await post(`/recipient/requests/${id}/cancel`);
      toast('Request cancelled.');
      await reload();
    },
  });
  root.querySelectorAll('.rate').forEach((form) => onSubmit(form, async ({ rating, feedback }) => {
    await post(`/recipient/requests/${form.dataset.id}/rating`, { rating: Number(rating), feedback: feedback || null });
    toast('Thanks. The donor will see your rating.');
    await reload();
  }));
}

export async function recipientRequests({ user, reload }) {
  const [requests, impact] = await Promise.all([get('/recipient/requests'), get('/recipient/impact')]);
  const active = requests.filter((r) => r.status === 'ACCEPTED' || r.status === 'PENDING')
    .sort((a, b) => a.status.localeCompare(b.status));
  const past = requests.filter((r) => !active.includes(r));
  return {
    title: 'Your requests',
    live: true,
    html: html`${banner(user, 'Your requests', active.some((r) => r.status === 'ACCEPTED') ? 'You have food to collect. Your pickup code is below.' : 'Pickup codes appear here when a donor accepts.')}
      <section><h2>Open</h2>${active.length ? html`<ul class="rows">${active.map((r) => requestCard(r))}</ul>`
        : empty('No open requests', 'Find a listing and ask for the servings you need.', html`<a class="btn" href="#/">Find food</a>`)}</section>
      ${impactPanel(impact, 'Food you’ve received', 'received')}
      ${past.length > 0 && html`<section><h2>Past requests</h2><ul class="rows">${past.map((r) => requestCard(r))}</ul></section>`}`,
    mount(root) { mountRecipientRequests(root, reload); },
  };
}
