import assert from 'node:assert/strict';
import test from 'node:test';
import { ChessClock } from '../domain/chess-clock.js';
import { formatRemainingTime } from '../ui/clock-view.js';

test('discounts time only from the player whose turn it is', () => {
  let currentMillis = 1000;
  const chessClock = new ChessClock(() => currentMillis);
  chessClock.synchronize({ whiteTimeMillis: 5000, blackTimeMillis: 5000 });

  currentMillis = 3000;
  chessClock.discountElapsedTime('WHITE');
  assert.equal(chessClock.whiteMillis, 3000);
  assert.equal(chessClock.blackMillis, 5000);

  currentMillis = 20000;
  chessClock.discountElapsedTime('BLACK');
  assert.equal(chessClock.blackMillis, 0);
});

test('formats the remaining time as minutes and seconds', () => {
  assert.equal(formatRemainingTime(300000), '05:00');
  assert.equal(formatRemainingTime(61999), '01:01');
  assert.equal(formatRemainingTime(-1), '00:00');
});
