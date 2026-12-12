import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { fmtDate, fmtMoney } from './Events.jsx';

export default function MyBookings() {
  const [bookings, setBookings] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api('/bookings/me').then(setBookings).catch((e) => setError(e.message));
  }, []);

  if (error) return <p className="error">{error}</p>;
  if (!bookings) return <p>Loading…</p>;
  if (bookings.length === 0) return <p>No bookings yet. <Link to="/">Browse events</Link></p>;

  return (
    <>
      <h2>My bookings</h2>
      <div className="list">
        {bookings.map((b) => (
          <Link key={b.id} to={`/bookings/${b.id}`} className="card row between">
            <div>
              <strong>{b.event.title}</strong>
              <div className="muted">{fmtDate(b.event.startsAt)} · {b.quantity} ticket(s)</div>
            </div>
            <div className="right">
              <div>{fmtMoney(b.totalAmount)}</div>
              <span className={`badge ${b.status === 'CONFIRMED' ? 'ok' : b.status === 'PENDING' ? 'warn' : 'bad'}`}>{b.status}</span>
            </div>
          </Link>
        ))}
      </div>
    </>
  );
}
