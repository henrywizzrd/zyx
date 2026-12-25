// The music notes of the Code player: quarter, eighth, two eighths and two sixteenths, drawn as filled shapes round their
// own middle, about 28 units tall. Heads and stems are separate shapes: in one path they would cut holes in each other.
const head = (x: number, y: number, rx: number, ry: number) => {
  const a = rx * 0.927, b = rx * 0.375; // the head leans 22 degrees
  return `M${x - a} ${y + b}A${rx} ${ry} -22 1 0 ${x + a} ${y - b}A${rx} ${ry} -22 1 0 ${x - a} ${y + b}Z`;
};
const ONE = [head(0, 10, 5.3, 3.8), 'M3.3 -14H5V9H3.3Z'];
const TWO = [head(-7, 10.6, 5, 3.6), head(7.4, 8, 5, 3.6), 'M-3.8 -10.4H-2.2V9.6H-3.8Z', 'M10.6 -13H12.2V7H10.6Z', 'M-3.8 -11.4L12.2 -14.3V-9.7L-3.8 -6.8Z'];
export const QUARTER = ONE;
export const EIGHTH = [...ONE, 'M5 -14C5.4 -8.6 13.6 -6.4 10.2 3.4C11.2 -2.2 8.2 -5.4 5 -6.4Z'];
export const EIGHTHS = TWO;
export const SIXTEENTHS = [...TWO, 'M-3.8 -4.6L12.2 -7.5V-3.9L-3.8 -1Z'];

// A note rises every EVERY seconds and is gone after LIFE, so SLOTS of them are enough. Each slot keeps its own shape,
// colour, size and place beside the cursor
export const EVERY = 0.55, LIFE = 3;
export const SLOTS: { shape: string[]; color: string; x: number; size: number }[] = [
  { shape: EIGHTH, color: '#38D39F', x: -6, size: 1.1 },
  { shape: EIGHTHS, color: '#4DB5FF', x: -78, size: 1.25 },
  { shape: EIGHTH, color: '#FFB13D', x: 26, size: 1.2 },
  { shape: QUARTER, color: '#FF6B5E', x: -44, size: 1.1 },
  { shape: SIXTEENTHS, color: '#9FE8F5', x: -108, size: 1.25 },
  { shape: EIGHTHS, color: '#FFD84A', x: 8, size: 1.1 },
];
