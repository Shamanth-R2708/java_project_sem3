import { html } from '../html.js';
import { get, post, put } from '../api.js';
import { when } from '../format.js';
import { field, contactFields, formError, onSubmit, onAction, toast, verificationNotice } from '../components.js';

export async function notifications({ user, setUnread }) {
  const { items } = await get('/notifications');
  if (items.some((n) => !n.read)) await post('/notifications/read');
  setUnread(0);
  return {
    title: 'Notifications',
    html: html`<div class="medium"><h1 tabindex="-1">Notifications</h1>${items.length
      ? html`<ul class="feed">${items.map((n) => html`<li class="${n.read ? '' : 'new'}"><p>${n.donationId ? html`<a href="#/listing/${n.donationId}">${n.message}</a>` : n.message}</p><time datetime="${n.createdAt}">${when(n.createdAt)}</time></li>`)}</ul>`
      : html`<p class="muted">Nothing yet. ${user.role === 'RECIPIENT' ? 'You’ll hear when food is listed in your city.' : 'You’ll hear when someone requests your food.'}</p>`}</div>`,
  };
}

export function profile({ user, updateUser, signOut }) {
  return {
    title: 'Profile',
    html: html`<div class="medium"><h1 tabindex="-1">Profile</h1>${verificationNotice(user)}
      <p class="muted">${user.accountLabel} account, ${user.email}${user.registrationNumber ? html`. ${user.registrationLabel} ${user.registrationNumber}${user.verified ? ', verified' : ''}` : ''}</p>
      <form class="card form" id="contact"><h2 class="wide">Contact details</h2>
        ${field('name', 'Name', { value: user.name, attrs: html`required maxlength="100"` })}
        ${field('phone', 'Phone', { type: 'tel', value: user.phone, attrs: html`required` })}
        ${contactFields(user)}${formError}
        <div class="actions"><button class="btn" type="submit">Save details</button></div></form>
      <form class="card form" id="password"><h2 class="wide">Change password</h2>
        <input type="hidden" autocomplete="username" value="${user.email}">
        ${field('currentPassword', 'Current password', { type: 'password', attrs: html`required autocomplete="current-password"` })}
        ${field('newPassword', 'New password', { type: 'password', hint: '8 characters or more.', attrs: html`required minlength="8" maxlength="64" autocomplete="new-password"` })}
        ${formError}<div class="actions"><button class="btn" type="submit">Change password</button></div></form>
      <p><button class="btn btn-plain" data-act="out">Sign out</button></p></div>`,
    mount(root) {
      onSubmit(root.querySelector('#contact'), async (v) => { updateUser(await put('/account', v)); toast('Details saved.'); });
      const password = root.querySelector('#password');
      onSubmit(password, async (v) => { await post('/account/password', v); password.reset(); toast('Password changed.'); });
      onAction(root, { out: signOut });
    },
  };
}
