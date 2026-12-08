// GENERATED from the Blender layer renders (blender/frames/flora_layers.py): do not edit by hand.
// A layered frame: the same picture as the still frame, cut into parts that can sway on their own — the vine (still),
// every leaf, every flower with its stalk — listed back to front. Numbers are pixels of the 640 px render:
// box = left, top, width, height of the part; pivot = the point it swings on (a leaf's foot, where a flower's stalk
// meets the vine). anim: the part's picture is itself a 3 s loop (30 frames) rendered in 3D, in which every petal
// of the flower moves on its own hinge as a breeze crosses it.
/* eslint-disable @typescript-eslint/no-require-imports */
export type FrameLayer = { src: number; kind: 'base' | 'leaf' | 'rose' | 'bud'; box: [number, number, number, number]; pivot: [number, number]; anim?: boolean };
export type LayeredFrame = { size: number; layers: FrameLayer[]; petals: number[] };
export const WHITE_ROSE_LAYERS: LayeredFrame = {
  size: 640,
  layers: [
    { src: require('../../assets/frames/white_rose/leaf13.webp'), kind: 'leaf', box: [499, 339, 48, 48], pivot: [502.6, 379.3] },
    { src: require('../../assets/frames/white_rose/leaf12.webp'), kind: 'leaf', box: [479, 380, 62, 53], pivot: [482.8, 421.7] },
    { src: require('../../assets/frames/white_rose/leaf11.webp'), kind: 'leaf', box: [452, 431, 75, 51], pivot: [455.8, 460.7] },
    { src: require('../../assets/frames/white_rose/leaf10.webp'), kind: 'leaf', box: [404, 475, 87, 49], pivot: [408.5, 486.4] },
    { src: require('../../assets/frames/white_rose/leaf9.webp'), kind: 'leaf', box: [351, 486, 88, 52], pivot: [356.2, 490.4] },
    { src: require('../../assets/frames/white_rose/leaf8.webp'), kind: 'leaf', box: [302, 510, 91, 61], pivot: [306.4, 515.1] },
    { src: require('../../assets/frames/white_rose/leaf7.webp'), kind: 'leaf', box: [218, 514, 79, 93], pivot: [231.8, 518.1] },
    { src: require('../../assets/frames/white_rose/leaf6.webp'), kind: 'leaf', box: [144, 488, 78, 100], pivot: [165.4, 491.7] },
    { src: require('../../assets/frames/white_rose/leaf5.webp'), kind: 'leaf', box: [28, 309, 90, 90], pivot: [113.7, 387.0] },
    { src: require('../../assets/frames/white_rose/leaf4.webp'), kind: 'leaf', box: [49, 235, 80, 90], pivot: [124.4, 320.0] },
    { src: require('../../assets/frames/white_rose/leaf3.webp'), kind: 'leaf', box: [111, 165, 53, 99], pivot: [152.9, 259.2] },
    { src: require('../../assets/frames/white_rose/leaf2.webp'), kind: 'leaf', box: [135, 137, 52, 78], pivot: [157.9, 210.6] },
    { src: require('../../assets/frames/white_rose/leaf1.webp'), kind: 'leaf', box: [174, 99, 46, 78], pivot: [196.6, 172.9] },
    { src: require('../../assets/frames/white_rose/leaf0.webp'), kind: 'leaf', box: [227, 99, 47, 52], pivot: [235.8, 147.4] },
    { src: require('../../assets/frames/white_rose/vine.webp'), kind: 'base', box: [114, 105, 428, 431], pivot: [320.0, 320.0] },
    { src: require('../../assets/frames/white_rose/rose6.webp'), kind: 'bud', box: [171, 81, 62, 102], pivot: [216.1, 164.9], anim: true },
    { src: require('../../assets/frames/white_rose/rose4.webp'), kind: 'bud', box: [158, 324, 65, 134], pivot: [179.1, 442.5], anim: true },
    { src: require('../../assets/frames/white_rose/rose5.webp'), kind: 'bud', box: [486, 333, 101, 75], pivot: [503.3, 355.3], anim: true },
    { src: require('../../assets/frames/white_rose/rose3.webp'), kind: 'rose', box: [361, 422, 115, 120], pivot: [390.6, 492.8], anim: true },
    { src: require('../../assets/frames/white_rose/rose1.webp'), kind: 'rose', box: [75, 209, 139, 173], pivot: [136.5, 285.8], anim: true },
    { src: require('../../assets/frames/white_rose/rose2.webp'), kind: 'rose', box: [206, 420, 172, 156], pivot: [281.8, 502.7], anim: true },
    { src: require('../../assets/frames/white_rose/rose0.webp'), kind: 'rose', box: [64, 313, 218, 235], pivot: [179.2, 442.6], anim: true },
  ],
  // loose petals that drift down inside the avatar: white and blush, three poses each
  petals: [require('../../assets/frames/white_rose/petal_white_0.webp'), require('../../assets/frames/white_rose/petal_white_1.webp'), require('../../assets/frames/white_rose/petal_white_2.webp'), require('../../assets/frames/white_rose/petal_blush_0.webp'), require('../../assets/frames/white_rose/petal_blush_1.webp'), require('../../assets/frames/white_rose/petal_blush_2.webp')],
};
