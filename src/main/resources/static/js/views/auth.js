import { html } from '../html.js';
import { post } from '../api.js';
import { ROLE_ART } from '../art.js';
import { field, contactFields, formError, onSubmit, onAction, confirmAction } from '../components.js';

const DEMO = [
  ['restaurant@oota.demo', 'Restaurant', 'Gives food', 'RESTAURANT'], ['hotel@oota.demo', 'Hotel', 'Gives food', 'HOTEL'],
  ['ngo@oota.demo', 'NGO', 'Collects food', 'NGO'],
  ['family@oota.demo', 'Family', 'Collects food', 'FAMILY'], ['admin@oota.demo', 'Admin', 'Verifies organisations', 'ADMIN'],
];

/** The sample accounts, also used by the switcher in the header. */
export const DEMO_PASSWORD = 'oota1234';
export { DEMO };

export function login({ demo, signIn }) {
  return {
    title: 'Sign in',
    html: html`<div class="login"><div class="login-side">
      <h1 tabindex="-1">Sign in</h1>
      <form class="card form" id="login">
        ${field('email', 'Email', { type: 'email', wide: true, attrs: html`required autocomplete="username"` })}
        ${field('password', 'Password', { type: 'password', wide: true, attrs: html`required autocomplete="current-password"` })}
        ${formError}
        <div class="actions"><button class="btn" type="submit">Sign in</button></div>
        <p class="wide">New here? <a href="#/register">Create an account</a></p>
      </form>
      </div><div class="login-side">
      <a class="sim-card" href="#/simulation"><div class="sim-card-art">${ROLE_ART.HOTEL}${ROLE_ART.NGO}${ROLE_ART.FAMILY}${ROLE_ART.ADMIN}</div>
        <div><h2>Simulation</h2><p>See the hotel, NGO, family and admin accounts work together on one screen, step by step. No sign-in needed.</p><span class="btn btn-sun">▶ Start the simulation</span></div></a>
      ${demo && html`<section class="demo"><h2>Try a sample account</h2><p class="muted">These are fictional and have listings ready to use. You can switch between them at any time from the header.</p>
        <div class="demo-list">${DEMO.map(([email, name, does, art]) => html`<button type="button" class="demo-btn" data-act="demo" data-email="${email}">${ROLE_ART[art]}<span><strong>${name}</strong>${does}</span></button>`)}</div></section>
      <section class="card row reset"><div><h2>Start from scratch</h2><p class="muted">Deletes every account, listing and alert, and opens the app as new.</p></div><button type="button" class="btn btn-danger" data-act="reset">Reset app</button></section>`}
    </div></div>`,
    mount(root) {
      onSubmit(root.querySelector('#login'), async (values) => signIn(await post('/auth/login', values)));
      onAction(root, {
        demo: async ({ email }) => signIn(await post('/auth/login', { email, password: DEMO_PASSWORD })),
        reset: async () => {
          if (!await confirmAction('Reset the app?', 'Every account you created, and all listings, requests and alerts, will be deleted for good. The sample accounts come back as new.', 'Reset app')) return;
          await post('/public/reset');
          location.replace('./'); // a full reload, so nothing old stays on screen
        },
      });
    },
  };
}

const TYPES = {
  RESTAURANT: ['give', 'Restaurant', 'Up to 500 servings per listing'],
  HOTEL: ['give', 'Hotel', 'Up to 2,000 servings per listing'],
  INDIVIDUAL_DONOR: ['give', 'Individual', 'Home cooking, groceries, produce'],
  NGO: ['receive', 'NGO', 'Shelters, kitchens, community groups'],
  INDIVIDUAL_RECIPIENT: ['receive', 'Individual or family', 'Food for your household'],
};

export function register({ demo, query, signIn }) {
  const first = query.get('as') === 'receive' ? 'NGO' : 'RESTAURANT';
  const group = (side, legend) => html`<fieldset class="types"><legend>${legend}</legend>${Object.entries(TYPES).filter(([, t]) => t[0] === side)
    .map(([value, [, name, text]]) => html`<label class="type"><input type="radio" name="accountType" value="${value}" ${value === first ? html`checked` : ''}><span>${ROLE_ART[value]}<span><strong>${name}</strong>${text}</span></span></label>`)}</fieldset>`;
  return {
    title: 'Create an account',
    html: html`<div class="medium">
      <h1 tabindex="-1">Create an account</h1>
      <form class="card form" id="register">
        ${demo && html`<p class="wide muted">This is a demonstration. Use made-up details, because other visitors can sign in as the sample admin and see them.</p>`}
        ${group('give', 'I want to give food as a')}
        ${group('receive', 'I want to receive food as a')}
        ${field('name', 'Name', { wide: true, attrs: html`required maxlength="100"` })}
        ${field('registrationNumber', 'Registration number', { attrs: html`maxlength="40"` })}
        ${field('peopleServed', 'People you feed', { type: 'number', attrs: html`min="1" inputmode="numeric"` })}
        ${field('phone', 'Phone', { type: 'tel', hint: 'Shared only when a request is accepted.', attrs: html`required autocomplete="tel"` })}
        ${contactFields()}
        ${field('email', 'Email', { type: 'email', attrs: html`required autocomplete="username"` })}
        ${field('password', 'Password', { type: 'password', hint: '8 characters or more.', attrs: html`required minlength="8" maxlength="64" autocomplete="new-password"` })}
        ${formError}
        <div class="actions"><button class="btn" type="submit">Create account</button></div>
        <p class="wide">Already registered? <a href="#/login">Sign in</a></p>
      </form></div>`,
    mount(root) {
      const form = root.querySelector('#register');
      const part = (name) => {
        const input = form.elements[name];
        const box = input.closest('.field');
        return { input, box, label: box.querySelector('label'), hint: box.querySelector('.hint') };
      };
      const show = (p, visible, label, hint) => {
        p.box.hidden = !visible;
        p.input.disabled = !visible;
        p.input.required = visible;
        if (visible) { p.label.textContent = label; p.hint.textContent = hint; }
      };
      const update = () => {
        const type = form.elements.accountType.value;
        const business = type === 'RESTAURANT' || type === 'HOTEL';
        const person = type.startsWith('INDIVIDUAL');
        part('name').label.textContent = person ? 'Your name' : 'Organisation name';
        show(part('registrationNumber'), !person, business ? 'FSSAI licence number' : 'NGO registration number',
          business ? '14 digits. An admin checks this before you can list food.' : 'An admin checks this before you can request food.');
        show(part('peopleServed'), type === 'NGO' || type === 'INDIVIDUAL_RECIPIENT',
          type === 'NGO' ? 'People you feed each day' : 'People in your household', 'Sets how much you can request at once.');
      };
      form.addEventListener('change', (e) => { if (e.target.name === 'accountType') update(); });
      update();
      onSubmit(form, async (values) => signIn(await post('/auth/register', {
        ...values, peopleServed: values.peopleServed ? Number(values.peopleServed) : null,
      })));
    },
  };
}
