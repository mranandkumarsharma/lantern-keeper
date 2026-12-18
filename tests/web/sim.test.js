// Rules of the browser version. Run with: node --test tests/web/
'use strict';
const test = require('node:test');
const assert = require('node:assert');
const fs = require('node:fs');
const path = require('node:path');
const { createGame } = require('../../web/sim.js');

const LEVELS = new Function(fs.readFileSync(path.join(__dirname, '../../web/levels.js'), 'utf8') + 'return LEVELS;')();
const run = (game, steps) => { for (let i = 0; i < steps; i++) game.step(); };
const isEnemy = o => o.kind === 'MiteAI' || o.kind === 'BeetleAI';

const ground = [...Array(40)].map((_, i) => ({ x: i * 32, y: 32, w: 32, h: 32, z: 0, solid: true }));
const hero = { kind: 'PlayerController', x: 96, y: 64, w: 32, h: 32, z: 0 };
const mite = x => ({ kind: 'MiteAI', variant: 0, x, y: 64, w: 32, h: 32, z: 0 });
function world(...extra) {
  const game = createGame([...ground, hero, ...extra]);
  run(game, 30);
  return game;
}

test('a jump rises as high as on the desktop', () => {
  const game = world();
  game.keys.jump = true;
  run(game, 5);
  game.keys.jump = false;
  let peak = 0;
  for (let i = 0; i < 90; i++) { game.step(); peak = Math.max(peak, game.hero.y); }
  assert.ok(Math.abs(peak - 64 - 149.8) < 1, `rose ${peak - 64}`);
  assert.strictEqual(game.hero.y, 64);
});

test('stomping removes an enemy and walking into one is fatal', () => {
  const stomp = world(mite(300));
  const target = stomp.entities.at(-1);
  stomp.hero.x = target.x - 4;
  stomp.hero.y = 130;
  run(stomp, 60);
  assert.ok(!stomp.entities.includes(target));
  assert.ok(!stomp.hero.dead);

  const hit = world(mite(200));
  run(hit, 200);
  assert.ok(hit.hero.dead);
});

test('the lantern lasts as long as the difficulty says', () => {
  const game = createGame([...ground, hero], () => {}, { burnTime: 30 });
  run(game, 60 * 15);
  assert.ok(Math.abs(game.fuel - 0.5) < 0.01);
});

test('falling into a gap ends the game', () => {
  const game = createGame([hero]);
  run(game, 600);
  assert.strictEqual(game.over, 'died');
});

test('every level can be finished', () => {
  // Enemies are removed: this checks that each gap and wall can be passed.
  for (const [name, objects] of Object.entries(LEVELS)) {
    const game = createGame(objects.filter(o => !isEnemy(o)));
    game.keys.right = true;
    for (let i = 0; i < 6000 && !game.over; i++) {
      const h = game.hero, ahead = Math.floor((h.x + 46) / 32);
      const gap = !game.grid.has(`${ahead},1,0`);
      const wall = [2, 3, 4].some(y => game.grid.has(`${Math.floor((h.x + 75) / 32)},${y},0`) || game.grid.has(`${ahead},${y},0`));
      game.keys.jump = (h.onGround && (gap || wall) && i % 2 === 0) || h.vy > 0;
      game.step();
    }
    assert.strictEqual(game.over, 'won', name);
  }
});

test('walking enemies never fall into a gap', () => {
  for (const [name, objects] of Object.entries(LEVELS)) {
    for (const foe of objects.filter(isEnemy)) {
      const game = createGame([...objects.filter(o => o.solid), foe, { ...hero, x: 0, y: 500 }]);
      const enemy = game.entities.at(-2);
      for (let i = 0; i < 900; i++) {
        game.hero.y = 500;
        game.hero.vy = 0;
        game.camX = Math.max(0, enemy.x - 600);
        game.step();
      }
      assert.ok(enemy.y >= 60, `${name}: enemy at ${foe.x} fell`);
    }
  }
});
