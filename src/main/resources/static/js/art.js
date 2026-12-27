import { html } from './html.js';

// Flat illustrations in the app's own colours. They are decoration: the text beside them carries the meaning.
const art = (body, box = '0 0 96 96') => html`<svg class="art" viewBox="${box}" aria-hidden="true">${body}</svg>`;

const windows = (xs, ys, fill = '#f4b41a') => ys.map((y) => xs.map((x) => html`<rect x="${x}" y="${y}" width="8" height="9" rx="1.5" fill="${fill}"/>`));

export const ROLE_ART = {
  HOTEL: art(html`<rect x="20" y="14" width="56" height="74" rx="4" fill="#4b1d5c"/><rect x="14" y="10" width="68" height="8" rx="3" fill="#2c0f38"/>
    ${windows([28, 44, 60], [26, 41])}<path d="M16 58h64l5 13H11z" fill="#f4b41a"/><path d="M27 58h11l-2 13H22zM48 58h11l2 13H48z" fill="#fff"/>
    <rect x="39" y="71" width="18" height="17" fill="#fdf0cc"/><path d="M48 71v17" stroke="#8f6500" stroke-width="1.5"/><path d="M6 88h84" stroke="#8a979b" stroke-width="3" stroke-linecap="round"/>`),
  RESTAURANT: art(html`<rect x="14" y="36" width="68" height="52" rx="3" fill="#fff"/><path d="M12 18h72l6 20H6z" fill="#4b1d5c"/><path d="M26 18h14l-2 20H22zM56 18h14l4 20H58z" fill="#f4b41a"/>
    <path d="M6 38a8.4 7 0 0 0 16 0 8.4 7 0 0 0 17 0 8.4 7 0 0 0 17 0 8.4 7 0 0 0 17 0 8.4 7 0 0 0 17 0z" fill="#2c0f38"/>
    <rect x="22" y="54" width="30" height="20" rx="2" fill="#4b1d5c"/><circle cx="37" cy="64" r="6" fill="#fff"/><circle cx="37" cy="64" r="3" fill="#f4b41a"/><rect x="60" y="53" width="15" height="35" fill="#1c6b45"/><circle cx="71" cy="71" r="1.6" fill="#f4b41a"/><path d="M6 88h84" stroke="#8a979b" stroke-width="3" stroke-linecap="round"/>`),
  INDIVIDUAL_DONOR: art(html`<circle cx="48" cy="24" r="14" fill="#a8683f"/><path d="M33 25c-2-20 32-20 30 0-6-3-9-7-11-10-4 6-12 9-19 10z" fill="#2c0f38"/><path d="M20 88c0-28 10-42 28-42s28 14 28 42z" fill="#1c6b45"/><path d="M40 45h16l-8 10z" fill="#a8683f"/>
    <path d="M26 66h44c0 13-9 19-22 19s-22-6-22-19z" fill="#f4b41a"/><ellipse cx="48" cy="66" rx="22" ry="5" fill="#fff"/><circle cx="25" cy="70" r="5" fill="#a8683f"/><circle cx="71" cy="70" r="5" fill="#a8683f"/>`),
  NGO: art(html`<path d="M10 44 48 14l38 30v44H10z" fill="#1c6b45"/><path d="M4 48 48 12l44 36" fill="none" stroke="#14452f" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>
    <path d="M48 58c-14-9-13-20-6-21 4 0 5 3 6 5 1-2 2-5 6-5 7 1 8 12-6 21z" fill="#f4b41a"/>
    <g fill="#dff0e5"><circle cx="28" cy="68" r="6"/><path d="M18 88c0-9 4-13 10-13s10 4 10 13z"/><circle cx="68" cy="68" r="6"/><path d="M58 88c0-9 4-13 10-13s10 4 10 13z"/></g><g fill="#fff"><circle cx="48" cy="67" r="6.5"/><path d="M37 88c0-9 4-13 11-13s11 4 11 13z"/></g><path d="M4 88h88" stroke="#8a979b" stroke-width="3" stroke-linecap="round"/>`),
  INDIVIDUAL_RECIPIENT: art(html`<g><circle cx="27" cy="34" r="10" fill="#8f5835"/><path d="M17 33c-1-15 21-15 20 0-7 0-12-3-14-5-1 3-3 4-6 5z" fill="#2c0f38"/><path d="M10 82c0-24 6-36 17-36s17 12 17 36z" fill="#4b1d5c"/></g>
    <g><circle cx="69" cy="34" r="10" fill="#a8683f"/><path d="M58 46c-3-26 25-26 22 0-3-2-4-8-4-12-5 0-10-2-12-4-2 6-3 13-6 16z" fill="#2c0f38"/><path d="M52 82c0-24 6-36 17-36s17 12 17 36z" fill="#b32d1b"/></g>
    <g><circle cx="48" cy="55" r="8" fill="#a8683f"/><path d="M40 54c0-12 16-12 16 0-5 0-9-2-11-4-1 2-3 4-5 4z" fill="#2c0f38"/><path d="M35 86c0-15 5-21 13-21s13 6 13 21z" fill="#f4b41a"/></g><path d="M4 87h88" stroke="#8a979b" stroke-width="3" stroke-linecap="round"/>`),
  ADMIN: art(html`<rect x="18" y="14" width="52" height="74" rx="6" fill="#4b1d5c"/><rect x="25" y="23" width="38" height="57" rx="2" fill="#fff"/><rect x="33" y="8" width="22" height="13" rx="4" fill="#f4b41a"/>
    <g stroke="#1c6b45" stroke-width="3.5" fill="none" stroke-linecap="round" stroke-linejoin="round"><path d="M30 35l3 3 6-6M30 50l3 3 6-6"/></g><g stroke="#b9a9c0" stroke-width="3.5" stroke-linecap="round"><path d="M44 36h13M44 51h13M31 66h12"/></g>
    <path d="M69 48c6 4 11 5 17 5 0 17-5 28-17 35-12-7-17-18-17-35 6 0 11-1 17-5z" fill="#1c6b45"/><path d="M61 68l6 6 11-12" fill="none" stroke="#fff" stroke-width="4.5" stroke-linecap="round" stroke-linejoin="round"/>`),
};
ROLE_ART.FAMILY = ROLE_ART.INDIVIDUAL_RECIPIENT;

export const FOOD_ART = {
  COOKED: art(html`<g class="steam" fill="none" stroke="#b9a9c0" stroke-width="3.5" stroke-linecap="round"><path d="M34 32c-5-6 5-9 0-16"/><path d="M48 28c-5-6 5-9 0-16"/><path d="M62 32c-5-6 5-9 0-16"/></g>
    <path d="M14 50c3-14 17-14 20-9 5-7 22-8 27 1 7-5 19-2 21 8z" fill="#fff"/><g fill="#f4b41a"><circle cx="31" cy="46" r="3"/><circle cx="60" cy="47" r="3"/></g><g fill="#1c6b45"><circle cx="45" cy="43" r="3"/><circle cx="71" cy="46" r="2.5"/></g><circle cx="22" cy="48" r="2.5" fill="#b32d1b"/>
    <path d="M8 50h80c0 22-15 34-40 34S8 72 8 50z" fill="#4b1d5c"/><path d="M8 50h80l-1 8H9z" fill="#643078"/><rect x="33" y="82" width="30" height="6" rx="3" fill="#2c0f38"/>`),
  PRODUCE: art(html`<path d="M22 14c0 30 13 45 38 47 5-1 6-6 2-8-19-4-28-18-31-39-2-4-9-4-9 0z" fill="#f4b41a"/><path d="M35 11c2 26 12 38 36 40 4-2 4-7 0-8-16-3-24-13-27-32-2-4-9-4-9 0z" fill="#ffd056"/><rect x="27" y="6" width="13" height="8" rx="2" fill="#6b4a00"/>
    <circle cx="33" cy="67" r="20" fill="#b32d1b"/><path d="M33 49c-6-4-11-1-13 2 6 0 9 2 13 6 4-4 7-6 13-6-2-3-7-6-13-2z" fill="#1c6b45"/><circle cx="66" cy="70" r="17" fill="#4d9b52"/><path d="M66 55c0-8 5-11 12-11 0 8-5 11-12 11z" fill="#1c6b45"/><circle cx="60" cy="64" r="4" fill="#79bd76"/>`),
  PACKAGED: art(html`<path d="M12 26l5-6 5 6 5-6 5 6 5-6 5 6 5-6 5 6v56H12z" fill="#f4b41a"/><rect x="12" y="38" width="40" height="28" fill="#4b1d5c"/><circle cx="32" cy="52" r="9" fill="#fff"/><path d="M27 52c4 6 8 4 10-3-5-2-9-1-10 3z" fill="#1c6b45"/>
    <rect x="46" y="44" width="40" height="42" rx="3" fill="#c98a52"/><path d="M46 47a3 3 0 0 1 3-3h34a3 3 0 0 1 3 3v9H46z" fill="#a96d39"/><rect x="60" y="44" width="12" height="18" fill="#fdf0cc"/><path d="M53 76h12" stroke="#7a4b22" stroke-width="3" stroke-linecap="round"/><path d="M6 87h84" stroke="#8a979b" stroke-width="3" stroke-linecap="round"/>`),
};

const phone = (screen) => html`<rect x="38" y="8" width="64" height="112" rx="11" fill="#2c0f38"/><rect x="43" y="15" width="54" height="98" rx="6" fill="#fff"/>${screen}`;
export const STEP_ART = [
  art(html`${phone(html`<path d="M52 47h36c0 11-7 17-18 17s-18-6-18-17z" fill="#4b1d5c"/><path d="M54 47c3-10 11-8 14-5 5-6 15-3 18 5z" fill="#fdf0cc"/><g class="steam" fill="none" stroke="#b9a9c0" stroke-width="2.5" stroke-linecap="round"><path d="M64 33c-3-4 3-6 0-10M76 33c-3-4 3-6 0-10"/></g><path d="M51 74h38M51 82h25" stroke="#dce2e3" stroke-width="4" stroke-linecap="round"/><rect x="51" y="92" width="38" height="13" rx="4" fill="#f4b41a"/>`)}`, '0 0 140 126'),
  art(html`<g fill="none" stroke="#f4b41a" stroke-width="5" stroke-linecap="round"><path d="M28 44a38 38 0 0 1 12-20M112 44a38 38 0 0 0-12-20M14 42a54 54 0 0 1 16-30M126 42a54 54 0 0 0-16-30"/></g><g class="ring"><path d="M40 84c8-8 8-14 8-28a22 22 0 0 1 44 0c0 14 0 20 8 28z" fill="#4b1d5c"/><path d="M34 84h72" stroke="#2c0f38" stroke-width="8" stroke-linecap="round"/><circle cx="70" cy="30" r="6" fill="#2c0f38"/><path d="M58 92a12 12 0 0 0 24 0z" fill="#f4b41a"/></g><circle cx="98" cy="50" r="13" fill="#b32d1b"/><path d="M98 43v14" stroke="#fff" stroke-width="4" stroke-linecap="round"/>`, '0 0 140 126'),
  art(html`<g transform="rotate(-6 70 63)"><path d="M12 32h116v18a13 13 0 0 0 0 26v18H12V76a13 13 0 0 0 0-26z" fill="#4b1d5c"/><path d="M92 36v54" stroke="#fff" stroke-width="2.5" stroke-dasharray="5 5" opacity=".6"/><text x="58" y="70" text-anchor="middle" font-size="18" font-weight="700" fill="#f4b41a">482 915</text><path d="M102 63l6 6 10-12" fill="none" stroke="#fff" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/></g>`, '0 0 140 126'),
  art(html`<path d="M52 34V24a9 9 0 0 1 9-9h18a9 9 0 0 1 9 9v10" fill="none" stroke="#8a979b" stroke-width="5"/><g fill="#f4b41a"><rect x="42" y="33" width="56" height="18" rx="5"/><rect x="42" y="54" width="56" height="18" rx="5"/><rect x="42" y="75" width="56" height="18" rx="5"/></g><path d="M42 40h56M42 61h56M42 82h56" stroke="#c98d00" stroke-width="2"/>
    <path d="M4 92c14-6 22-3 34 6h24c7 0 7 9 0 9H44h34l28-14c8-4 13 4 7 9l-30 20H34L4 118z" fill="#a8683f"/>`, '0 0 140 126'),
];

/** The evening street at the foot of the landing page. The auto carries the food from the hotel to the shelter. */
export const street = html`<div class="street" aria-hidden="true"><svg viewBox="0 0 1200 170" preserveAspectRatio="xMidYMax slice">
  <g fill="#3b1649"><path d="M0 170V96h70V70h64v40h54V84h70v86zM300 170V88h60V60h50v110zM430 170V100h84v70zM560 170V76h56v94zM640 170v-62h80V80h48v90zM810 170V94h70v76zM905 170V66h52v40h66v64zM1050 170v-58h70V86h80v84z"/></g>
  <g fill="#54306a">${[20, 44, 86, 108, 206, 230, 312, 336, 376, 446, 480, 576, 596, 656, 690, 738, 826, 854, 920, 938, 976, 1066, 1140, 1168].map((x, i) => html`<rect x="${x}" y="${114 + (i % 3) * 12}" width="8" height="8" rx="1"/>`)}</g>
  <g transform="translate(120 60)"><rect width="110" height="98" rx="4" fill="#64307a"/><rect x="-7" y="-6" width="124" height="10" rx="4" fill="#7d4394"/>${[14, 40, 66, 88].map((x, i) => [14, 34].map((y) => html`<rect class="lamp" style="animation-delay:${i * 1.3 + y / 20}s" x="${x}" y="${y}" width="11" height="12" rx="2" fill="#f4b41a"/>`))}<path d="M-6 58h122l6 15H-12z" fill="#f4b41a"/><path d="M12 58h20l-3 15H7zM52 58h18l1 15H50zM92 58h20l5 15H95z" fill="#fff"/><rect x="44" y="73" width="22" height="25" fill="#fdf0cc"/></g>
  <g transform="translate(960 70)"><path d="M0 38 58 0l58 38v50H0z" fill="#1c6b45"/><path d="M-8 42 58-3l66 45" fill="none" stroke="#2d8a5c" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/><path d="M58 46c-11-7-10-16-5-17 3 0 4 3 5 4 1-1 2-4 5-4 5 1 6 10-5 17z" fill="#f4b41a"/><rect x="46" y="56" width="24" height="32" rx="2" fill="#fdf0cc"/><rect class="lamp" x="16" y="52" width="16" height="16" rx="2" fill="#f4b41a"/><rect class="lamp" style="animation-delay:2s" x="84" y="52" width="16" height="16" rx="2" fill="#f4b41a"/></g>
  <g fill="#1c6b45">${[[290, 104, 22], [520, 110, 18], [780, 104, 23], [1130, 108, 20]].map(([x, y, r]) => html`<circle cx="${x}" cy="${y}" r="${r}"/><circle cx="${x + 15}" cy="${y + 10}" r="${r * 0.75}"/><circle cx="${x - 14}" cy="${y + 11}" r="${r * 0.72}"/><rect x="${x - 3}" y="${y}" width="6" height="54" fill="#6b4a2a"/>`)}</g>
  <rect y="156" width="1200" height="14" fill="#1d0826"/><path d="M0 163h1200" stroke="#54306a" stroke-width="2" stroke-dasharray="26 20"/>
  <g class="auto"><g transform="translate(0 106)"><path d="M8 42V22C10 6 20 2 34 2h28c14 0 22 12 26 26l6 4v14H8z" fill="#1c6b45"/><path d="M8 20C11 5 20 0 34 0h28c12 0 19 8 24 20z" fill="#f4b41a"/><path d="M62 20h22l5 12H62z" fill="#dff0e5"/><rect x="20" y="22" width="34" height="16" rx="2" fill="#2c0f38"/><g fill="#f4b41a"><rect x="29" y="24" width="15" height="4" rx="1"/><rect x="29" y="29" width="15" height="4" rx="1"/><rect x="29" y="34" width="15" height="4" rx="1"/></g><circle class="wheel" cx="24" cy="47" r="8" fill="#111" stroke="#8a979b" stroke-width="3"/><circle cx="78" cy="47" r="8" fill="#111" stroke="#8a979b" stroke-width="3"/><circle cx="94" cy="35" r="3" fill="#fff3cf"/></g></g>
</svg></div>`;
