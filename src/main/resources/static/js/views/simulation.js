import { html } from '../html.js';
import { get } from '../api.js';
import { num } from '../format.js';
import { icon } from '../components.js';
import { ROLE_ART } from '../art.js';

const clock = new Intl.DateTimeFormat('en-IN', { hour: 'numeric', minute: '2-digit' });
const calm = () => matchMedia('(prefers-reduced-motion: reduce)').matches;
const CELLS = 10; // the big tiffin has ten blocks, two to a tier

/** Collected blocks first, then reserved, then what is still open. */
function blocks(food) {
  const size = food.total / CELLS;
  const collected = Math.round(food.collected / size);
  const reserved = Math.round(food.reserved / size);
  return Array.from({ length: CELLS }, (_, i) => (i < collected ? 'collected' : i < collected + reserved ? 'reserved' : 'open'));
}

function foodView(food) {
  const cells = food ? blocks(food) : Array(CELLS).fill('none');
  const state = { AVAILABLE: 'Open', FULLY_RESERVED: 'Fully reserved', COMPLETED: 'Closed' }[food?.status];
  return html`<h2>${food ? food.title : 'No food listed yet'}</h2>
    <svg class="sim-tiffin" viewBox="0 0 220 236" role="img" aria-label="${food ? `${food.available} servings open, ${food.reserved} reserved, ${food.collected} collected` : 'An empty tiffin'}">
      <path d="M22 224V52a34 34 0 0 1 34-34h108a34 34 0 0 1 34 34v172" fill="none" stroke="#8a979b" stroke-width="8"/><rect x="82" y="8" width="56" height="18" rx="9" fill="#f4b41a"/>
      <path d="M38 52c0-13 24-18 72-18s72 5 72 18z" fill="#dce2e3"/>
      ${cells.map((c, i) => html`<rect class="cell cell-${c}" x="${36 + (i % 2) * 75}" y="${56 + Math.floor(i / 2) * 33}" width="73" height="29" rx="6"/>`)}
      <rect x="12" y="222" width="196" height="9" rx="4.5" fill="#8a979b"/></svg>
    ${food ? html`<dl class="sim-counts"><div class="open"><dt>Open</dt><dd>${num(food.available)}</dd></div><div class="reserved"><dt>Reserved</dt><dd>${num(food.reserved)}</dd></div><div class="collected"><dt>Collected</dt><dd>${num(food.collected)}</dd></div></dl>
      <p class="sim-limits">${state}. Pick up by ${clock.format(new Date(food.pickupBy))}, safe until ${clock.format(new Date(food.safeUntil))}</p>` : html`<p class="sim-limits">It fills when the hotel lists its lunch.</p>`}`;
}

function panelView(p, step) {
  const s = p.screen;
  const acting = step.actor === p.part;
  const alerted = step.notified.includes(p.part);
  return html`<section class="sim-panel ${acting ? 'acting' : ''} ${alerted ? 'alerted' : ''}" data-part="${p.part}" aria-label="${p.role}: ${p.name}">
    <header>${ROLE_ART[p.part]}<div><h2>${p.role}</h2><p>${p.name}</p></div><span class="chip chip-${p.badgeTone}">${p.badge}</span>
      <span class="sim-bell">${icon('bell')}${p.alerts.length > 0 && html`<b>${p.alerts.length}<span class="sr"> alerts</span></b>`}</span></header>
    <div class="sim-screen tone-${s.tone}"><div><strong>${s.heading}</strong><p>${s.detail}</p></div>
      ${s.code && html`<span class="sim-code">${s.code.slice(0, 3)} ${s.code.slice(3)}</span>`}
      ${s.action && html`<span class="sim-press">${s.action}</span>`}</div>
    <ul class="sim-alerts">${p.alerts.slice(0, 2).map((a) => html`<li class="${a.fresh ? 'fresh' : ''}">${icon('bell')}<span>${a.text}</span></li>`)}</ul>
  </section>`;
}

/** Long enough to read the text aloud at a normal pace. */
const readingTime = (step) => 2500 + `${step.title} ${step.text}`.split(' ').length * 270;

export async function simulation({ user }) {
  const { steps } = await get('/public/simulation');
  const chapters = [...new Set(steps.map((s) => s.chapter))];
  return {
    title: 'Simulation',
    bleed: true,
    html: html`<div class="sim">
      <div class="sim-top"><h1 tabindex="-1">Simulation: one afternoon on Oota</h1><p class="sim-clock">${icon('clock')}<strong></strong></p></div>
      <div class="sim-stage"></div>
      <div class="sim-caption"><div class="sim-story" aria-live="polite"></div><div class="sim-code-box"></div></div>
      <div class="sim-controls">
        <div class="actions"><button type="button" class="btn btn-ghost" data-go="back">Back</button><button type="button" class="btn btn-sun" data-go="play">Play</button><button type="button" class="btn btn-ghost" data-go="next">Next</button></div>
        <ol class="sim-chapters">${chapters.map((c) => html`<li style="flex-grow:${steps.filter((s) => s.chapter === c).length}"><span>${c}</span><div>${steps.map((s, i) => s.chapter === c && html`<button type="button" data-step="${i}" aria-label="Step ${i + 1}: ${s.title}"></button>`)}</div></li>`)}</ol>
        <div class="actions"><button type="button" class="btn btn-ghost" data-go="full">Full screen</button><a class="btn btn-ghost" href="${user ? '#/' : '#/login'}">Exit</a></div>
      </div></div>`,
    mount(root) {
      const sim = root.querySelector('.sim');
      const stage = root.querySelector('.sim-stage');
      const play = root.querySelector('[data-go=play]');
      let at = 0;
      let timer = null;
      let playing = false;

      function draw(direction = 1) {
        const step = steps[at];
        const panel = (part) => panelView(step.panels.find((p) => p.part === part), step);
        stage.innerHTML = html`<div class="sim-col">${panel('HOTEL')}${panel('ADMIN')}</div>
          <section class="sim-food" aria-label="The food">${foodView(step.food)}</section>
          <div class="sim-col">${panel('NGO')}${panel('FAMILY')}</div>`;
        root.querySelector('.sim-clock strong').textContent = clock.format(new Date(step.time));
        root.querySelector('.sim-story').innerHTML = html`<p class="sim-count">Step ${at + 1} of ${steps.length}</p><h2>${step.title}</h2><p>${step.text}</p>`;
        root.querySelector('.sim-code-box').innerHTML = html`<p>Java at work: <strong>${step.concept}</strong></p><pre>${step.code}</pre>`;
        sim.classList.toggle('refused', step.refused);
        sim.classList.toggle('finale', at === steps.length - 1);
        root.querySelectorAll('[data-step]').forEach((b, i) => {
          b.className = i < at ? 'done' : i === at ? 'now' : '';
          if (i === at) b.setAttribute('aria-current', 'step'); else b.removeAttribute('aria-current');
        });
        root.querySelector('[data-go=back]').disabled = at === 0;
        root.querySelector('[data-go=next]').disabled = at === steps.length - 1;
        if (direction > 0 && !calm()) animate(step, steps[at - 1]);
      }

      function animate(step, previous) {
        // Blocks that changed state pop one after another.
        if (step.food) {
          const before = previous?.food ? blocks(previous.food) : [];
          let order = 0;
          blocks(step.food).forEach((state, i) => {
            if (state === before[i]) return;
            stage.querySelectorAll('.cell')[i].animate(
              [{ transform: 'scale(.55)', opacity: 0.2 }, { transform: 'scale(1.08)', opacity: 1, offset: 0.7 }, { transform: 'scale(1)' }],
              { duration: 480, delay: 250 + order++ * 80, fill: 'backwards', easing: 'ease-out' });
          });
        }
        // Each alert flies from whoever caused it to the bell of whoever receives it.
        const box = stage.getBoundingClientRect();
        const centre = (el) => { const r = el.getBoundingClientRect(); return [r.left + r.width / 2 - box.left, r.top + r.height / 2 - box.top]; };
        for (const part of step.notified) {
          const bell = stage.querySelector(`[data-part=${part}] .sim-bell`);
          const source = stage.querySelector(step.actor && step.actor !== part ? `[data-part=${step.actor}]` : '.sim-food');
          if (!bell.getClientRects().length || !source.getClientRects().length) continue;
          const [x1, y1] = centre(source);
          const [x2, y2] = centre(bell);
          const flyer = document.createElement('span');
          flyer.className = 'sim-flyer';
          flyer.innerHTML = icon('bell');
          stage.append(flyer);
          const place = (x, y, scale) => `translate(${x}px, ${y}px) translate(-50%, -50%) scale(${scale})`;
          const flight = flyer.animate([
            { transform: place(x1, y1, 0.3), opacity: 0 }, { transform: place(x1, y1, 1.2), opacity: 1, offset: 0.2 },
            { transform: place((x1 + x2) / 2, Math.min(y1, y2) - 26, 1.3), offset: 0.6 }, { transform: place(x2, y2, 0.7), opacity: 1 },
          ], { duration: 1250, delay: 350, fill: 'both', easing: 'ease-in-out' });
          flight.onfinish = () => {
            flyer.remove();
            bell.animate([0, -20, 16, -10, 6, 0].map((d) => ({ transform: `rotate(${d}deg)` })), { duration: 600 });
          };
        }
      }

      function schedule() {
        clearTimeout(timer);
        if (playing) timer = setTimeout(() => { if (root.isConnected) go(at + 1); }, readingTime(steps[at]));
      }
      function setPlaying(value) {
        playing = value;
        play.textContent = playing ? 'Pause' : at === steps.length - 1 ? 'Play again' : 'Play';
        schedule();
      }
      function go(to) {
        const next = Math.max(0, Math.min(steps.length - 1, to));
        if (next !== at) { const direction = next - at; at = next; draw(direction); }
        setPlaying(playing && at < steps.length - 1);
      }
      const actions = {
        back: () => { playing = false; go(at - 1); },
        next: () => go(at + 1),
        play: () => {
          if (!playing && at === steps.length - 1) { at = 0; draw(); }
          setPlaying(!playing);
        },
        full: () => (document.fullscreenElement ? document.exitFullscreen() : sim.requestFullscreen?.().catch(() => {})),
      };
      sim.addEventListener('click', (event) => {
        const button = event.target.closest('button');
        if (button?.dataset.go) actions[button.dataset.go]();
        else if (button?.dataset.step) { playing = false; go(Number(button.dataset.step)); }
      });
      // Arrow keys and space work anywhere on the page, so a presenter's clicker works too.
      const listening = new AbortController();
      document.addEventListener('keydown', (event) => {
        if (!root.isConnected) { listening.abort(); return; }
        if (event.ctrlKey || event.metaKey || event.altKey) return;
        const action = { ArrowRight: 'next', PageDown: 'next', ArrowLeft: 'back', PageUp: 'back', ' ': 'play' }[event.key];
        if (!action || (event.key === ' ' && event.target.closest('button, a, summary'))) return;
        event.preventDefault();
        actions[action]();
      }, { signal: listening.signal });
      document.addEventListener('fullscreenchange', () => {
        const button = root.querySelector('[data-go=full]');
        if (button) button.textContent = document.fullscreenElement ? 'Leave full screen' : 'Full screen';
      }, { signal: listening.signal });
      draw();
    },
  };
}
