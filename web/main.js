// Drawing, sound and input for the web player. The rules live in sim.js.
'use strict';

const canvas = document.getElementById('game');
const screen2d = canvas.getContext('2d');
const dark = document.createElement('canvas');
const shade = dark.getContext('2d');
const $ = id => document.getElementById(id);

const SHEETS = {
  decorationsAndBlocks: [16, 16, 7], items: [16, 16, 7], beacon: [16, 32, 2], tunnels: [32, 32, 4],
  character_and_enemies_32: [16, 16, 14], character_and_enemies_64: [16, 32, 21], beetle: [16, 24, 4],
};
const images = {};
for (const name of Object.keys(SHEETS)) {
  images[name] = new Image();
  images[name].src = `sprites/${name}.png`;
}

// ---------------------------------------------------------------- sound
const SOUNDS = ['theme', 'jump-small', 'ember', 'stomp', 'kick', 'bump', 'break_block', 'tunnel', 'powerup',
  'powerup_appears', 'hero_die', 'exit_post', 'stage_clear', 'gameover', 'invincible'];
let audio = null, volume = null, music = null, soundOn = readSetting();
const buffers = {};

function readSetting() {
  try { return localStorage.getItem('lantern-sound') !== 'off'; } catch { return true; }
}

// Browsers only allow audio after a click or key press.
function startAudio() {
  if (audio) { audio.resume(); return; }
  audio = new (window.AudioContext || window.webkitAudioContext)();
  volume = audio.createGain();
  volume.gain.value = soundOn ? 1 : 0;
  volume.connect(audio.destination);
  for (const name of SOUNDS) {
    buffers[name] = fetch(`sounds/${name}.wav`).then(r => r.arrayBuffer()).then(b => audio.decodeAudioData(b));
  }
}

function play(name, loop = false) {
  if (!audio || !buffers[name]) return null;
  const source = audio.createBufferSource();
  source.loop = loop;
  source.connect(volume);
  buffers[name].then(buffer => { source.buffer = buffer; source.start(); }).catch(() => {});
  return source;
}

function stopMusic() {
  if (music) { try { music.stop(); } catch { /* not started yet */ } music = null; }
}

// ---------------------------------------------------------------- screens
let game = null, level = 'Easy', owed = 0, last = 0;

function start(name) {
  level = name;
  startAudio();
  stopMusic();
  game = createGame(LEVELS[name], play);
  owed = 0;
  music = play('theme', true);
  $('menu').hidden = true;
  $('result').hidden = true;
  $('touch').hidden = !matchMedia('(pointer: coarse)').matches;
  document.activeElement.blur();
}

function showMenu() {
  stopMusic();
  game = null;
  $('menu').hidden = false;
  $('result').hidden = true;
  $('touch').hidden = true;
}

function finish() {
  stopMusic();
  const won = game.over === 'won';
  play(won ? 'stage_clear' : 'gameover');
  $('outcome').textContent = won ? 'You found the way out!' : 'Your light went out';
  $('result').hidden = false;
  $('touch').hidden = true;
}

for (const button of document.querySelectorAll('[data-level]')) {
  button.addEventListener('click', () => start(button.dataset.level));
}
$('again').addEventListener('click', () => start(level));
$('back').addEventListener('click', showMenu);
const soundLabel = () => { $('sound').textContent = `Sound: ${soundOn ? 'On' : 'Off'}`; };
$('sound').addEventListener('click', () => {
  soundOn = !soundOn;
  try { localStorage.setItem('lantern-sound', soundOn ? 'on' : 'off'); } catch { /* private window */ }
  if (volume) volume.gain.value = soundOn ? 1 : 0;
  soundLabel();
});
soundLabel();

// ---------------------------------------------------------------- input
const KEYS = {
  ArrowLeft: ['left'], KeyA: ['left'], ArrowRight: ['right'], KeyD: ['right'], Space: ['jump'],
  ArrowUp: ['jump', 'up'], KeyW: ['jump', 'up'], ArrowDown: ['down'], KeyS: ['down'],
};
function press(names, held) {
  if (game) for (const name of names) game.keys[name] = held;
}
addEventListener('keydown', e => {
  if (e.code === 'Escape' && game) showMenu();
  if (KEYS[e.code] && game && !game.over) { e.preventDefault(); press(KEYS[e.code], true); }
});
addEventListener('keyup', e => { if (KEYS[e.code]) press(KEYS[e.code], false); });
addEventListener('blur', () => press(['left', 'right', 'jump', 'up', 'down', 'fire'], false));
for (const button of document.querySelectorAll('#touch button')) {
  const names = button.dataset.key === 'jump' ? ['jump', 'up'] : [button.dataset.key];
  button.addEventListener('pointerdown', e => { e.preventDefault(); press(names, true); });
  for (const type of ['pointerup', 'pointercancel', 'pointerleave']) {
    button.addEventListener(type, () => press(names, false));
  }
}

// ---------------------------------------------------------------- drawing
let scale = 1;
function resize() {
  const width = canvas.clientWidth * devicePixelRatio;
  scale = width / 1280;
  canvas.width = dark.width = Math.round(width);
  canvas.height = dark.height = Math.round(672 * scale);
}
new ResizeObserver(resize).observe(canvas);
resize();

function sprite(sheet, index, x, y, w, h, flip = false, upsideDown = false) {
  const [cw, ch, columns] = SHEETS[sheet];
  screen2d.save();
  screen2d.translate(x + (flip ? w : 0), 672 - y - (upsideDown ? 0 : h));
  screen2d.scale(flip ? -1 : 1, upsideDown ? -1 : 1);
  screen2d.drawImage(images[sheet], index % columns * cw, Math.floor(index / columns) * ch, cw, ch,
    0, upsideDown ? -h : 0, w + 0.5, h + 0.5);
  screen2d.restore();
}

const frame = (frames, seconds) => frames[Math.floor(game.time / seconds) % frames.length];

function drawEntity(e) {
  const x = e.x - game.camX;
  let y = e.y - game.camY;
  if (x > 1280 || x + e.w < -32) return;
  if (e.bump > 0) y += Math.sin((0.2 - e.bump) / 0.2 * Math.PI) * 8;
  if (e.kind === 'PlayerController') {
    const running = Math.abs(e.vx) > 20;
    const pose = !e.onGround ? 4 : running ? frame([0, 1, 2, 3], 0.1) : 0;
    screen2d.globalAlpha = e.immune > 0 && Math.floor(game.time * 10) % 2 ? 0.4 : 1;
    if (e.star > 0) screen2d.filter = `hue-rotate(${Math.floor(game.time * 8) * 90}deg)`;
    if (e.size === 'small') sprite('character_and_enemies_32', e.dead ? 6 : pose, x, y, 32, 32, e.facing < 0);
    else sprite('character_and_enemies_64', pose + (e.size === 'fire' ? 21 : 0), x, y, 32, 64, e.facing < 0);
    screen2d.globalAlpha = 1;
    screen2d.filter = 'none';
  } else if (e.kind === 'MiteAI') {
    const first = 14 + e.variant * 3;
    sprite('character_and_enemies_32', e.squashed && !e.flipped ? first + 2 : first + frame([0, 1], 0.2),
      x, y, 32, 32, false, e.flipped);
  } else if (e.kind === 'BeetleAI') {
    sprite('beetle', e.shell ? (e.moving ? frame([2, 3], 0.1) : 2) : frame([0, 1], 0.2), x, y, 32, 48,
      !e.left, e.flipped);
  } else if (e.kind === 'Ember' || e.kind === 'Pop') {
    sprite('items', frame([7, 7, 8, 9], 0.2), x, y, 32, 32);
  } else if (e.kind === 'RuneBlock') {
    sprite('items', e.used ? 3 : frame([0, 0, 1, 2], 0.2), x, y, 32, 32);
  } else if (e.kind === 'Beacon') {
    sprite('beacon', e.lit ? 1 : 0, x, y, 32, 64);
  } else if (e.kind === 'Loaf' || e.kind === 'Crystal' || e.kind === 'Spark') {
    sprite('items', { Loaf: 10, Crystal: 20, Spark: 24 }[e.kind], x, y, 32, 32);
  } else if (e.kind === 'Fireball') {
    sprite('items', 32, x, y, 16, 16);
  } else if (e.sheet) {
    sprite(e.sheet, e.index, x, y, e.w, e.h);
  }
}

function light(entity, radius) {
  const x = entity.x + 16 - game.camX, y = 672 - (entity.y + 24 - game.camY);
  const glow = shade.createRadialGradient(x, y, radius * 0.45, x, y, radius);
  glow.addColorStop(0, '#000f');
  glow.addColorStop(0.5, '#0008');
  glow.addColorStop(1, '#0000');
  shade.fillStyle = glow;
  shade.beginPath();
  shade.arc(x, y, radius, 0, Math.PI * 2);
  shade.fill();
}

function draw() {
  screen2d.setTransform(scale, 0, 0, scale, 0, 0);
  screen2d.imageSmoothingEnabled = false;
  if (!game) {
    screen2d.fillStyle = '#2e3862';
    screen2d.fillRect(0, 0, 1280, 672);
    for (let x = 0; x < 1280; x += 48) sprite('decorationsAndBlocks', 0, x, 0, 48, 48);
    sprite('character_and_enemies_32', 0, 210, 48, 64, 64);
    sprite('character_and_enemies_32', 14, 1000, 48, 56, 56);
    sprite('items', 0, 170, 200, 48, 48);
    sprite('items', 0, 1062, 200, 48, 48);
    return;
  }
  screen2d.fillStyle = game.camY < 0 ? '#000' : 'rgb(58,52,74)';
  screen2d.fillRect(0, 0, 1280, 672);
  // Higher layer numbers are further back.
  const ordered = [...game.entities].sort((a, b) => b.z - a.z || (a === game.hero) - (b === game.hero));
  for (const e of ordered) drawEntity(e);

  shade.setTransform(scale, 0, 0, scale, 0, 0);
  shade.globalCompositeOperation = 'source-over';
  shade.clearRect(0, 0, 1280, 672);
  shade.fillStyle = 'rgba(5,5,18,0.97)';
  shade.fillRect(0, 0, 1280, 672);
  shade.globalCompositeOperation = 'destination-out';
  light(game.hero, 75 + 255 * game.fuel);
  const beacons = LEVELS[level].filter(o => o.kind === 'Beacon').length;
  let lit = 0;
  for (const e of game.entities) if (e.kind === 'Beacon' && e.lit) light(e, 230);
  // Beacons left far behind are removed from play, so count them as they are lit.
  game.litSet = game.litSet || new Set();
  for (const e of game.entities) if (e.lit) game.litSet.add(e);
  lit = game.litSet.size;
  screen2d.setTransform(1, 0, 0, 1, 0, 0);
  screen2d.drawImage(dark, 0, 0);

  screen2d.setTransform(scale, 0, 0, scale, 0, 0);
  screen2d.fillStyle = '#e6e6f2';
  screen2d.fillRect(21, 19, 246, 20);
  screen2d.fillStyle = '#1f1f2e';
  screen2d.fillRect(24, 22, 240, 14);
  screen2d.fillStyle = '#ffa829';
  screen2d.fillRect(24, 22, 240 * game.fuel, 14);
  screen2d.lineWidth = 3;
  screen2d.strokeStyle = screen2d.fillStyle = '#ffcc4d';
  for (let i = 0; i < beacons; i++) {
    screen2d.beginPath();
    screen2d.arc(290 + i * 26, 29, 7.5, 0, Math.PI * 2);
    if (i < lit) screen2d.fill(); else screen2d.stroke();
  }
}

function tick(now) {
  if (game && !game.over) {
    owed += Math.min((now - last) / 1000, 0.1);
    while (owed >= STEP) { game.step(); owed -= STEP; }
    if (game.over) finish();
  }
  last = now;
  draw();
  requestAnimationFrame(tick);
}
requestAnimationFrame(tick);

// Lets a link start a level directly, e.g. ?play=Easy
const wanted = new URLSearchParams(location.search).get('play');
if (LEVELS[wanted]) start(wanted);
