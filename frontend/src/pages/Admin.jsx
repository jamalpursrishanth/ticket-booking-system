import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { fmtDate } from './Events.jsx';

const empty = { title: '', description: '', startsAt: '', capacity: 100, price: 25 };

export default function Admin() {
  const [form, setForm] = useState(empty);
  const [events, setEvents] = useState([]);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

const load = () => api('/events?size=50').then((d) => setEvents(d.content)).catch((e) => setError(e.message));  useEffect(() => { load(); }, []);

  async function create(e) {
    e.preventDefault();
    setError(''); setMsg('');
    try {
      await api('/events', {
        method: 'POST',
        body: {
          title: form.title,
          description: form.description,
          startsAt: new Date(form.startsAt).toISOString(),
          capacity: Number(form.capacity),
          price: Number(form.price),
        },
      });
      setForm(empty); setMsg('Event created.'); load();
    } catch (err) { setError(err.message); }
  }

  async function cancel(id) {
    if (!window.confirm('Cancel this event?')) return;
    setError('');
    try { await api(`/events/${id}`, { method: 'DELETE' }); load(); } catch (err) { setError(err.message); }
  }

  return (
    <>
      <form className="card" onSubmit={create}>
        <h2>Create event</h2>
        <label>Title<input required value={form.title} onChange={set('title')} /></label>
        <label>Description<textarea value={form.description} onChange={set('description')} /></label>
        <label>Starts at<input type="datetime-local" required value={form.startsAt} onChange={set('startsAt')} /></label>
        <div className="row">
          <label>Capacity<input type="number" min="1" required value={form.capacity} onChange={set('capacity')} /></label>
          <label>Price<input type="number" min="0" step="0.01" required value={form.price} onChange={set('price')} /></label>
        </div>
        {error && <p className="error">{error}</p>}
        {msg && <p className="ok-text">{msg}</p>}
        <button>Create</button>
      </form>

      <h2>All events</h2>
      <div className="list">
        {events.map((ev) => (
          <div key={ev.id} className="card row between">
            <div>
              <strong>{ev.title}</strong>
              <div className="muted">{fmtDate(ev.startsAt)} · {ev.availableTickets}/{ev.capacity} left · {ev.status}</div>
            </div>
            {ev.status === 'ACTIVE' && <button className="secondary" onClick={() => cancel(ev.id)}>Cancel</button>}
          </div>
        ))}
      </div>
    </>
  );
}
