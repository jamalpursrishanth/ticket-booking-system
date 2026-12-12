import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';

export const fmtDate = (iso) =>
  new Date(iso).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' });
export const fmtMoney = (n) => Number(n).toLocaleString(undefined, { style: 'currency', currency: 'USD' });

export default function Events() {
  const [q, setQ] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    setError('');
api(`/events?q=${encodeURIComponent(search)}&page=${page}&size=9`)
      .then(setData)
      .catch((e) => setError(e.message));
  }, [search, page]);

  return (
    <>
      <form className="searchbar" onSubmit={(e) => { e.preventDefault(); setPage(0); setSearch(q); }}>
        <input placeholder="Search events…" value={q} onChange={(e) => setQ(e.target.value)} />
        <button>Search</button>
      </form>
      {error && <p className="error">{error}</p>}
      {!data && !error && <p>Loading…</p>}
      {data && data.content.length === 0 && <p>No events found.</p>}
      <div className="grid">
        {data?.content.map((ev) => (
          <Link key={ev.id} to={`/events/${ev.id}`} className="card event">
            <h3>{ev.title}</h3>
            <p className="muted">{fmtDate(ev.startsAt)}</p>
            <p>{fmtMoney(ev.price)}</p>
            {ev.status !== 'ACTIVE' ? <span className="badge bad">Cancelled</span>
              : ev.availableTickets === 0 ? <span className="badge bad">Sold out</span>
              : <span className="badge ok">{ev.availableTickets} left</span>}
          </Link>
        ))}
      </div>
      {data && data.totalPages > 1 && (
        <div className="pager">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {page + 1} of {data.totalPages}</span>
          <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      )}
    </>
  );
}
