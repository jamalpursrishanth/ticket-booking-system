import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import { fmtDate, fmtMoney } from './Events.jsx';

export default function EventDetail() {
  const { id } = useParams();
  const { session } = useAuth();
  const navigate = useNavigate();
  const [event, setEvent] = useState(null);
  const [qty, setQty] = useState(1);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
api(`/events/${id}`).then(setEvent).catch((e) => setError(e.message));
  }, [id]);

  async function reserve() {
    if (!session) return navigate('/login', { state: { from: `/events/${id}` } });
    setError('');
    setBusy(true);
    try {
      const booking = await api('/bookings', { method: 'POST', body: { eventId: Number(id), quantity: qty } });
      navigate(`/bookings/${booking.id}`);
    } catch (e) {
      setError(e.message);
      api(`/events/${id}`).then(setEvent).catch(() => {}); // refresh availability
    } finally {
      setBusy(false);
    }
  }

  if (error && !event) return <p className="error">{error}</p>;
  if (!event) return <p>Loading…</p>;

  const open = Date.parse(event.startsAt) > Date.now() && event.status === 'ACTIVE' && event.availableTickets > 0;
  const maxQty = Math.min(10, event.availableTickets);

  return (
    <div className="card">
      <h2>{event.title}</h2>
      <p className="muted">{fmtDate(event.startsAt)}</p>
      <p>{event.description || 'No description provided.'}</p>
      <p><strong>{fmtMoney(event.price)}</strong> per ticket · {event.availableTickets} of {event.capacity} left</p>
      {open ? (
        <div className="row">
          <select value={qty} onChange={(e) => setQty(Number(e.target.value))}>
            {Array.from({ length: maxQty }, (_, i) => i + 1).map((n) => <option key={n}>{n}</option>)}
          </select>
          <span>Total: {fmtMoney(event.price * qty)}</span>
          <button onClick={reserve} disabled={busy}>{busy ? 'Reserving…' : 'Reserve tickets'}</button>
        </div>
      ) : (
        <p className="badge bad">{event.status !== 'ACTIVE' ? 'This event was cancelled' : 'Sold out'}</p>
      )}
      {error && <p className="error">{error}</p>}
    </div>
  );
}
