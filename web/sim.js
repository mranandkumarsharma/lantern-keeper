// The game's rules, with no drawing or input, so they can be tested with Node.
// Mirrors the Java classes; keep the numbers the same in both.
'use strict';

const STEP = 1 / 60, GRAVITY = -800, TILE = 32, VIEW_W = 1280, VIEW_H = 672, UNDERGROUND = -672;

function createGame(objects, sound = () => {}, { burnTime = 45, enemySpeed = 1 } = {}) {
  const game = {
    time: 0, camX: 0, camY: 0, fuel: 1, over: null, entities: [], grid: new Map(),
    keys: { left: false, right: false, jump: false, down: false, up: false, fire: false },
  };
  const add = e => { game.entities.push(e); if (e.solid) game.grid.set(cell(e), e); return e; };
  const cell = (e, dx = 0, dy = 0) =>
    `${Math.floor(e.x / TILE) + dx},${Math.floor(e.y / TILE) + dy},${e.z}`;

  for (const o of objects) add(spawn(o));
  game.hero = game.entities.find(e => e.kind === 'PlayerController');

  function spawn(o) {
    const e = { ...o, vx: 0, vy: 0, ax: 0, ay: GRAVITY, age: 0, gone: false, boxW: o.w, boxH: o.h, off: 0 };
    if (e.kind === 'PlayerController') {
      Object.assign(e, { boxW: 30, boxH: 31, off: 1, size: 'small', facing: 1, onGround: true,
        immune: 0, star: 0, cooldown: 0, dead: false, deadFor: 0, won: false, sliding: true, running: 5 });
    }
    if (e.kind === 'MiteAI' || e.kind === 'BeetleAI') {
      Object.assign(e, { left: true, squashed: 0, shell: false, moving: false, contact: 0 });
    }
    return e;
  }

  const moves = e => ['PlayerController', 'MiteAI', 'BeetleAI', 'Loaf', 'Fireball'].includes(e.kind);

  function overlap(a, b) {
    const dx = (a.x + a.off + a.boxW / 2) - (b.x + b.off + b.boxW / 2);
    const dy = (a.y + a.boxH / 2) - (b.y + b.boxH / 2);
    const ox = (a.boxW + b.boxW) / 2 - Math.abs(dx), oy = (a.boxH + b.boxH) / 2 - Math.abs(dy);
    return ox >= 0 && oy >= 0 ? { dx, dy, ox, oy } : null;
  }

  // Push a mover out of a block. Returns the side of the mover that was hit.
  function resolve(a, b) {
    const hit = overlap(a, b);
    if (!hit) return null;
    const has = (dx, dy) => game.grid.has(cell(b, dx, dy));
    if (hit.ox >= hit.oy) {
      if (hit.dy >= 0) {
        if (has(0, 1)) return null;
        a.y = b.y + b.boxH;
        if (a.vy < 0) a.vy = 0;
        return 'bottom';
      }
      if (has(0, -1)) return null;
      a.y = b.y - a.boxH;
      if (a.vy > 0) a.vy = 0;
      return 'top';
    }
    if (hit.dx < 0) {
      if (has(-1, 0)) return null;
      a.x = b.x - a.boxW;
      return 'right';
    }
    if (has(1, 0)) return null;
    a.x = b.x + b.boxW;
    return 'left';
  }

  function setSize(hero, size) {
    hero.size = size;
    hero.h = size === 'small' ? 32 : 64;
    hero.boxH = hero.h - 1;
  }

  function die() {
    const h = game.hero;
    if (h.dead) return;
    sound('hero_die');
    h.dead = true;
    h.star = 0;
    setSize(h, 'small');
    h.vx = 0;
    h.vy = 420;
    h.ax = 0;
  }

  function damage() {
    const h = game.hero;
    if (h.immune > 0 || h.star > 0 || h.dead || h.won) return;
    if (h.size === 'small') die();
    else { sound('tunnel'); setSize(h, 'small'); h.immune = 1; }
  }

  function bounce() { game.hero.vy = 350; game.hero.onGround = false; }

  function kill(enemy) {
    if (enemy.squashed) return;
    sound('kick');
    enemy.squashed = 0.2;
    enemy.flipped = true;
  }

  function hitBlock(block) {
    if (block.kind === 'BreakableBrick') {
      block.bump = 0.2;
      if (game.hero.size === 'small') sound('bump');
      else {
        sound('break_block');
        block.gone = true;
        game.grid.delete(cell(block));
      }
    } else if (block.kind === 'RuneBlock' && !block.used) {
      block.used = true;
      block.bump = 0.2;
      const at = { x: block.x, y: block.y + 32, z: block.z, w: 32, h: 32 };
      if (block.holds === 0) {
        sound('ember');
        game.fuel = Math.min(1, game.fuel + 0.2);
        add(spawn({ ...at, kind: 'Pop' }));
      } else {
        sound('powerup_appears');
        const grown = game.hero.size !== 'small';
        add(spawn({ ...at, kind: block.holds === 2 ? 'Spark' : grown ? 'Crystal' : 'Loaf' }));
      }
    }
  }

  function updateHero(h, dt) {
    const k = game.keys;
    if (h.y < TILE && h.y > 0) die();
    if (h.y < UNDERGROUND - TILE) die();
    if (h.dead) {
      h.deadFor += dt;
      if (h.deadFor > 2) game.over = 'died';
      return;
    }
    if (h.won) {
      if (h.sliding) { h.vx = 0; h.vy = -150; }
      else {
        h.ax = 1000;
        h.facing = 1;
        h.running -= dt;
        if (h.running < 0) game.over = 'won';
      }
      return;
    }
    h.immune -= dt;
    h.star -= dt;
    h.cooldown -= dt;
    if (h.x < game.camX) { h.x = game.camX; h.vx = 0; }
    game.camX = Math.max(game.camX, h.x - 384);
    game.camY = h.y < 0 ? UNDERGROUND : 0;

    if ((k.down || k.fire) && h.size === 'fire' && h.cooldown < 0) {
      h.cooldown = 1;
      const ball = add(spawn({ kind: 'Fireball', x: h.facing > 0 ? h.x + h.w : h.x - 16,
        y: h.y + h.h / 2, z: h.z, w: 16, h: 16 }));
      ball.ax = 4200 * h.facing;
      ball.ay = -30;
    }
    if (k.right) { h.ax = 1800; h.facing = 1; }
    else if (k.left) { h.ax = -1800; h.facing = -1; }
    else if (h.onGround) h.ax = 0;

    if (h.vy < -60) h.onGround = false;
    if (k.jump && h.onGround) {
      sound('jump-small');
      h.onGround = false;
      h.ay = 17000;
    } else {
      h.ay = 0;
    }
  }

  // Whether a solid block covers the point. Tunnels span two cells, so look left and down too.
  function solidAt(x, y, z) {
    for (let dx = 0; dx < 2; dx++) {
      for (let dy = 0; dy < 2; dy++) {
        const b = game.grid.get(`${Math.floor(x / TILE) - dx},${Math.floor(y / TILE) - dy},${z}`);
        if (b && x < b.x + b.boxW && y < b.y + b.boxH) return true;
      }
    }
    return false;
  }

  function atLedge(e, left) {
    const below = e.y - 8;
    const standing = solidAt(e.x + 2, below, e.z) || solidAt(e.x + e.w - 2, below, e.z);
    return standing && !solidAt(left ? e.x - 1 : e.x + e.w + 1, below, e.z);
  }

  function updateEnemy(e, dt) {
    if (e.y < TILE && game.camY !== UNDERGROUND) { e.gone = true; return; }
    if (e.squashed) {
      e.squashed -= dt;
      if (e.squashed <= 0) e.gone = true;
      return;
    }
    e.contact -= dt;
    const speed = !e.shell ? 40 * enemySpeed : e.moving ? 200 : 0;
    // Walkers patrol between gaps; a kicked shell still slides into them.
    if (!e.shell && atLedge(e, e.left)) {
      if (!atLedge(e, !e.left)) e.left = !e.left;
      return;
    }
    e.x += (e.left ? -speed : speed) * dt;
  }

  function touchShell(shell) {
    const h = game.hero;
    if (shell.contact > 0 || h.star > 0) return;
    shell.contact = 0.3;
    if (!shell.moving) {
      sound('kick');
      shell.moving = true;
      shell.left = h.x > shell.x;
    } else if (h.y > shell.y + shell.boxH / 2) {
      shell.moving = false;
      bounce();
    } else {
      damage();
    }
  }

  function makeShell(beetle) {
    sound('stomp');
    beetle.shell = true;
    beetle.contact = 0.3;
  }

  function meetHero(e) {
    const h = game.hero;
    if (h.dead || e.gone) return;
    const hit = overlap(h, e);
    if (!hit) return;
    if (e.kind === 'Ember' && !e.collected) {
      sound('ember');
      e.collected = 0.2;
      game.fuel = Math.min(1, game.fuel + 0.2);
    } else if (e.kind === 'Beacon' && !e.lit) {
      sound('powerup');
      e.lit = true;
      game.fuel = 1;
    } else if ((e.kind === 'ExitPost' || e.kind === 'ExitLamp') && !h.won) {
      sound('exit_post');
      h.won = true;
      h.star = 0;
      h.ax = 0;
    } else if (e.kind === 'Loaf') {
      sound('tunnel');
      setSize(h, 'big');
      e.gone = true;
    } else if (e.kind === 'Crystal') {
      sound('tunnel');
      setSize(h, 'fire');
      e.gone = true;
    } else if (e.kind === 'Spark') {
      h.star = 16;
      sound('invincible');
      e.gone = true;
    } else if ((e.kind === 'MiteAI' || e.kind === 'BeetleAI') && !e.squashed && !h.won) {
      if (e.shell) { touchShell(e); return; }
      const stomp = hit.ox >= hit.oy && hit.dy > 0;
      if (h.star > 0) kill(e);
      else if (stomp) {
        if (e.kind === 'MiteAI') { sound('stomp'); e.squashed = 0.2; } else makeShell(e);
        h.y = e.y + e.boxH;
        bounce();
      } else {
        e.left = e.x < h.x;
        damage();
      }
    }
  }

  function physics(e, dt) {
    e.x += e.vx * dt;
    e.y += e.vy * dt;
    e.vx = (e.vx + e.ax * dt) * 0.8;
    e.vy = (e.vy + e.ay * dt + GRAVITY * dt) * 0.99;
    if (e.kind === 'PlayerController' && e.dead) return;
    for (let i = -1; i < 2; i++) {
      for (let j = -1; j < 3; j++) {
        const block = game.grid.get(cell(e, i, j));
        if (!block || block.kind === 'ExitPost' || block.kind === 'ExitLamp') continue;
        const side = resolve(e, block);
        if (!side) continue;
        if (e.kind === 'PlayerController') {
          if (side === 'bottom') {
            if (e.won) e.sliding = false;
            e.onGround = true;
          }
          if (side === 'top') hitBlock(block);
          if (block.kind === 'Tunnel') useTunnel(block, side);
        } else if (e.kind === 'Fireball') {
          if (side === 'bottom') e.vy = 200;
          else if (side !== 'top') e.ax = side === 'right' ? -Math.abs(e.ax) : Math.abs(e.ax);
        } else if (side === 'left') e.left = false;
        else if (side === 'right') e.left = true;
      }
    }
  }

  function useTunnel(tunnel, side) {
    const k = game.keys, h = game.hero;
    if (!tunnel.entrance) return;
    const wants = [side === 'top' && k.up, side === 'bottom' && k.down,
      side === 'left' && k.left, side === 'right' && k.right][tunnel.side];
    const out = game.entities.find(t => t.kind === 'Tunnel' && t.id === tunnel.other);
    if (!wants || !out) return;
    sound('tunnel');
    h.x = out.side === 3 ? out.x - h.w : out.side === 2 ? out.x + out.w : out.x;
    h.y = out.side === 0 ? out.y - h.h : out.side === 1 ? out.y + out.h : out.y;
    if (h.x < game.camX) game.camX = Math.max(0, h.x - 384);
  }

  game.step = () => {
    if (game.over) return;
    const dt = STEP;
    game.time += dt;
    game.fuel = Math.max(0, game.fuel - dt / burnTime);
    const h = game.hero;
    for (const e of game.entities) {
      if (e.bump > 0) e.bump -= dt;
      if (e === h) { updateHero(e, dt); continue; }
      const seen = e.x > game.camX - 32 && e.x < game.camX + VIEW_W + 128;
      if (!seen) continue;
      e.age += dt;
      if (e.kind === 'MiteAI' || e.kind === 'BeetleAI') updateEnemy(e, dt);
      if (e.kind === 'Loaf') e.x += 40 * dt;
      if (e.kind === 'Fireball' && e.age > 3) e.gone = true;
      if (e.kind === 'Pop') { e.y += 60 * dt; if (e.age > 0.35) e.gone = true; }
      if (e.collected) { e.collected -= dt; e.y += 120 * dt; if (e.collected <= 0) e.gone = true; }
    }
    for (const e of game.entities) if (moves(e) && !e.gone) physics(e, dt);
    for (const e of game.entities) if (e !== h) meetHero(e);
    for (const a of game.entities) {
      const hurts = a.kind === 'Fireball' || (a.kind === 'BeetleAI' && a.shell && a.moving);
      if (!hurts || a.gone) continue;
      for (const b of game.entities) {
        if (b === a || b.gone || b.squashed || !overlap(a, b)) continue;
        if (b.kind === 'MiteAI') { kill(b); if (a.kind === 'Fireball') a.gone = true; }
        if (b.kind === 'BeetleAI' && a.kind === 'Fireball') { makeShell(b); a.gone = true; }
      }
    }
    game.entities = game.entities.filter(e => !e.gone && !(e !== h && e.x + e.w < game.camX - 64));
  };
  return game;
}

if (typeof module !== 'undefined') module.exports = { createGame, STEP };
