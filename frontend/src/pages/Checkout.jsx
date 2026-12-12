import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api.js';
import { fmtDate, fmtMoney } from './Events.jsx';

function useCountdown(expiresAt, active) {
  const [left, setLeft] = useState(0);
  useEffect(() => {
    if (!expiresAt || !active) return;
    const tick = () => setLeft(Math.max(0, Math.floor((new Date(expiresAt) - Date.now()) / 1000)));
    tick();
    const t = setInterval(tick, 1000);
    return () => clearInterval(t);
  }, [expiresAt, active]);
  return left;
}

export default function Checkout() {
  const { id } = useParams();
  const [b, setB] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const pending = b?.status === 'PENDING';
  const left = useCountdown(b?.expiresAt, pending);

  useEffect(() => {
    api(`/bookings/${id}`).then(setB).catch((e) => setError(e.message));
  }, [id]);

  async function act(action) {
    setError('');
    setBusy(true);
    try {
      setB(await api(`/bookings/${id}/${action}`, { method: 'POST' }));
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  if (error && !b) return <p className="error">{error}</p>;
  if (!b) return <p>Loading…</p>;

  const timeUp = pending && left === 0;
  const mm = String(Math.floor(left / 60)).padStart(2, '0');
  const ss = String(left % 60).padStart(2, '0');

  return (
    <div className="card narrow">
      <h2>Booking #{b.id}</h2>
      <p><strong>{b.event.title}</strong><br /><span className="muted">{fmtDate(b.event.startsAt)}</span></p>
      <p>{b.quantity} × {fmtMoney(b.event.price)} = <strong>{fmtMoney(b.totalAmount)}</strong></p>
      <p>Status: <span className={`badge ${b.status === 'CONFIRMED' ? 'ok' : pending ? 'warn' : 'bad'}`}>{b.status}</span></p>

      {pending && !timeUp && <p className="timer">Tickets held for {mm}:{ss}</p>}
      {timeUp && <p className="error">Your hold has expired. Please book again.</p>}
      {error && <p className="error">{error}</p>}

      {pending && !timeUp && (
        <div className="row">
          <button disabled={busy} onClick={() => act('confirm')}>Pay &amp; confirm (mock)</button>
          <button disabled={busy} className="secondary" onClick={() => act('cancel')}>Cancel</button>
        </div>
      )}
      {b.status === 'CONFIRMED' && (
        <div className="row">
          <button disabled={busy} className="secondary" onClick={() => act('cancel')}>Cancel booking</button>
        </div>
      )}
      <p><Link to="/my-bookings">← My bookings</Link></p>
    </div>
  );
}
