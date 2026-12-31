import assert from 'node:assert/strict';
import test from 'node:test';
import { createHttpApi } from '../adapters/http-api.js';
import { SessionExpiredError } from '../ports/session-expired-error.js';

function answerWith(testContext, status, body) {
  testContext.mock.method(globalThis, 'fetch', async () => Response.json(body, { status }));
}

test('reports an expired session when the server answers 401', async testContext => {
  answerWith(testContext, 401, { error: 'La sesión ha caducado.' });

  await assert.rejects(createHttpApi(() => 'old-token').get('/me'),
    error => error instanceof SessionExpiredError && error.message === 'La sesión ha caducado.');
});

test('reports other server errors without closing the session', async testContext => {
  answerWith(testContext, 404, { error: 'No existe la sala.' });

  await assert.rejects(createHttpApi(() => 'token').get('/rooms/ZZZZZZ'),
    error => !(error instanceof SessionExpiredError) && error.message === 'No existe la sala.');
});
