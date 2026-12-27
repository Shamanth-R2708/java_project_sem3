const number = new Intl.NumberFormat('en-IN');
const time = new Intl.DateTimeFormat('en-IN', { hour: 'numeric', minute: '2-digit' });
const day = new Intl.DateTimeFormat('en-IN', { day: 'numeric', month: 'short' });

export const num = (n) => number.format(n);
export const servings = (n) => `${num(n)} ${n === 1 ? 'serving' : 'servings'}`;
export const kg = (n) => (n >= 1000 ? `${number.format(Math.round(n / 100) / 10)} t` : `${number.format(Math.round(n))} kg`);
export const shortDate = (value) => day.format(new Date(value));

export function when(value) {
  const date = new Date(value);
  const today = new Date();
  const days = Math.round((new Date(date).setHours(0, 0, 0, 0) - new Date(today).setHours(0, 0, 0, 0)) / 864e5);
  const label = { '-1': 'yesterday', 0: 'today', 1: 'tomorrow' }[days] ?? day.format(date);
  return `${label}, ${time.format(date)}`;
}

export function timeLeft(value) {
  const minutes = Math.floor((new Date(value) - Date.now()) / 60000);
  if (minutes <= 0) return 'Closed';
  if (minutes < 60) return `${minutes} min left`;
  const hours = Math.floor(minutes / 60);
  if (hours < 48) return minutes % 60 && hours < 10 ? `${hours} h ${minutes % 60} min left` : `${hours} h left`;
  return `${Math.floor(hours / 24)} days left`;
}

/** Date -> the value a datetime-local input expects, in the user's own time zone. */
export function localInput(date) {
  return new Date(date.getTime() - date.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
}

export const FOOD = { COOKED: 'Cooked meal', PACKAGED: 'Packaged food', PRODUCE: 'Fruit and vegetables' };
export const DIET = { VEG: 'Veg', VEGAN: 'Vegan', EGG: 'Contains egg', NON_VEG: 'Non-veg' };
export const LISTING_STATUS = {
  AVAILABLE: ['Open', 'good'], FULLY_RESERVED: ['Fully reserved', 'wait'], COMPLETED: ['Completed', 'good'],
  EXPIRED: ['Expired', 'off'], CANCELLED: ['Withdrawn', 'off'],
};
export const REQUEST_STATUS = {
  PENDING: ['Waiting for the donor', 'wait'], ACCEPTED: ['Ready to collect', 'good'], COLLECTED: ['Collected', 'good'],
  DECLINED: ['Declined', 'off'], CANCELLED: ['Cancelled', 'off'], EXPIRED: ['Expired', 'off'],
};
