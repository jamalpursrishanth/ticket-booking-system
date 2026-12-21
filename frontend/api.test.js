import test from 'node:test';
import assert from 'node:assert/strict';
import { api, getSession } from './src/api.js';

globalThis.localStorage = { getItem: () => JSON.stringify({ token: 'sample' }) };

test('booking requests send JSON and the session token', async () => {
  globalThis.fetch = async (url, options) => {
    assert.equal(url, '/api/v1/bookings');
    assert.equal(options.headers.Authorization, 'Bearer sample');
    assert.equal(options.body, '{"quantity":2}');
    return Response.json({ id: 42 });
  };
  assert.deepEqual(await api('/bookings', {method:'POST', body:{quantity:2}}), {id:42});
});

test('login omits existing token and reports API errors', async () => {
  globalThis.fetch = async (_, options) => {
    assert.equal(options.headers.Authorization, undefined);
    return Response.json({detail:'Invalid credentials'}, {status:401});
  };
  await assert.rejects(api('/auth/login', {auth:false}), /Invalid credentials/);
});

test('empty response is handled', async () => {
  globalThis.fetch = async () => new Response(null, {status:204});
  assert.equal(await api('/events/1', {method:'DELETE'}), null);
});

test('malformed session is ignored', () => {
  localStorage.getItem = () => '{';
  assert.equal(getSession(), null);
});
